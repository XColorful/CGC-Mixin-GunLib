package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 服务端武器变体集合数据包监听器（F08）
 * <p>
 * 目录：{@code data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json}；
 * 解析后合并进 {@link GunVariantRegistry}，同时保留原始 JSON 用于数据包同步时下发给客户端。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "prepare 阶段按文件解析 JSON，单文件解析失败仅记录错误并跳过；apply 阶段合并时优先级冲突异常向上抛出（与上游一致）",
        "raw JSON 以字符串形式保留给 S2CMessageSyncVariantSets；未做运行时验证：/reload、登录同步与冲突报错待游戏内测试"
})
public final class GunAmmoVariantSetLoader
        extends SimplePreparableReloadListener<Map<ResourceLocation, String>> {

    public static final GunAmmoVariantSetLoader INSTANCE = new GunAmmoVariantSetLoader();
    public static final String DIRECTORY = "gunsmithlib/gun_ammo_variant_sets";
    public static final String EXTENSION = ".json";
    private static final FileToIdConverter CONVERTER = new FileToIdConverter(DIRECTORY, EXTENSION);

    private volatile Map<ResourceLocation, String> rawJsonMap = Collections.emptyMap();

    private GunAmmoVariantSetLoader() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public Map<ResourceLocation, String> getRawJsonMap() {
        return this.rawJsonMap;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected @NotNull Map<ResourceLocation, String> prepare(@NotNull ResourceManager resourceManager,
                                                               @NotNull ProfilerFiller profiler) {
        profiler.push("gunsmithlib_gun_ammo_variant_sets");
        Map<ResourceLocation, String> result = new HashMap<>();
        try {
            for (Map.Entry<ResourceLocation, Resource> entry
                    : CONVERTER.listMatchingResources(resourceManager).entrySet()) {
                var entryLocation = CONVERTER.fileToId(entry.getKey());
                try (Reader reader = entry.getValue().openAsReader();
                     JsonReader jsonReader = new JsonReader(reader)) {
                    jsonReader.setLenient(true);
                    JsonElement element = JsonParser.parseReader(jsonReader);
                    result.put(entryLocation, element.toString());
                } catch (Exception e) {
                    CgcmGunLib.LOGGER.error("GunAmmoVariantSetLoader: failed to read variant set {}",
                            entryLocation, e);
                }
            }
        } finally {
            profiler.pop();
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void apply(@NotNull Map<ResourceLocation, String> data,
                         @NotNull ResourceManager resourceManager,
                         @NotNull ProfilerFiller profiler) {
        profiler.push("gunsmithlib_gun_ammo_variant_sets_apply");
        try {
            this.rawJsonMap = Collections.unmodifiableMap(new HashMap<>(data));
            Map<ResourceLocation, GunAmmoVariantSet> parsed = parseRawMap(data);
            GunVariantRegistry.mergeByGunLocation(parsed.values());
        } finally {
            profiler.pop();
        }
    }

    /**
     * 解析「资源位置 -> 原始 JSON 字符串」映射；单条记录失败记录错误并跳过
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Map<ResourceLocation, GunAmmoVariantSet> parseRawMap(
            Map<ResourceLocation, String> rawJsonMap) {
        Map<ResourceLocation, GunAmmoVariantSet> parsed = new HashMap<>();
        for (Map.Entry<ResourceLocation, String> entry : rawJsonMap.entrySet()) {
            try {
                parsed.put(entry.getKey(), GunAmmoVariantSet.parse(entry.getValue()));
            } catch (Exception e) {
                CgcmGunLib.LOGGER.error("GunAmmoVariantSetLoader: failed to parse variant set {}",
                        entry.getKey(), e);
            }
        }
        return parsed;
    }
}
