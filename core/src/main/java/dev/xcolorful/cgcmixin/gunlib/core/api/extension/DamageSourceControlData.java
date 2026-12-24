package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code gunsmithlib_extension.damage_source_control} 数据
 * <p>
 * {@code inject_is} / {@code inject_is_not} 仅支持以 {@code #} 开头的伤害类型标签；
 * 具体伤害类型条目会在资源加载阶段记录错误日志并忽略（与上游“不支持注入具体伤害类型”一致）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：伤害类型 ID 在资源加载阶段解析为 ResourceLocation，运行时再按当前世界 DamageType 注册表解析",
        "非 #tag 的 inject_is / inject_is_not 条目在资源加载阶段记录 error 日志并跳过"
})
public final class DamageSourceControlData {

    private final @Nullable ResourceLocation masterType;
    private final @Nullable ResourceLocation masterApType;
    private final @Nullable ResourceLocation explosionMasterType;
    private final List<TagKey<DamageType>> isTags;
    private final List<TagKey<DamageType>> isNotTags;

    private DamageSourceControlData(@Nullable ResourceLocation masterType,
                                    @Nullable ResourceLocation masterApType,
                                    @Nullable ResourceLocation explosionMasterType,
                                    List<TagKey<DamageType>> isTags,
                                    List<TagKey<DamageType>> isNotTags) {
        this.masterType = masterType;
        this.masterApType = masterApType;
        this.explosionMasterType = explosionMasterType;
        this.isTags = isTags;
        this.isNotTags = isNotTags;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DamageSourceControlData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.damage_source_control must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        return new DamageSourceControlData(
                parseMasterType(object, "master_type"),
                parseMasterType(object, "master_type_ap"),
                parseMasterType(object, "master_type_explosion"),
                parseTags(object, "inject_is"),
                parseTags(object, "inject_is_not"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResourceLocation parseMasterType(JsonObject object, String key) {
        String raw = ExtensionJson.getString(object, key, null);
        if (raw == null) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null) {
            CgcmGunLib.LOGGER.error("Invalid damage type id in gunsmithlib_extension.damage_source_control.{}: {}",
                    key, raw);
            return null;
        }
        return id;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<TagKey<DamageType>> parseTags(JsonObject object, String key) {
        String[] entries = ExtensionJson.getStringArray(object, key, new String[0]);
        List<TagKey<DamageType>> result = new ArrayList<>(entries.length);
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(entry.substring(1));
                if (id == null) {
                    CgcmGunLib.LOGGER.error("Invalid damage type tag in gunsmithlib_extension.damage_source_control.{}: {}",
                            key, entry);
                    continue;
                }
                result.add(TagKey.create(Registries.DAMAGE_TYPE, id));
            } else {
                CgcmGunLib.LOGGER.error("""
                        gunsmithlib_extension.damage_source_control.{}: injecting damage type values is not supported, \
                        only #tags are supported. Ignoring '{}'""", key, entry);
            }
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getMasterType() {
        return this.masterType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getMasterApType() {
        return this.masterApType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getExplosionMasterType() {
        return this.explosionMasterType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<TagKey<DamageType>> getIsTags() {
        return this.isTags;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<TagKey<DamageType>> getIsNotTags() {
        return this.isNotTags;
    }
}
