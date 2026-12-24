package dev.xcolorful.cgcmixin.gunlib.core.feature.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * 对应上游 GunsmithLib {@code SuspiciousBehaviorFirewall}：判断当前调用栈是否来自
 * 非安全前缀且实现 {@link Enemy} / {@link Goal} / {@link Behavior} 的类（或其外部类）。
 */
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated(comments = {
        "安全前缀在保留上游列表基础上加入 dev.xcolorful. 与 dev.xcolorful.customgun.，避免拦截 CGC 自身弹丸清理路径",
        "游戏层判定改用 Entity.class 所在 ModuleLayer 比较，避免在 core 中引入 Forge 的 FMLLoader"
})
public final class SuspiciousBehaviorFirewall {

    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private static final Set<String> SAFE_PREFIXES = Set.of(
            "com.mojang.",
            "net.minecraft.",
            "net.minecraftforge.",
            "net.neoforged.",
            "net.fabricmc.",
            "com.tacz.",
            "mod.chloeprime.",
            "cn.chloeprime.",
            "dev.xcolorful.",
            "dev.xcolorful.customgun.");

    private static final Set<Class<?>> SUSPICIOUS_PARENTS = Set.of(
            Enemy.class,
            Goal.class,
            Behavior.class);

    private static final ClassValue<Boolean> SCAN_CACHE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(@NotNull Class<?> type) {
            return isSuspiciousClass(type);
        }
    };

    private SuspiciousBehaviorFirewall() {
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    public static boolean isUnderSuspiciousContext() {
        return STACK_WALKER.walk(stack -> stack
                .map(StackWalker.StackFrame::getDeclaringClass)
                .anyMatch(SCAN_CACHE::get));
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    private static boolean isSuspiciousClass(Class<?> clazz) {
        if (clazz.getModule().getLayer() != Entity.class.getModule().getLayer()) {
            return false;
        }
        if (SAFE_PREFIXES.stream().anyMatch(clazz.getName()::startsWith)) {
            return false;
        }
        Class<?> current = clazz;
        do {
            Class<?> candidate = current;
            if (SUSPICIOUS_PARENTS.stream().anyMatch(parent -> parent.isAssignableFrom(candidate))) {
                return true;
            }
        } while ((current = current.getDeclaringClass()) != null);
        return false;
    }
}
