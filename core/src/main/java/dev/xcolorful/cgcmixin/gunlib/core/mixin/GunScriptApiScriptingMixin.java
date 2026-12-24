package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.AbstractGunScriptAPIExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibLogicScriptExtension;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.luaj.vm2.LuaTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

/**
 * 为 CGC {@link GunScriptApi} 混入 GunsmithLib 逻辑脚本扩展 API（v1）
 * <p>
 * 对应上游 {@code MixinModernKineticGunScriptAPI} 的扩展 API 部分；
 * LuaJ 通过反射调用混入后的 public 方法，v1 默认实现由接口默认方法提供。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "F24 只提供 v1 共享 / 服务端方法；F25 在此混入 gunsmithlib_extension() 与 v2 对象",
        "宿主对象为 GunScriptApi 本身，与上游回调首个参数（api）保持一致"
})
@Mixin(value = GunScriptApi.class, remap = false)
public abstract class GunScriptApiScriptingMixin implements AbstractGunScriptAPIExtension {

    @Unique
    private final GunsmithLibLogicScriptExtension cgcm$v2Extension = new GunsmithLibLogicScriptExtension(this);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public GunsmithLibLogicScriptExtension gunsmithlib_extension() {
        return this.cgcm$v2Extension;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract @Nullable LivingEntity getLivingShooter();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract IGun getIGun();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract ItemStack getGunItem();

    @NeedHumanReview
    @PureAiGenerated
    @Shadow
    public abstract @Nullable LuaTable getScriptParams();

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
        return Optional.ofNullable(this.getLivingShooter());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean gunsmithlib$isClientSide() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float gunsmithlib$getPartialTick() {
        return 1.0F;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull LuaTable gunsmithlib$getScriptParams() {
        LuaTable params = this.getScriptParams();
        return params != null ? params : new LuaTable();
    }
}
