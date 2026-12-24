package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import dev.xcolorful.cgcmixin.gunlib.client.internal.EnhancedLuaStateMachine;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.luaj.vm2.LuaTable;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 已就绪的动画状态机脚本上下文，用于调用脚本钩子而不依赖当前是否正在渲染枪械模型
 * <p>
 * 对应上游 GunsmithLib {@code AnimScriptReady}。若状态机当前没有上下文，或上下文的枪械物品
 * 不是本次物品栈，则会临时创建一个不可动画的 {@link ClientGunScriptingAPI} 作为上下文。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上下文物品栈比较沿用上游引用比较（==），与 CGC AnimateGeoItemRenderer 把同一 ItemStack 传给 setContext 的行为一致",
        "新建上下文使用 Minecraft#getFrameTime() 填充 partial ticks"
})
public record AnimScriptReady(
        @Nonnull ItemStack stack,
        @Nonnull LuaTable script,
        @Nonnull GunAnimStateContext context
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AnimScriptReady> of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(stack);
        if (display == null) {
            return Optional.empty();
        }
        var asm = display.getAnimStateMachine();
        if (asm == null) {
            return Optional.empty();
        }
        LuaTable script = EnhancedLuaStateMachine.getScript(asm).orElse(null);
        if (script == null) {
            return Optional.empty();
        }
        GunAnimStateContext existing = asm.getContext();
        GunAnimStateContext context = existing != null && existing.getGunItem() == stack
                ? existing
                : Util.make(new ClientGunScriptingAPI(), ctx -> {
                    ctx.setPartialTicks(Minecraft.getInstance().getFrameTime());
                    ctx.setCurrentGunItem(stack);
                });
        return Optional.of(new AnimScriptReady(stack, script, context));
    }

    @NeedHumanReview
    @PureAiGenerated
    public void runWithContext(Runnable code) {
        supplyWithContext(() -> {
            code.run();
            return (Void) null;
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T> T supplyWithContext(Supplier<T> code) {
        GunAnimStateContext ctx = this.context;
        ItemStack before = ctx.getGunItem();
        if (before == this.stack) {
            return code.get();
        }
        try {
            ctx.setCurrentGunItem(this.stack);
            return code.get();
        } finally {
            ctx.setCurrentGunItem(before);
        }
    }
}
