package dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip;

import dev.xcolorful.cgcmixin.gunlib.client.api.tooltip.GunTooltipEvent;
import dev.xcolorful.cgcmixin.gunlib.client.api.tooltip.RenderGunTooltipTextEvent;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.DescriptionalAffixData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.gun._ChargingData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 描述性词缀：读取 gun display 扩展 {@code descriptional_affixes} 并叠加按枪械数据自动判断的内置词缀
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：基于 CGC GunData / GunDisplay 扩展原始 JSON 判断内置词缀",
        "内置词缀数据存在但对应玩法系统（F09/F10/F11/F12/F13/F06）尚未实现时仅反映数据，不提供玩法行为",
        "枪盾仅检查枪械扩展，未合并配件扩展"
})
public final class DescriptionalGunAffix implements ICustomEventHandler {

    private static final int MARGIN = 4;
    private static final int LINE_HEIGHT = 10;
    private static final String PREFIX_KEY = "gunsmithlib.affix.prefix";
    private static final String ARCANA_MOD_ID = "taczexpands";

    private static final DescriptionalGunAffix INSTANCE = new DescriptionalGunAffix();

    private DescriptionalGunAffix() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, GunTooltipEvent.ComputeWidth.class);
        register.register(INSTANCE, GunTooltipEvent.ComputeHeight.class);
        register.register(INSTANCE, RenderGunTooltipTextEvent.AfterBaseInfo.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return "cgcmgunlib:descriptional_gun_affix";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof GunTooltipEvent.ComputeWidth widthEvent) {
            onComputeWidth(widthEvent);
        } else if (event instanceof GunTooltipEvent.ComputeHeight heightEvent) {
            onComputeHeight(heightEvent);
        } else if (event instanceof RenderGunTooltipTextEvent.AfterBaseInfo renderEvent) {
            onRender(renderEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onComputeWidth(GunTooltipEvent.ComputeWidth event) {
        GunInfo gun = event.getGunInfo().orElse(null);
        if (gun == null) {
            return;
        }
        List<AffixLine> lines = collectLines(gun);
        if (lines.isEmpty()) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        for (AffixLine line : lines) {
            Component rendered = line.prefix() ? withPrefix(line.text()) : line.text();
            event.pumpWidth(font.width(rendered));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onComputeHeight(GunTooltipEvent.ComputeHeight event) {
        GunInfo gun = event.getGunInfo().orElse(null);
        if (gun == null) {
            return;
        }
        List<AffixLine> lines = collectLines(gun);
        if (!lines.isEmpty()) {
            event.pumpHeight(MARGIN + lines.size() * LINE_HEIGHT);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRender(RenderGunTooltipTextEvent.AfterBaseInfo event) {
        GunInfo gun = event.getGunInfo().orElse(null);
        if (gun == null) {
            return;
        }
        List<AffixLine> lines = collectLines(gun);
        if (lines.isEmpty()) {
            return;
        }
        boolean first = true;
        for (AffixLine line : lines) {
            if (first) {
                event.pumpHeight(MARGIN);
                first = false;
            }
            event.enqueue(ctx -> renderLine(ctx, line.text(), line.prefix()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<AffixLine> collectLines(GunInfo gun) {
        List<AffixLine> lines = new ArrayList<>();
        DescriptionalAffixData configured = getAffixData(gun);
        if (configured != null) {
            configured.getBefore().ifPresent(before -> appendConfigured(lines, before));
        }
        Optional<List<String>> replace = configured == null ? Optional.empty() : configured.getReplace();
        if (replace.isPresent()) {
            appendConfigured(lines, replace.get());
        } else {
            appendBuiltin(lines, gun);
        }
        if (configured != null) {
            configured.getAfter().ifPresent(after -> appendConfigured(lines, after));
        }
        return lines;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void appendConfigured(List<AffixLine> lines, List<String> configuredLines) {
        for (String line : configuredLines) {
            if (line == null) {
                continue;
            }
            boolean hasPrefix = I18n.get(line).startsWith("§|");
            lines.add(new AffixLine(Component.translatable(line).withStyle(ChatFormatting.WHITE), !hasPrefix));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void appendBuiltin(List<AffixLine> lines, GunInfo gun) {
        if (shouldHintArcanaInstallation(gun)) {
            lines.add(new AffixLine(Component.translatable("gunsmithlib.affix.arcana_hint"), false));
        }
        if (isExplosive(gun)) {
            lines.add(affixLine("gunsmithlib.affix.explosive"));
        }
        if (isProgrammableExplosive(gun)) {
            lines.add(affixLine("gunsmithlib.affix.explosive_prgrammable"));
        }
        if (isChildBullet(gun)) {
            lines.add(affixLine(isClusterBomb(gun) ? "gunsmithlib.affix.cluster" : "gunsmithlib.affix.frag"));
        }
        if (hasDebuff(gun)) {
            lines.add(affixLine("gunsmithlib.affix.debuff"));
        }
        if (isFireControl(gun)) {
            lines.add(affixLine(isWeakAimAssist(gun) ? "gunsmithlib.affix.aim_assist" : "gunsmithlib.affix.fire_control"));
        }
        if (isChargeable(gun)) {
            lines.add(affixLine("gunsmithlib.affix.chargeable"));
        }
        if (isHeat(gun)) {
            lines.add(affixLine("gunsmithlib.affix.heat"));
        }
        if (isShield(gun)) {
            lines.add(affixLine("gunsmithlib.affix.shield"));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static AffixLine affixLine(String key) {
        return new AffixLine(Component.translatable(key).withStyle(ChatFormatting.WHITE), true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int renderLine(RenderGunTooltipTextEvent.RenderContext ctx,
                                  Component text,
                                  boolean addPrefix) {
        Component realText = addPrefix ? withPrefix(text) : text;
        ctx.font().drawInBatch(realText, ctx.x(), ctx.y(), 0xFFFFFF, false, ctx.matrix(), ctx.buffer(),
                Font.DisplayMode.NORMAL, 0, 0xF000F0);
        return LINE_HEIGHT;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Component withPrefix(Component content) {
        return Component.literal("")
                .append(Component.translatable(PREFIX_KEY).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                .append(content);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable DescriptionalAffixData getAffixData(GunInfo gun) {
        GunsmithLibSharedDataExtension displayExtension = getDisplayExtension(gun);
        return displayExtension == null ? null : displayExtension.getDescriptionalAffixData();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunsmithLibSharedDataExtension getGunExtension(GunInfo gun) {
        return GunsmithLibExtensions.get(gun.index().getGunData());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunsmithLibSharedDataExtension getDisplayExtension(GunInfo gun) {
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gun.gunStack());
        return display == null ? null : GunsmithLibExtensions.get(display.getPojo());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunsmithLibSharedDataExtension getAmmoExtension(GunInfo gun) {
        ResourceLocation ammoLocation = gun.index().getGunData().getAmmoLocation();
        return ammoLocation == null ? null : GunsmithLibExtensions.get(ResourceApi.getAmmoIndex(ammoLocation));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isExplosive(GunInfo gun) {
        return gun.index().getGunData().getBulletData().getExplosionData().getEnableExplode();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable JsonObject gunExplosiveData(GunInfo gun) {
        return objectField(getGunExtension(gun), "gun_explosive");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isProgrammableExplosive(GunInfo gun) {
        if (!isExplosive(gun)) {
            return false;
        }
        JsonObject data = gunExplosiveData(gun);
        if (data == null) {
            return false;
        }
        return doubleField(data, "proximity_fuse_distance", 0.0D) > 0.0D
                || hasNumber(data, "airburst_rangefinder_max_distance")
                || hasArrayItems(data.get("airburst_distances"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isChildBullet(GunInfo gun) {
        JsonObject data = gunExplosiveData(gun);
        return data != null && objectField(data, "fragments") != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isClusterBomb(GunInfo gun) {
        JsonObject data = gunExplosiveData(gun);
        JsonObject fragments = data == null ? null : objectField(data, "fragments");
        String configId = stringField(fragments, "config_id");
        if (configId == null) {
            return false;
        }
        ResourceLocation location = CustomGun.getMcRegistry().createResourceLocation(configId);
        if (location == null) {
            return false;
        }
        GunIndexInstance source = ResourceApi.getGunIndexInstance(location);
        return source != null && source.getGunData().getBulletData().getExplosionData().getEnableExplode();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasDebuff(GunInfo gun) {
        return hasHarmfulPotionEffect(getGunExtension(gun)) || hasHarmfulPotionEffect(getAmmoExtension(gun));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasHarmfulPotionEffect(@Nullable GunsmithLibSharedDataExtension extension) {
        if (extension == null) {
            return false;
        }
        JsonElement element = extension.getProperty("potion_effects");
        if (element == null || !element.isJsonArray()) {
            return false;
        }
        JsonArray array = element.getAsJsonArray();
        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                continue;
            }
            String effectId = stringField(entry.getAsJsonObject(), "effect_id");
            if (effectId == null) {
                continue;
            }
            ResourceLocation location = CustomGun.getMcRegistry().createResourceLocation(effectId);
            if (location == null) {
                continue;
            }
            MobEffect effect = CustomGun.getMcRegistry().getMobEffect(location);
            if (effect != null && effect.getCategory() == MobEffectCategory.HARMFUL) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isFireControl(GunInfo gun) {
        JsonObject fireControl = objectField(getGunExtension(gun), "fire_control");
        return doubleField(fireControl, "angular_range", 0.0D) > 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isWeakAimAssist(GunInfo gun) {
        JsonObject fireControl = objectField(getGunExtension(gun), "fire_control");
        return doubleField(fireControl, "angular_range", 0.0D) < 12.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isChargeable(GunInfo gun) {
        GunsmithLibSharedDataExtension extension = getGunExtension(gun);
        if (objectField(extension, "battery") != null || objectField(extension, "battery_v2") != null) {
            return true;
        }
        FireModeType fireMode = gun.getFireMode();
        _ChargingData chargingData = gun.index().getGunData().getChargingData().get(fireMode);
        return chargingData != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isHeat(GunInfo gun) {
        if (gun.index().getGunData().getHeatData() == null) {
            return false;
        }
        GunsmithLibSharedDataExtension display = getDisplayExtension(gun);
        if (display == null) {
            return true;
        }
        JsonElement hide = display.getProperty("hide_heat_bar_overlay");
        return hide == null || !hide.isJsonPrimitive() || !hide.getAsJsonPrimitive().isBoolean()
                || !hide.getAsBoolean();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isShield(GunInfo gun) {
        JsonObject shield = objectField(getGunExtension(gun), "shield");
        return doubleField(shield, "block_vanilla_damage_angle", 0.0D) > 0.0D
                || doubleField(shield, "block_bullet_damage_angle", 0.0D) > 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean shouldHintArcanaInstallation(GunInfo gun) {
        if (!GunLibClientConfig.isHintArcanaInstallationEnabled()
                || CustomGun.getMcRegistry().isModLoaded(ARCANA_MOD_ID)) {
            return false;
        }
        JsonObject arcanaExtras = objectField(getGunExtension(gun), "arcana_extras");
        return arcanaExtras != null && hasArrayItems(arcanaExtras.get("ammo_types"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable JsonObject objectField(@Nullable GunsmithLibSharedDataExtension extension, String key) {
        if (extension == null) {
            return null;
        }
        return objectField(extension.getProperty(key));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable JsonObject objectField(@Nullable JsonObject object, String key) {
        return object == null ? null : objectField(object.get(key));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable JsonObject objectField(@Nullable JsonElement element) {
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable String stringField(@Nullable JsonObject object, String key) {
        if (object == null || !object.has(key)) {
            return null;
        }
        JsonElement element = object.get(key);
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isString() ? element.getAsString() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double doubleField(@Nullable JsonObject object, String key, double defaultValue) {
        if (object == null || !object.has(key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()
                ? element.getAsDouble()
                : defaultValue;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasNumber(@Nullable JsonObject object, String key) {
        if (object == null || !object.has(key)) {
            return false;
        }
        JsonElement element = object.get(key);
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasArrayItems(@Nullable JsonElement element) {
        return element != null && element.isJsonArray() && element.getAsJsonArray().size() > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private record AffixLine(Component text, boolean prefix) {
    }
}
