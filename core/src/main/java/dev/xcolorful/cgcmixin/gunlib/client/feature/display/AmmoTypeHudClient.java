package dev.xcolorful.cgcmixin.gunlib.client.feature.display;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.config.AmmoTypeHudMode;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.client.mixin.GuiOverlayMessageAccessor;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.gui.overlay.gunhud._GunHudState;
import dev.xcolorful.customgun.client.resource.assets.display.AmmoDisplay;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAmmoIndexInstance;
import dev.xcolorful.customgun.client.util.ClientGuiUtils;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.index.AmmoIndex;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F21 弹药类型 HUD：在 CGC 枪械 HUD（action bar 文本）后追加当前弹药类型名称，
 * 并在 action bar 显示期间于其左侧绘制弹药类型槽位图标
 * <p>
 * 对应上游 GunsmithLib {@code AmmoTypeHud} 与 {@code MixinGunHudOverlay} 的弹种显示部分。
 * CGC 1.20.1 没有 TaCZ {@code GunHudOverlay}，名称直接并入 {@code _GunHudBuilder} 生成的
 * action bar 文本，图标通过 {@code RENDER_GUI_EVENT} 按原版 action bar 几何位置绘制。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "名称：DISABLE 保持 CGC 原样；ENABLE 原色（保留 § 格式）；STYLED 去除格式并使用统一色 #D0D0D0",
        "图标：DISABLE 不显示；ENABLE 原样显示槽位贴图；STYLED 降级为原版着色统一乘 #D0D0D0（不新增 ammo_type 着色器资源）",
        "图标仅在 CGC 枪械 HUD action bar 文本仍处于显示状态（overlayMessageTime > 0 且文本匹配）时绘制，位置按原版 action bar 布局左移",
        "未做运行时验证：action bar 叠加位置、淡出与着色效果待游戏内测试"
})
public final class AmmoTypeHudClient implements IEventHandler {

    public static final int ICON_WIDTH = 16;
    public static final int ICON_HEIGHT = 16;
    public static final String SPLIT_TEXT = "×";

    private static final AmmoTypeHudClient INSTANCE = new AmmoTypeHudClient();
    private static boolean registered;
    private static volatile @Nullable String lastGunHudMessage;

    private AmmoTypeHudClient() {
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
        return CgcmGunLib.MOD_ID + ":ammo_type_hud";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.RENDER_GUI_EVENT && event instanceof IRenderGuiEvent renderEvent) {
            render(renderEvent);
        }
    }

    /**
     * 在 CGC 枪械 HUD 消息后追加弹药类型名称，并记录消息用于图标显示判定
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Component decorateMessage(ItemStack gunItem, Component original) {
        String rawName = getAmmoName(gunItem);
        if (rawName == null || rawName.isEmpty()) {
            lastGunHudMessage = null;
            return original;
        }
        AmmoTypeHudMode nameMode = GunLibClientConfig.getHudAmmoTypeNameOption();
        Component result = original;
        if (nameMode != AmmoTypeHudMode.DISABLE) {
            Component name = nameMode == AmmoTypeHudMode.STYLED
                    ? Component.literal(ChatFormatting.stripFormatting(rawName))
                    .withStyle(Style.EMPTY.withColor(0xD0D0D0))
                    : Component.literal(rawName);
            result = original.copy()
                    .append(Component.literal(" "))
                    .append(name);
        }
        if (GunLibClientConfig.getHudAmmoTypeIconOption() != AmmoTypeHudMode.DISABLE
                && getSlotTexture(gunItem) != null) {
            lastGunHudMessage = result.getString();
        } else {
            lastGunHudMessage = null;
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getAmmoName(ItemStack gunItem) {
        AmmoIndex ammoIndex = getAmmoIndex(gunItem);
        if (ammoIndex == null || ammoIndex.getNameLang() == null) {
            return null;
        }
        return I18n.get(ammoIndex.getNameLang());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getSlotTexture(ItemStack gunItem) {
        AmmoIndex ammoIndex = getAmmoIndex(gunItem);
        if (ammoIndex == null) {
            return null;
        }
        ResourceLocation ammoLocation = ammoIndexLocation(gunItem);
        AmmoDisplay display = null;
        if (ammoLocation != null) {
            ClientAmmoIndexInstance instance = ClientResourceApi.getClientAmmoIndexInstance(ammoLocation);
            if (instance != null) {
                display = instance.getAmmoDisplay();
            }
        }
        if (display == null) {
            ResourceLocation displayLocation = ammoIndex.getDisplayIndexLocation();
            display = displayLocation == null ? null : ClientResourceApi.getAmmoDisplay(displayLocation);
        }
        if (display == null) {
            return null;
        }
        ResourceLocation texture = display.getSlotTextureLocation();
        return texture == null || ResourceTag.NULL_LOCATION.equals(texture) ? null : texture;
    }

    private static @Nullable AmmoIndex getAmmoIndex(ItemStack gunItem) {
        ResourceLocation ammoLocation = ammoIndexLocation(gunItem);
        return ammoLocation == null ? null : ResourceApi.getAmmoIndex(ammoLocation);
    }

    private static @Nullable ResourceLocation ammoIndexLocation(ItemStack gunItem) {
        if (gunItem == null || gunItem.isEmpty()) {
            return null;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunItem).orElse(null);
        return gun == null ? null : gun.index().getGunData().getAmmoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void render(IRenderGuiEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator() || minecraft.options.hideGui) {
            return;
        }
        AmmoTypeHudMode iconMode = GunLibClientConfig.getHudAmmoTypeIconOption();
        if (iconMode == AmmoTypeHudMode.DISABLE) {
            return;
        }
        String trackedMessage = lastGunHudMessage;
        if (trackedMessage == null) {
            return;
        }
        Gui gui = minecraft.gui;
        Component overlay = ClientGuiUtils.getActionBarMessage(gui);
        if (overlay == null) {
            return;
        }
        String expected = _GunHudState.SPECIAL_PREFIX + trackedMessage + _GunHudState.SPECIAL_SUFFIX;
        if (!expected.equals(overlay.getString())) {
            return;
        }
        int overlayTime = ((GuiOverlayMessageAccessor) (Object) gui).cgcm$getOverlayMessageTime();
        if (overlayTime <= 0) {
            return;
        }
        float remaining = (float) overlayTime - event.getPartialTick();
        int alpha = Math.min(255, (int) (remaining * 255.0F / 20.0F));
        if (alpha <= 8) {
            return;
        }
        ResourceLocation texture = getSlotTexture(player.getMainHandItem());
        if (texture == null) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int textWidth = font.width(overlay);
        int splitWidth = font.width(SPLIT_TEXT);
        int textX = width / 2 - textWidth / 2;
        int textY = height - 68 - 4;
        int splitX = textX - 2 - splitWidth;
        int iconX = splitX - 2 - ICON_WIDTH;
        int iconY = textY - (ICON_HEIGHT - 9) / 2;
        graphics.drawString(font, SPLIT_TEXT, splitX, textY, 0xF0F0F0 | (alpha << 24), false);

        float tint = iconMode == AmmoTypeHudMode.STYLED ? 0xD0 / 255.0F : 1.0F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShaderColor(tint, tint, tint, alpha / 255.0F);
            graphics.blit(texture, iconX, iconY, 0, 0, ICON_WIDTH, ICON_HEIGHT, ICON_WIDTH, ICON_HEIGHT);
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
