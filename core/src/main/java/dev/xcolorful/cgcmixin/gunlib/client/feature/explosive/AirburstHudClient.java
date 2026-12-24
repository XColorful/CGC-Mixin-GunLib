package dev.xcolorful.cgcmixin.gunlib.client.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSystem;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.OptionalDouble;

/**
 * F13 空爆 HUD：主手枪械启用空爆时在右下角显示 {@code 💥<距离>m}
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 AirburstHUD，位置 width - 78 - font.width(text)、height - 30，颜色 0xffaaaaaa"})
public final class AirburstHudClient implements IEventHandler {

    private static final AirburstHudClient INSTANCE = new AirburstHudClient();
    private static boolean registered;
    private static final Component EXPLOSION_EMOJI = Component.literal("\uD83D\uDCA5").withStyle(ChatFormatting.GOLD);

    private AirburstHudClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.RENDER_GUI_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":airburst_hud";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.RENDER_GUI_EVENT && event instanceof IRenderGuiEvent renderEvent) {
            render(renderEvent.getGuiGraphics());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(player.getMainHandItem()).orElse(null);
        if (gun == null) {
            return;
        }
        OptionalDouble distance = AirburstSystem.getSelectedDistance(gun);
        if (distance.isEmpty()) {
            return;
        }
        Font font = minecraft.font;
        Component text = EXPLOSION_EMOJI.copy().append(Component
                .literal(String.format(Locale.ROOT, "%.0fm", distance.getAsDouble()))
                .withStyle(ChatFormatting.GRAY));
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.drawString(font, text, width - 78 - font.width(text), height - 30, 0xFFAAAAAA);
    }
}
