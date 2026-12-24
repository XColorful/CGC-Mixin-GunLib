package dev.xcolorful.cgcmixin.gunlib.core.scripting.attachment;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.AttachmentScriptingAPI;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptLuaUtil;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * F26 配件脚本（对应上游 {@code AttachmentScripting}）
 * <p>
 * 按固定顺序遍历已安装配件，调用配件脚本的 {@code gunsmithlib_attachment_<method>}
 * （兼容回退 {@code gunsmithlib_modify_attachment_property}）链式修改枪械属性；
 * 另提供 {@link #modifyAttachmentProperty} 修改配件自身属性（如 7.2 耐久上限）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 的附件槽位按 MUZZLE/LASER/GRIP/MAGAZINE/SCOPE/STOCK 定义，脚本顺序把 MAGAZINE 放在首位对应上游 EXTENDED_MAG",
        "枪械属性方法名优先 gunsmithlib_attachment_<luaMethodName>（上游 MixinModernKineticGunItem 语义），缺失时回退 gunsmithlib_modify_attachment_property",
        "配件自身属性方法名固定 gunsmithlib_modify_attachment_property；脚本异常记录日志并保留当前链上已得值",
        "未做运行时验证：多配件链式修改顺序、synced_data 与 damage_attachment 表现待实物测试"
})
@SuppressWarnings("unused")
public final class AttachmentScripting {

    public static final String MODIFY_ATTACHMENT_PROPERTY = "gunsmithlib_modify_attachment_property";

    /**
     * 固定遍历顺序：MAGAZINE（上游 EXTENDED_MAG）、MUZZLE、LASER、GRIP、SCOPE、STOCK，再接其余模组追加槽位
     */
    public static final List<AttachmentCategory> SCRIPT_ORDER = buildScriptOrder();

    private AttachmentScripting() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<AttachmentCategory> buildScriptOrder() {
        List<AttachmentCategory> order = new ArrayList<>(Arrays.asList(
                AttachmentCategory.MAGAZINE,
                AttachmentCategory.MUZZLE,
                AttachmentCategory.LASER,
                AttachmentCategory.GRIP,
                AttachmentCategory.SCOPE,
                AttachmentCategory.STOCK));
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category != AttachmentCategory.NONE && !order.contains(category)) {
                order.add(category);
            }
        }
        return List.copyOf(order);
    }

    /**
     * 修改配件自身属性（方法名 {@code gunsmithlib_modify_attachment_property}）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static <T> T modifyAttachmentProperty(GunInfo gun, AttachmentInfo attachment,
                                                 @Nullable LivingEntity shooter,
                                                 String id, Class<T> type, T original) {
        if (gun == null || attachment == null) {
            return original;
        }
        if (shooter != null && shooter.level().isClientSide) {
            return original;
        }
        GunsmithLibSharedDataExtension data = GunsmithLibExtensions.get(attachment.index().getAttachmentData());
        if (data == null) {
            return original;
        }
        LuaTable script = data.getScript().orElse(null);
        if (script == null) {
            return original;
        }
        LuaValue function = script.get(MODIFY_ATTACHMENT_PROPERTY);
        if (!function.isfunction()) {
            return original;
        }
        try {
            ILivingShooter iLivingShooter = shooter != null
                    ? ILivingShooterGetter.cgc$fromLivingEntity(shooter) : null;
            GunScriptApi gunApi = GunScriptApi.of(iLivingShooter, shooter, gun.iGun(), gun.gunItem());
            AttachmentCategory category = attachment.index().getPojo().getAttachmentCategory();
            AttachmentScriptingAPI attachApi = new AttachmentScriptingAPI(gunApi, category, attachment,
                    data.getScriptParams());
            LuaValue result = function.call(
                    CoerceJavaToLua.coerce(attachApi),
                    LuaValue.valueOf(id),
                    CoerceJavaToLua.coerce(original));
            return ScriptLuaUtil.coerceResult(result, type, original);
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Failed to modify attachment {}'s property {}={}",
                    attachment.attachmentLocation(), id, original, exception);
            return original;
        }
    }

    /**
     * 按固定顺序调用所有已安装配件脚本，链式修改枪械属性
     */
    @NeedHumanReview
    @PureAiGenerated
    public static <T> T modifyGunProperty(T original,
                                          @Nullable IGun gunInterface,
                                          @Nullable ILivingShooter iLivingShooter,
                                          ItemStack gunItem,
                                          @Nullable LivingEntity shooter,
                                          String luaMethodName,
                                          String id,
                                          Class<T> type) {
        if (gunInterface == null || gunItem == null || gunItem.isEmpty()) {
            return original;
        }
        if (shooter != null && shooter.level().isClientSide) {
            return original;
        }
        GunScriptApi gunApi = GunScriptApi.of(iLivingShooter, shooter, gunInterface, gunItem);
        if (gunApi.getGunIndexInstance() == null) {
            return original;
        }

        T value = original;
        String primaryMethod = "gunsmithlib_attachment_" + luaMethodName;
        for (AttachmentCategory category : SCRIPT_ORDER) {
            ItemStack attachmentItem = gunInterface.getAttachment(gunItem, category);
            if (attachmentItem == null || attachmentItem.isEmpty()) {
                continue;
            }
            AttachmentInfo attachmentInfo = AttachmentInfo.of(attachmentItem).orElse(null);
            if (attachmentInfo == null) {
                continue;
            }
            GunsmithLibSharedDataExtension data = GunsmithLibExtensions.get(
                    attachmentInfo.index().getAttachmentData());
            if (data == null) {
                continue;
            }
            LuaTable script = data.getScript().orElse(null);
            if (script == null) {
                continue;
            }
            LuaValue function = script.get(primaryMethod);
            if (!function.isfunction()) {
                // 兼容任务描述中的旧写法：脚本可能直接在 gunsmithlib_modify_attachment_property 中处理枪械属性
                function = script.get(MODIFY_ATTACHMENT_PROPERTY);
            }
            if (!function.isfunction()) {
                continue;
            }
            try {
                AttachmentScriptingAPI attachApi = new AttachmentScriptingAPI(gunApi, category, attachmentInfo,
                        data.getScriptParams());
                LuaValue result = function.call(
                        CoerceJavaToLua.coerce(attachApi),
                        LuaValue.valueOf(id),
                        CoerceJavaToLua.coerce(value));
                value = ScriptLuaUtil.coerceResult(result, type, value);
            } catch (Exception exception) {
                CgcmGunLib.LOGGER.warn("Attachment {} failed to modify gun property {}={}",
                        attachmentInfo.attachmentLocation(), id, value, exception);
                return value;
            }
        }
        return value;
    }
}
