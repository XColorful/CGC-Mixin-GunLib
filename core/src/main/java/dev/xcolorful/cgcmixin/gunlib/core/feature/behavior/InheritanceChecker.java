package dev.xcolorful.cgcmixin.gunlib.core.feature.behavior;

import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.IntPredicate;

/**
 * 通过方法重写状态推断目标是否可交互的继承检查器。
 * <p>
 * 按参数类型 / 返回类型 / 可见性定位基类方法，不硬编码混淆名或 Mojang 方法名，
 * 在运行时（SRG）与开发环境（Mojang mappings）下均可解析。
 */
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated(comments = {
        "上游使用 ObfuscationReflectionHelper.remapName 反射混淆名；本实现改为按签名在基类层次中解析目标方法，再以解析出的运行时方法名检查子类是否重写",
        "Mob.mobInteract 与 Entity.interact 参数类型相同，通过 protected / public 修饰符区分"
})
final class InheritanceChecker<T> {

    private final Class<T> baseType;
    private final Class<?> declaringClass;
    private final String methodName;
    private final Class<?>[] paramTypes;
    private final Class<?> returnType;
    private final ClassValue<Boolean> cache = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                return isOverridden(type);
            } catch (OutOfMemoryError oom) {
                throw oom;
            } catch (Throwable ex) {
                return false;
            }
        }
    };

    private InheritanceChecker(Class<T> baseType, Class<?> returnType, IntPredicate modifierPredicate,
                               Class<?>... paramTypes) {
        this.baseType = baseType;
        this.returnType = returnType;
        this.paramTypes = paramTypes;
        Method baseMethod = findBaseMethod(baseType, returnType, modifierPredicate, paramTypes);
        if (baseMethod == null) {
            throw new IllegalStateException("Failed to locate base method on " + baseType.getName()
                    + " with params " + Arrays.toString(paramTypes));
        }
        this.methodName = baseMethod.getName();
        this.declaringClass = baseMethod.getDeclaringClass();
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    static <T> InheritanceChecker<T> create(Class<T> baseType, Class<?> returnType,
                                            IntPredicate modifierPredicate, Class<?>... paramTypes) {
        return new InheritanceChecker<>(baseType, returnType, modifierPredicate, paramTypes);
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    boolean isInherited(Class<? extends T> type) {
        return type != null && this.cache.get(type);
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    private boolean isOverridden(Class<?> type) {
        if (type == null || type == this.baseType || type == this.declaringClass) {
            return false;
        }
        Method[] declared = type.getDeclaredMethods();
        for (Method method : declared) {
            if (this.methodName.equals(method.getName())
                    && this.returnType.isAssignableFrom(method.getReturnType())
                    && Arrays.equals(this.paramTypes, method.getParameterTypes())) {
                return true;
            }
        }
        return isOverridden(type.getSuperclass());
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    private static @Nullable Method findBaseMethod(Class<?> type, Class<?> returnType,
                                                   IntPredicate modifierPredicate, Class<?>... paramTypes) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Method method : current.getDeclaredMethods()) {
                if (returnType.isAssignableFrom(method.getReturnType())
                        && Arrays.equals(paramTypes, method.getParameterTypes())
                        && modifierPredicate.test(method.getModifiers())) {
                    return method;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }
}
