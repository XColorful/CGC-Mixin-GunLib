package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.feature.content.ContentItemParticleTextureFixSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 让 CGC 内容物品的粒子图标取对应纹理方块的粒子模型
 */
@NeedHumanReview
@PureAiGenerated(comments = {"未使用 MixinExtras @WrapMethod；在 resolve 返回处包装 BakedModel 代理，拦截无参及 Forge ModelData 重载的 getParticleIcon"})
@Mixin(ItemOverrides.class)
public abstract class ItemOverridesMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "resolve", at = @At("RETURN"), cancellable = true)
    private void cgcm$useContentParticleTexture(
            BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed,
            CallbackInfoReturnable<BakedModel> cir) {
        BakedModel original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        ItemStack particleStack = ContentItemParticleTextureFixSystem.getParticleStack(stack);
        if (particleStack == stack) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel particleModel = minecraft.getItemRenderer().getModel(particleStack, level, entity, seed);
        if (particleModel == null || particleModel == original) {
            return;
        }
        BakedModel resolvedParticleModel = particleModel.getOverrides().resolve(particleModel, particleStack, level, entity, seed);
        if (resolvedParticleModel == null) {
            return;
        }
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if (("getParticleIcon".equals(name) || "m_6160_".equals(name)) && method.getParameterCount() <= 1) {
                return resolvedParticleModel.getParticleIcon();
            }
            return method.invoke(original, args);
        };
        BakedModel wrapper = (BakedModel) Proxy.newProxyInstance(
                ItemOverridesMixin.class.getClassLoader(),
                new Class<?>[]{BakedModel.class},
                handler);
        cir.setReturnValue(wrapper);
    }
}
