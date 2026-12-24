package dev.xcolorful.cgcmixin.gunlib.client.feature.firecontrol;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.api.display.GunDisplayExtensionApi;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.TargetSearcherCache;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;

/**
 * F12 客户端火控准星与目标高亮视觉
 * <p>
 * 对应上游 GunsmithLib {@code FireControlVisuals}：
 * <ul>
 *     <li>HUD v1：在锁定目标位置绘制红色 {@code [+]} 标记</li>
 *     <li>HUD v2：按敌我关系着色（敌对红、中立黄、友好青）的程序化准星、选中动画外环，以及超过 16 格距离时的目标名</li>
 *     <li>瞄准方块时的火控落点预测标记（{@link FireControlBlockPrediction}）</li>
 * </ul>
 * CGC 没有 Forge {@code RenderLivingEvent}，全部通过 CGC {@code RENDER_LEVEL_STAGE_EVENT}（缓存视图投影矩阵）
 * 与 {@code RENDER_GUI_EVENT}（屏幕投影绘制）实现；不引入上游 PNG 贴图资产。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游 v2 准星使用 textures/gui/v2_crosshair_*.png 贴图，本实现因禁止新增美术资产改用 GuiGraphics.fill 程序化绘制圆环与十字",
        "上游 v1 通过 Forge RenderLivingEvent 在世界空间绘制 SEE_THROUGH 文字；本实现改为屏幕投影后在 HUD 绘制红色 [+]（不依赖 RenderLivingEvent）",
        "目标搜索与瞄准状态借用上游注释：缓存键为 gameTime + partialTick；选中目标变化时重置外环缩放动画",
        "视图投影矩阵在 AFTER_ENTITIES 阶段取 RenderSystem.getProjectionMatrix() * event.getModelViewMatrix()，与上游 WorldToScreenProjection 一致；FOV 缩放 / 开镜变化由原版投影矩阵自动包含",
        "未做运行时验证：矩阵投影、v1/v2 绘制位置、敌我颜色、方块落点标记与开镜缩放下的观感待游戏内确认"
})
public final class FireControlVisuals implements IEventHandler {

    private static final FireControlVisuals INSTANCE = new FireControlVisuals();
    private static boolean registered;

    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static boolean projectionAvailable;

    private static @Nullable TargetSearcher.SearchResult aiming;
    private static int version = 2;
    private static long lastAimCalculationTime = Long.MIN_VALUE;
    private static float lastAimCalculationPartialTicks;
    private static long lastAimSelectTime;
    private static float lastAimSelectPartialTicks;
    private static @Nullable FireControlBlockPrediction.Prediction blockPrediction;

    private FireControlVisuals() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        TargetSearcherCache.installClientThreadSupplier(
                () -> Minecraft.getInstance().isSameThread() ? Thread.currentThread() : null);
        TargetSearcherCache.registerClient();
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT);
        register.register(INSTANCE, EventType.RENDER_GUI_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":fire_control_visuals";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.RENDER_LEVEL_STAGE_EVENT && event instanceof IRenderLevelStageEvent renderEvent) {
            onRenderLevelStage(renderEvent);
        } else if (eventType == EventType.RENDER_GUI_EVENT && event instanceof IRenderGuiEvent guiEvent) {
            onRenderGui(guiEvent);
        } else {
            this.onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRenderLevelStage(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES) {
            return;
        }
        VIEW_PROJECTION.set(RenderSystem.getProjectionMatrix()).mul(event.getModelViewMatrix());
        Vec3 cameraPosition = event.getCamera_getPosition();
        cameraPos = cameraPosition;
        projectionAvailable = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRenderGui(IRenderGuiEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        refreshCachedAimingEntity(minecraft, event.getPartialTick());
        if (minecraft.options.hideGui) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        TargetSearcher.SearchResult currentAiming = aiming;
        if (currentAiming != null) {
            Vector2f screen = projectToScreen(currentAiming.pos());
            if (screen != null && isOnScreen(screen, minecraft)) {
                if (version == 1) {
                    renderV1(graphics, minecraft.font, screen);
                } else {
                    renderV2(graphics, minecraft, screen, currentAiming);
                }
            }
        }
        FireControlBlockPrediction.Prediction prediction = blockPrediction;
        if (prediction != null) {
            Vector2f screen = projectToScreen(prediction.impactPos());
            if (screen != null && isOnScreen(screen, minecraft)) {
                renderBlockPredictionMarker(graphics, screen);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void refreshCachedAimingEntity(Minecraft minecraft, float partialTick) {
        if (minecraft.level == null) {
            aiming = null;
            blockPrediction = null;
            return;
        }
        long now = minecraft.level.getGameTime();
        if (lastAimCalculationTime == now && lastAimCalculationPartialTicks == partialTick) {
            return;
        }
        lastAimCalculationTime = now;
        lastAimCalculationPartialTicks = partialTick;
        Entity cameraEntity = minecraft.getCameraEntity();
        if (!(cameraEntity instanceof LivingEntity player)) {
            aiming = null;
            blockPrediction = null;
            return;
        }
        TargetSearcher.SearchResult previous = aiming;
        Entity oldEntity = previous != null ? previous.entity() : null;
        ItemStack gunStack = player.getMainHandItem();
        version = GunDisplayExtensionApi.getFireControlHudVersion(gunStack);
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        aiming = gun != null ? TargetSearcher.search(player, gun, partialTick).orElse(null) : null;
        Entity newEntity = aiming != null ? aiming.entity() : null;
        if (newEntity != oldEntity) {
            lastAimSelectTime = now;
            lastAimSelectPartialTicks = partialTick;
            if (newEntity != null) {
                Vec3 pos = aiming != null ? aiming.pos() : Vec3.ZERO;
                CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] fire control hud locked target={} id={} hudVersion={} pos=({}, {}, {})",
                        newEntity.getUUID(), newEntity.getId(), version, pos.x, pos.y, pos.z);
            } else if (oldEntity != null) {
                CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] fire control hud lost target={}", oldEntity.getUUID());
            }
        }
        blockPrediction = minecraft.player != null && gun != null
                ? FireControlBlockPrediction.predict(minecraft.player, gun, partialTick)
                : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Vector2f projectToScreen(Vec3 worldPos) {
        if (!projectionAvailable) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        Vector4f clip = new Vector4f(
                (float) (worldPos.x - cameraPos.x),
                (float) (worldPos.y - cameraPos.y),
                (float) (worldPos.z - cameraPos.z),
                1.0F);
        VIEW_PROJECTION.transform(clip);
        if (!(clip.w > 1.0E-6F)) {
            return null;
        }
        float ndcX = clip.x / clip.w;
        float ndcY = clip.y / clip.w;
        return new Vector2f(
                (ndcX * 0.5F + 0.5F) * width,
                (0.5F - ndcY * 0.5F) * height);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isOnScreen(Vector2f screen, Minecraft minecraft) {
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        return screen.x >= -32.0F && screen.x <= width + 32.0F
                && screen.y >= -32.0F && screen.y <= height + 32.0F;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderV1(GuiGraphics graphics, Font font, Vector2f screen) {
        String glyph = "[+]";
        int color = 0xFFFF5555;
        float width = font.width(glyph);
        graphics.drawString(font, glyph, screen.x - width * 0.5F, screen.y, color, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderV2(GuiGraphics graphics, Minecraft minecraft, Vector2f screen,
                                 TargetSearcher.SearchResult currentAiming) {
        Entity target = currentAiming.entity();
        int faction = iff(minecraft.player, target);
        int color = switch (faction) {
            case -1 -> 0xFFFF5555;
            case 0 -> 0xFFFFFF55;
            default -> 0xFF55FFFF;
        };
        int cx = Math.round(screen.x);
        int cy = Math.round(screen.y);
        drawCrosshair(graphics, cx, cy, color);
        float iconScale = computeIconScale(minecraft, target);
        double now = System.currentTimeMillis() / 1000.0D;
        double rotation = (now % 1.0D) * 360.0D / -2.0D;
        drawPixelRing(graphics, cx, cy, 12.0D * iconScale, color, Math.toRadians(rotation));
        if (target != null && currentAiming.pos().distanceToSqr(cameraPos) > 16.0D * 16.0D) {
            String name = target.getDisplayName().getString();
            float textScale = 0.75F;
            graphics.pose().pushPose();
            graphics.pose().translate((double) cx, (double) (cy - Math.round(12.0F * iconScale) - 10), 0.0D);
            graphics.pose().scale(textScale, textScale, 1.0F);
            graphics.drawString(minecraft.font, name, -minecraft.font.width(name) * 0.5F, 0.0F, color, false);
            graphics.pose().popPose();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float computeIconScale(Minecraft minecraft, @Nullable Entity target) {
        if (target == null || minecraft.level == null) {
            return 1.0F;
        }
        float partialTick = lastAimCalculationPartialTicks;
        double aimTime = (minecraft.level.getGameTime() - lastAimSelectTime)
                + (partialTick - lastAimSelectPartialTicks);
        double alpha = Mth.clamp(aimTime / 10.0D, 0.0D, 1.0D);
        float eased = (float) Math.sqrt(Math.sin(alpha * Math.PI / 2.0D));
        return Mth.lerp(eased, 3.0F, 1.0F);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawCrosshair(GuiGraphics graphics, int cx, int cy, int color) {
        graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
        graphics.fill(cx - 8, cy - 1, cx - 3, cy + 1, color);
        graphics.fill(cx + 3, cy - 1, cx + 8, cy + 1, color);
        graphics.fill(cx - 1, cy - 8, cx + 1, cy - 3, color);
        graphics.fill(cx - 1, cy + 3, cx + 1, cy + 8, color);
        drawPixelRing(graphics, cx, cy, 5.0D, color, 0.0D);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawPixelRing(GuiGraphics graphics, int cx, int cy, double radius, int color, double phase) {
        int points = Math.max(16, (int) Math.ceil(radius * 4.0D));
        for (int i = 0; i < points; i++) {
            double angle = phase + Math.PI * 2.0D * i / points;
            int x = cx + (int) Math.round(Math.cos(angle) * radius);
            int y = cy + (int) Math.round(Math.sin(angle) * radius);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderBlockPredictionMarker(GuiGraphics graphics, Vector2f screen) {
        int color = 0xFFFFAA00;
        int cx = Math.round(screen.x);
        int cy = Math.round(screen.y);
        graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
        graphics.fill(cx - 6, cy - 1, cx - 2, cy + 1, color);
        graphics.fill(cx + 2, cy - 1, cx + 6, cy + 1, color);
        graphics.fill(cx - 1, cy - 6, cx + 1, cy - 2, color);
        graphics.fill(cx - 1, cy + 2, cx + 1, cy + 6, color);
        drawPixelRing(graphics, cx, cy, 4.0D, color, Math.PI / 4.0D);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int iff(@Nullable Entity actor, Entity target) {
        if (target instanceof TraceableEntity traceable && traceable.getOwner() != null && traceable.getOwner() != target) {
            return iff(actor, traceable.getOwner());
        }
        if (target instanceof OwnableEntity ownable && ownable.getOwner() != null && ownable.getOwner() != target) {
            return iff(actor, ownable.getOwner());
        }
        if (actor != null && target.isAlliedTo(actor)) {
            return 1;
        } else if (target instanceof Enemy) {
            return -1;
        } else if (target instanceof NeutralMob) {
            return 0;
        } else {
            return 1;
        }
    }
}
