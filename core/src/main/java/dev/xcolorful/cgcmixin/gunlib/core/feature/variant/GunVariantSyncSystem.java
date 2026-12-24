package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageSyncVariantSets;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IAddServerReloadListenerEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IDatapackSyncEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * F08 服务端数据包重载与同步接线
 * <p>
 * 监听 {@code ADD_SERVER_RELOAD_LISTENER_EVENT} 注册 {@link GunAmmoVariantSetLoader}；
 * 监听 {@code DATAPACK_SYNC_EVENT}（登录 / /reload）把原始集合 JSON 与 display redirection 映射下发给玩家。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunAmmoVariantSetLoader 的 AddReloadListenerEvent / OnDatapackSyncEvent 监听",
        "与 CGC 自身数据包同步一样在 DATAPACK_SYNC_EVENT 发送；客户端显示重定向在 F20 AssetsInstanceManagerMixin 重载后会再次 applyCurrent",
        "未做运行时验证：登录、/reload 与多人同步时序待游戏内测试"
})
public final class GunVariantSyncSystem implements IEventHandler {

    private static final GunVariantSyncSystem INSTANCE = new GunVariantSyncSystem();
    private static boolean registered;

    private GunVariantSyncSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.ADD_SERVER_RELOAD_LISTENER_EVENT);
        register.register(INSTANCE, EventType.DATAPACK_SYNC_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":gun_variant_sync";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case ADD_SERVER_RELOAD_LISTENER_EVENT -> {
                if (event instanceof IAddServerReloadListenerEvent reloadEvent) {
                    reloadEvent.addListener(
                            Objects.requireNonNull(ResourceLocation.tryParse(CgcmGunLib.MOD_ID + ":gun_ammo_variant_sets")),
                            GunAmmoVariantSetLoader.INSTANCE);
                }
            }
            case DATAPACK_SYNC_EVENT -> {
                if (event instanceof IDatapackSyncEvent syncEvent) {
                    syncToPlayers(syncEvent);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void syncToPlayers(IDatapackSyncEvent event) {
        S2CMessageSyncVariantSets message = new S2CMessageSyncVariantSets(
                GunAmmoVariantSetLoader.INSTANCE.getRawJsonMap(),
                GunVariantRegistry.buildDisplayRedirectionMap());
        List<ServerPlayer> players = event.getRelevantPlayers().toList();
        for (ServerPlayer player : players) {
            SendUtils.sendMessageToPlayer(player, message);
        }
    }
}
