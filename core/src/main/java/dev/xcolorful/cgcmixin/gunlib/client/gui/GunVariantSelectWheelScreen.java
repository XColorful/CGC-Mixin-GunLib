package dev.xcolorful.cgcmixin.gunlib.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.xcolorful.cgcmixin.gunlib.client.api.display.GunDisplayExtensionApi;
import dev.xcolorful.cgcmixin.gunlib.client.input.SwitchPartOrAmmoTypeKey;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.C2SMessageQueryVariantAmmo;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.C2SMessageSelectVariant;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * F08 武器变体选择轮盘（对应上游 {@code GunVariantSelectWheelScreen}）
 * <p>
 * 长按切换部位 / 弹种按键打开；显示 variant_name / variant_icon（F20 显示扩展），
 * 无自定义图标时回退为弹药物品图标并向服务端查询背包可用弹药数量。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "不引入上游 unknown_entry.png 美术资源：无有效枪械数据时直接显示暗红色枪械 ID 与占位符",
        "扇形绘制沿用上游 Tesselator + position_color shader；未做运行时验证：轮盘渲染、鼠标悬停区域判定与弹药数量显示待游戏内测试"
})
public class GunVariantSelectWheelScreen extends Screen {

    private static final int ITEM_RADIUS = 80;
    private static final int ITEM_HALF_THICKNESS = 32;
    private static final int SEGMENTS_PER_SLOT = 20;

    private final List<ResourceLocation> gunLocations;
    private final List<Component> names = new ArrayList<>();
    private final List<ItemStack> itemIcons = new ArrayList<>();
    private final List<@Nullable ResourceLocation> textureIcons = new ArrayList<>();
    private final List<Integer> backpackAmmoCounts = new ArrayList<>();
    private int selectedIndex = -1;

    public GunVariantSelectWheelScreen(List<ResourceLocation> gunLocations) {
        this(gunLocations, Component.translatable("gunsmithlib.screen.variant_select.title"));
    }

    public GunVariantSelectWheelScreen(List<ResourceLocation> gunLocations, Component title) {
        super(title);
        this.gunLocations = List.copyOf(gunLocations);
        initNamesAndIcons();
        fetchBackpackAmmoCounts();
    }

    @NeedHumanReview
    @PureAiGenerated
    private void initNamesAndIcons() {
        LocalPlayer player = Minecraft.getInstance().player;
        for (var gunLocation : this.gunLocations) {
            ItemStack probe = Gunsmith.createGunItemFromId(gunLocation);
            GunInfo gun = Gunsmith.getGunInfo(probe).orElse(null);
            if (gun == null) {
                this.names.add(Component.literal(gunLocation.toString()).withStyle(ChatFormatting.DARK_RED));
                this.itemIcons.add(ItemStack.EMPTY);
                this.textureIcons.add(null);
                this.backpackAmmoCounts.add(0);
                continue;
            }
            var ammoLocation = gun.index().getGunData().getAmmoLocation();
            ItemStack ammoItem = Gunsmith.createAmmoItemFromId(ammoLocation);
            String variantName = GunDisplayExtensionApi.getVariantName(probe);
            if (variantName != null) {
                this.names.add(Component.translatable(variantName));
            } else {
                this.names.add(ammoItem.getHoverName());
            }
            var variantIconLocation = GunDisplayExtensionApi.getVariantIcon(probe);
            if (variantIconLocation != null) {
                this.textureIcons.add(variantIconLocation);
                this.itemIcons.add(ItemStack.EMPTY);
                this.backpackAmmoCounts.add(-1);
            } else {
                this.textureIcons.add(null);
                this.itemIcons.add(ammoItem);
                this.backpackAmmoCounts.add(scanLocalAmmoCount(player, gun));
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int scanLocalAmmoCount(@Nullable LocalPlayer player, GunInfo gun) {
        if (player == null) {
            return 0;
        }
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (shooter.cgc$hasInfiniteAmmoFeed()) {
            return Integer.MAX_VALUE;
        }
        int count;
        if (gun.iGun().useDummyAmmo(gun.gunItem())) {
            count = gun.iGun().getDummyAmmoCount(gun.gunItem());
        } else {
            count = gun.iGun().getInventoryAmmoCount(player, gun.gunItem());
        }
        return count >= AmmoVariantSystem.MAX_DISPLAYED_AMMO_SCANNED ? Integer.MAX_VALUE : count;
    }

    @NeedHumanReview
    @PureAiGenerated
    private void fetchBackpackAmmoCounts() {
        for (int i = 0; i < this.gunLocations.size(); i++) {
            if (!this.itemIcons.get(i).isEmpty()) {
                SendUtils.sendMessageToServer(new C2SMessageQueryVariantAmmo(this.gunLocations.get(i), i));
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void receiveBackpackAmmoCount(int slot, int count) {
        if (slot >= 0 && slot < this.backpackAmmoCounts.size()) {
            this.backpackAmmoCounts.set(slot, count);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMouseOverSlot(
            double mouseX, double mouseY, double centerX, double centerY,
            double innerR, double outerR, double startAngle, double endAngle) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < innerR || dist > outerR) {
            return false;
        }
        double angle = Math.atan2(dy, dx);
        if (angle < -Math.PI / 2) {
            angle += 2 * Math.PI;
        }
        if (startAngle < -Math.PI / 2) {
            startAngle += 2 * Math.PI;
        }
        if (endAngle < -Math.PI / 2) {
            endAngle += 2 * Math.PI;
        }
        return endAngle < startAngle
                ? (angle >= startAngle || angle <= endAngle)
                : (angle >= startAngle && angle <= endAngle);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.selectedIndex = -1;
        if (this.gunLocations.isEmpty()) {
            return;
        }

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        double angleStep = 2 * Math.PI / this.gunLocations.size();
        int innerRadius = ITEM_RADIUS - ITEM_HALF_THICKNESS;
        int outerRadius = ITEM_RADIUS + ITEM_HALF_THICKNESS;

        for (int i = 0; i < this.gunLocations.size(); i++) {
            double startAngle = angleStep * i - Math.PI / 2 - angleStep / 2;
            double endAngle = startAngle + angleStep;
            boolean isSelected = isMouseOverSlot(mouseX, mouseY, centerX, centerY,
                    innerRadius, outerRadius, startAngle, endAngle);
            if (isSelected) {
                this.selectedIndex = i;
            }
            int sectorColor = isSelected ? -0x3f000001 : 0x40FFFFFF;
            drawSector(graphics.pose(), centerX, centerY, innerRadius, outerRadius,
                    startAngle, endAngle, SEGMENTS_PER_SLOT, sectorColor);

            double itemAngle = (startAngle + endAngle) / 2;
            float x = (float) (centerX + ITEM_RADIUS * Math.cos(itemAngle));
            float y = (float) (centerY + ITEM_RADIUS * Math.sin(itemAngle));
            ItemStack itemIcon = this.itemIcons.get(i);
            @Nullable var textureIconLocation = this.textureIcons.get(i);

            PoseStack poseStack = graphics.pose();
            poseStack.pushPose();
            {
                poseStack.translate(x, y, 0);
                poseStack.scale(2.0F, 2.0F, 2.0F);
                if (textureIconLocation != null) {
                    graphics.blit(textureIconLocation, -8, -8, 0, 0, 16, 16, 16, 16);
                } else if (!itemIcon.isEmpty()) {
                    graphics.renderItem(itemIcon, -8, -8);
                } else {
                    graphics.drawString(this.font, "?", -4, -4, 0xFFAA0000, true);
                }
            }
            poseStack.popPose();

            boolean willRenderCount = !itemIcon.isEmpty();
            int ammoCount;
            if (willRenderCount) {
                ammoCount = this.backpackAmmoCounts.get(i);
                String ammoCountText = ammoCount == Integer.MAX_VALUE ? "∞" : (ammoCount < 0 ? "" : String.valueOf(ammoCount));
                int textWidth = this.font.width(ammoCountText);
                int textHeight = this.font.lineHeight;
                poseStack.pushPose();
                {
                    poseStack.translate(x, y + 20, 0);
                    graphics.drawString(this.font, ammoCountText, -textWidth / 2, -textHeight / 2,
                            ammoCount <= 0 ? 0xFFFF0000 : 0xFFFFFFFF, true);
                }
                poseStack.popPose();
            } else {
                ammoCount = 1;
            }
            if (isSelected) {
                Component name = this.names.get(i);
                int nameWidth = this.font.width(name);
                int nameColor = ammoCount <= 0 ? 0xFFFF0000 : 0xFFFFFFFF;
                graphics.drawString(this.font, name, (this.width - nameWidth) / 2,
                        (this.height - this.font.lineHeight) / 2, nameColor, true);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawSector(PoseStack pose, int centerX, int centerY,
                                   double innerR, double outerR,
                                   double startRad, double endRad,
                                   int segments, int color) {
        Tesselator tesselator = Tesselator.getInstance();
        var buffer = tesselator.getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        int alpha = (color >> 24) & 0xFF;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        for (int i = 0; i < segments; i++) {
            double angle = startRad + (endRad - startRad) * i / segments;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            float x1 = (float) (centerX + outerR * cos);
            float y1 = (float) (centerY + outerR * sin);
            float x2 = (float) (centerX + innerR * cos);
            float y2 = (float) (centerY + innerR * sin);
            buffer.vertex(pose.last().pose(), x1, y1, 0f).color(red, green, blue, alpha).endVertex();
            buffer.vertex(pose.last().pose(), x2, y2, 0f).color(red, green, blue, alpha).endVertex();
        }
        tesselator.end();
        RenderSystem.disableBlend();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (SwitchPartOrAmmoTypeKey.matchesKey(keyCode, scanCode)) {
            switchVariant();
            return false;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (SwitchPartOrAmmoTypeKey.matchesMouse(button)) {
            switchVariant();
            return false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @NeedHumanReview
    @PureAiGenerated
    private void switchVariant() {
        if (this.selectedIndex >= 0) {
            SendUtils.sendMessageToServer(new C2SMessageSelectVariant(this.selectedIndex));
        }
        onClose();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
