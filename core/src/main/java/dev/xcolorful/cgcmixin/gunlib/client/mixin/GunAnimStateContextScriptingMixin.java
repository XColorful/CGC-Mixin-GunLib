package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.GunsmithLibAnimationScriptExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.AbstractCommonScriptingExtension;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.ItemAnimStateContext;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

/**
 * 为客户端动画状态机上下文 {@link GunAnimStateContext} 混入 GunsmithLib 共享脚本扩展 API（v1）
 * <p>
 * 对应上游 {@code MixinGunAnimationStateContext}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "仅列入 cgcmgunlibclient.mixins.json，专用服务端不会加载",
        "F24 只提供 v1 共享方法；F25 追加 gunsmithlib_extension() 与 translate / logic_script_params"
})
@Mixin(value = GunAnimStateContext.class, remap = false)
public abstract class GunAnimStateContextScriptingMixin implements AbstractCommonScriptingExtension {

    @Unique
    private final GunsmithLibAnimationScriptExtension cgcm$v2Extension = new GunsmithLibAnimationScriptExtension(this);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public GunsmithLibAnimationScriptExtension gunsmithlib_extension() {
        return this.cgcm$v2Extension;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract ItemStack getGunItem();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract @Nullable IGun getIGun();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract @Nullable GunIndexInstance getGunIndexInstance();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract @Nullable net.minecraft.client.player.LocalPlayer getLocalShooter();

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack gunsmithlib$getCurrentItem() {
        return this.getGunItem();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public IGun gunsmithlib$getGunItemInterface() {
        return this.getIGun();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Optional<LivingEntity> gunsmithlib$getShooter() {
        return Optional.ofNullable(this.getLocalShooter());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean gunsmithlib$isClientSide() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float gunsmithlib$getPartialTick() {
        return ((ItemAnimStateContext) (Object) this).getPartialTicks();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull LuaTable gunsmithlib$getScriptParams() {
        GunIndexInstance index = this.getGunIndexInstance();
        LuaTable params = index != null ? index.getScriptParams() : null;
        return params != null ? params : new LuaTable();
    }

    @NeedHumanReview
    @PureAiGenerated
    public String translate(String langKey, Object... args) {
        if (langKey == null) {
            return "";
        }
        if (args == null || args.length == 0) {
            return I18n.get(langKey);
        }
        return I18n.get(langKey, args);
    }
}
