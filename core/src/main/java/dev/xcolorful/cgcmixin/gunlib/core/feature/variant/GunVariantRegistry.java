package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 武器变体集合注册表与按枪械 ID 合并逻辑（F08，对应上游 {@code GunVariantRegistry}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "同一武器参与多个变体集合时按集合优先级合并 parts 与 variants；同名部位再按部位优先级排序",
        "使用 volatile 快照替换整张表，避免专用服务端重载线程与客户端同步线程读写同一可变 Map",
        "优先级冲突在合并阶段抛出 GunVariantSetPriorityConflictException（与上游一致）"
})
public final class GunVariantRegistry {

    private static final String MERGED_PRIORITY = "MERGED";

    private static volatile Map<ResourceLocation, GunAmmoVariantSet> byGunId = Collections.emptyMap();

    private GunVariantRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<ResourceLocation, GunAmmoVariantSet> all() {
        return Collections.unmodifiableMap(byGunId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunAmmoVariantSet getByGunId(@Nullable ResourceLocation gunId) {
        return gunId == null ? null : byGunId.get(gunId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabledFor(ItemStack gun) {
        Map<ResourceLocation, GunAmmoVariantSet> current = byGunId;
        return Gunsmith.getGunInfo(gun)
                .map(GunInfo::gunId)
                .filter(current::containsKey)
                .isPresent();
    }

    /**
     * 用完整的变体集合重新生成「枪械 ID -> 生效集合」映射（对应上游 mergeByGunId）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void mergeByGunId(Collection<GunAmmoVariantSet> data) {
        Map<ResourceLocation, List<GunAmmoVariantSet>> unmergedByGunIdPass0 = new HashMap<>();
        for (GunAmmoVariantSet entry : data) {
            for (ResourceLocation gunId : entry.allGunIds()) {
                unmergedByGunIdPass0.computeIfAbsent(gunId, id -> new ArrayList<>(4)).add(entry);
            }
        }
        Map<ResourceLocation, Set<GunAmmoVariantSet>> unmergedByGunIdPass1 = new HashMap<>();
        for (List<GunAmmoVariantSet> pass0 : unmergedByGunIdPass0.values()) {
            Set<ResourceLocation> allGunIds = pass0.stream()
                    .map(GunAmmoVariantSet::allGunIds)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toUnmodifiableSet());
            for (ResourceLocation gunId : allGunIds) {
                unmergedByGunIdPass1.computeIfAbsent(gunId, id -> new HashSet<>()).addAll(pass0);
            }
        }
        Map<ResourceLocation, List<GunAmmoVariantSet>> unmergedByGunIdPass2 = new HashMap<>();
        unmergedByGunIdPass1.forEach((gunId, set) -> unmergedByGunIdPass2.put(gunId, new ArrayList<>(set)));

        Map<ResourceLocation, GunAmmoVariantSet> finalMap = new HashMap<>();
        Map<ResourceLocation, GunAmmoVariantSet> cache = new HashMap<>();

        unmergedByGunIdPass2.forEach((gunId, sets) -> {
            if (sets.size() == 1) {
                finalMap.put(gunId, sets.get(0));
                return;
            }
            GunAmmoVariantSet cached = cache.get(gunId);
            if (cached != null) {
                finalMap.put(gunId, cached);
                return;
            }

            List<GunAmmoVariantSet> sortedSets = new ArrayList<>(sets);
            GunVariantSorting.sortChecked(sortedSets, gunId::toString);
            var masterId = sortedSets.get(0).masterId();

            Set<String> sortedPartNames = new LinkedHashSet<>();
            for (GunAmmoVariantSet set : sortedSets) {
                for (GunAmmoVariantSet.Part part : set.parts()) {
                    sortedPartNames.add(part.name());
                }
            }

            Map<String, List<GunAmmoVariantSet.Part>> unmergedPartMap = new HashMap<>();
            for (GunAmmoVariantSet set : sortedSets) {
                for (GunAmmoVariantSet.Part part : set.parts()) {
                    unmergedPartMap.computeIfAbsent(part.name(), name -> new ArrayList<>()).add(part);
                }
            }

            Map<String, GunAmmoVariantSet.Part> mergedParts = new HashMap<>();
            unmergedPartMap.forEach((name, parts) -> {
                List<GunAmmoVariantSet.Part> sortedParts = new ArrayList<>(parts);
                GunVariantSorting.sortChecked(sortedParts, () -> "%s:%s".formatted(gunId, name));
                Map<Object, GunAmmoVariantSet.Variant> uniqueVariants = new LinkedHashMap<>();
                for (GunAmmoVariantSet.Part part : sortedParts) {
                    for (GunAmmoVariantSet.Variant variant : part.variants()) {
                        uniqueVariants.putIfAbsent(GunVariantSorting.variantEq(variant), variant);
                    }
                }
                mergedParts.put(name,
                        new GunAmmoVariantSet.Part(name, MERGED_PRIORITY, List.copyOf(uniqueVariants.values())));
            });

            List<GunAmmoVariantSet.Part> mergedPartList = sortedPartNames.stream()
                    .map(mergedParts::get)
                    .filter(Objects::nonNull)
                    .toList();
            GunAmmoVariantSet mergedVariantSet =
                    new GunAmmoVariantSet(mergedPartList, MERGED_PRIORITY, masterId);
            finalMap.put(gunId, mergedVariantSet);

            for (ResourceLocation id : mergedVariantSet.allGunIds()) {
                cache.put(id, mergedVariantSet);
            }
        });

        byGunId = finalMap;
    }

    /**
     * 生成客户端显示 redirection 数据：「主枪械 ID -> 该集合全部枪械 ID」
     * <p>
     * 对应上游 {@code injectGunDisplayInstanceRedirectingDataToClient} 构造的映射。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Map<ResourceLocation, List<ResourceLocation>> buildDisplayRedirectionMap() {
        Map<ResourceLocation, List<ResourceLocation>> result = new LinkedHashMap<>();
        byGunId.forEach((gunId, set) -> {
            if (set == null || set.parts().isEmpty()) {
                return;
            }
            GunAmmoVariantSet.Part firstPart = set.parts().get(0);
            if (firstPart.variants().isEmpty()) {
                return;
            }
            ResourceLocation master = set.masterId().orElseGet(() ->
                    firstPart.variants().get(0).getGunIds().stream().findFirst().orElse(null));
            if (master == null) {
                return;
            }
            List<ResourceLocation> ids = new ArrayList<>(set.allGunIds().size() + 1);
            ids.add(master);
            ids.addAll(set.allGunIds());
            result.put(master, ids.subList(1, ids.size()));
        });
        return result;
    }
}
