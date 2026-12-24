package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

import java.util.ArrayList;
import java.util.List;

/**
 * 脚本异步任务调度器（按游戏刻）
 * <p>
 * 对应上游 {@code AbstractCommonScriptingExtension.AsyncHelper}；服务端 / 客户端分别监听 CGC
 * {@code SERVER_TICK_EVENT} / {@code CLIENT_TICK_EVENT}。每次执行前检查射手存活且主手枪械 id 未变化，
 * 否则任务终止。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游基于 commons TaskScheduler；CGC 没有等价调度器，这里用 tick 事件与任务列表实现",
        "未做运行时验证：客户端与服务端 tick 事件触发时机、跨 gunId 条件终止与 Lua 回调参数待实测"
})
public final class ScriptAsyncScheduler {

    private static final List<ScheduledTask> SERVER_TASKS = new ArrayList<>();
    private static final List<ScheduledTask> CLIENT_TASKS = new ArrayList<>();
    private static final ServerTickHandler SERVER_HANDLER = new ServerTickHandler();
    private static final ClientTickHandler CLIENT_HANDLER = new ClientTickHandler();
    private static boolean serverRegistered;
    private static boolean clientRegistered;

    private ScriptAsyncScheduler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerServer() {
        if (serverRegistered) {
            return;
        }
        serverRegistered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(SERVER_HANDLER, EventType.SERVER_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerClient() {
        if (clientRegistered) {
            return;
        }
        clientRegistered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(CLIENT_HANDLER, EventType.CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void scheduleDelayed(AbstractCommonScriptingExtension host, String gunLocation,
                                       LuaValue callback, int delayTicks, Object... params) {
        LuaFunction function = ScriptLuaUtil.checkFunction(callback);
        if (host == null || function == null) {
            return;
        }
        ScheduledTask task = new ScheduledTask(host, gunLocation, function, Math.max(0, delayTicks), 0, 1, params, false);
        task.elapsed = 0;
        addTask(host.gunsmithlib$isClientSide(), task);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void scheduleCycled(AbstractCommonScriptingExtension host, String gunLocation,
                                      LuaValue callback, int period, int count, Object... params) {
        LuaFunction function = ScriptLuaUtil.checkFunction(callback);
        if (host == null || function == null || count <= 0) {
            return;
        }
        ScheduledTask task = new ScheduledTask(host, gunLocation, function, Math.max(1, period),
                Math.max(1, period), count, params, true);
        addTask(host.gunsmithlib$isClientSide(), task);
    }

    private static void addTask(boolean clientSide, ScheduledTask task) {
        List<ScheduledTask> list = clientSide ? CLIENT_TASKS : SERVER_TASKS;
        synchronized (list) {
            list.add(task);
        }
    }

    private static void tick(boolean clientSide) {
        List<ScheduledTask> list = clientSide ? CLIENT_TASKS : SERVER_TASKS;
        List<ScheduledTask> snapshot;
        synchronized (list) {
            if (list.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(list);
        }
        for (ScheduledTask task : snapshot) {
            if (task.cancelled) {
                removeTask(list, task);
                continue;
            }
            task.elapsed++;
            boolean shouldRun = task.cycled ? task.elapsed >= task.period : task.elapsed >= task.delay;
            if (!shouldRun) {
                continue;
            }
            if (!isHoldingCurrentWeapon(task.host, task.gunLocation)) {
                task.cancelled = true;
                removeTask(list, task);
                continue;
            }
            try {
                LuaValue result;
                if (task.cycled) {
                    Varargs args = ScriptLuaUtil.varargsWithPrefixAndCounter(task.host, task.counter, task.params);
                    result = task.callback.invoke(args).arg1();
                    task.counter++;
                    task.elapsed = 0;
                    if (task.counter >= task.count || (result.isboolean() && !result.toboolean())) {
                        task.cancelled = true;
                        removeTask(list, task);
                    }
                } else {
                    Varargs args = ScriptLuaUtil.varargsWithPrefix(task.host, task.params);
                    task.callback.invoke(args);
                    task.cancelled = true;
                    removeTask(list, task);
                }
            } catch (Exception exception) {
                CgcmGunLib.LOGGER.warn("Script async callback failed for gun {}", task.gunLocation, exception);
                task.cancelled = true;
                removeTask(list, task);
            }
        }
    }

    private static void removeTask(List<ScheduledTask> list, ScheduledTask task) {
        synchronized (list) {
            list.remove(task);
        }
    }

    private static boolean isHoldingCurrentWeapon(AbstractCommonScriptingExtension host, String gunLocation) {
        LivingEntity shooter = host.gunsmithlib$getShooter().orElse(null);
        if (shooter == null || !shooter.isAlive()) {
            return false;
        }
        ItemStack mainHand = shooter.getMainHandItem();
        GunInfo info = Gunsmith.getGunInfo(mainHand).orElse(null);
        return info != null && info.gunLocation().toString().equals(gunLocation);
    }

    private static final class ScheduledTask {
        final AbstractCommonScriptingExtension host;
        final String gunLocation;
        final LuaFunction callback;
        final int delay;
        final int period;
        final int count;
        final Object[] params;
        final boolean cycled;
        int elapsed;
        int counter;
        boolean cancelled;

        ScheduledTask(AbstractCommonScriptingExtension host, String gunLocation, LuaFunction callback,
                      int delay, int period, int count, Object[] params, boolean cycled) {
            this.host = host;
            this.gunLocation = gunLocation;
            this.callback = callback;
            this.delay = delay;
            this.period = period;
            this.count = count;
            this.params = params;
            this.cycled = cycled;
        }
    }

    private static final class ServerTickHandler implements IEventHandler {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":script_async_server";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.SERVER_TICK_EVENT) {
                tick(false);
            } else {
                onReceiveWrongEvent(eventType);
            }
        }
    }

    private static final class ClientTickHandler implements IEventHandler {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":script_async_client";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.CLIENT_TICK_EVENT) {
                tick(true);
            } else {
                onReceiveWrongEvent(eventType);
            }
        }
    }
}
