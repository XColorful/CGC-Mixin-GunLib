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

    private static volatile Map<ResourceLocation, GunAmmoVariantSet> byGunLocation = Collections.emptyMap();

    private GunVariantRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<ResourceLocation, GunAmmoVariantSet> all() {
        return Collections.unmodifiableMap(byGunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunAmmoVariantSet getByGunLocation(@Nullable ResourceLocation gunLocation) {
        return gunLocation == null ? null : byGunLocation.get(gunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabledFor(ItemStack gun) {
        Map<ResourceLocation, GunAmmoVariantSet> current = byGunLocation;
        return Gunsmith.getGunInfo(gun)
                .map(GunInfo::gunLocation)
                .filter(current::containsKey)
                .isPresent();
    }

    /**
     * 用完整的变体集合重新生成「枪械 ID -> 生效集合」映射（对应上游 mergeByGunLocation）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void mergeByGunLocation(Collection<GunAmmoVariantSet> data) {
        Map<ResourceLocation, List<GunAmmoVariantSet>> unmergedByGunLocationPass0 = new HashMap<>();
        for (GunAmmoVariantSet entry : data) {
            for (var gunLocation : entry.allGunLocations()) {
                unmergedByGunLocationPass0.computeIfAbsent(gunLocation, id -> new ArrayList<>(4)).add(entry);
            }
        }
        Map<ResourceLocation, Set<GunAmmoVariantSet>> unmergedByGunLocationPass1 = new HashMap<>();
        for (List<GunAmmoVariantSet> pass0 : unmergedByGunLocationPass0.values()) {
            Set<ResourceLocation> allGunLocations = pass0.stream()
                    .map(GunAmmoVariantSet::allGunLocations)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toUnmodifiableSet());
            for (var gunLocation : allGunLocations) {
                unmergedByGunLocationPass1.computeIfAbsent(gunLocation, id -> new HashSet<>()).addAll(pass0);
            }
        }
        Map<ResourceLocation, List<GunAmmoVariantSet>> unmergedByGunLocationPass2 = new HashMap<>();
        unmergedByGunLocationPass1.forEach((gunLocation, set) -> unmergedByGunLocationPass2.put(gunLocation, new ArrayList<>(set)));

        Map<ResourceLocation, GunAmmoVariantSet> finalMap = new HashMap<>();
        Map<ResourceLocation, GunAmmoVariantSet> cache = new HashMap<>();

        unmergedByGunLocationPass2.forEach((gunLocation, sets) -> {
            if (sets.size() == 1) {
                finalMap.put(gunLocation, sets.get(0));
                return;
            }
            GunAmmoVariantSet cached = cache.get(gunLocation);
            if (cached != null) {
                finalMap.put(gunLocation, cached);
                return;
            }

            List<GunAmmoVariantSet> sortedSets = new ArrayList<>(sets);
            GunVariantSorting.sortChecked(sortedSets, gunLocation::toString);
            var masterLocation = sortedSets.get(0).masterLocation();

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
                GunVariantSorting.sortChecked(sortedParts, () -> "%s:%s".formatted(gunLocation, name));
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
                    new GunAmmoVariantSet(mergedPartList, MERGED_PRIORITY, masterLocation);
            finalMap.put(gunLocation, mergedVariantSet);

            for (var mergedGunLocation : mergedVariantSet.allGunLocations()) {
                cache.put(mergedGunLocation, mergedVariantSet);
            }
        });

        byGunLocation = finalMap;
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
        byGunLocation.forEach((gunLocation, set) -> {
            if (set == null || set.parts().isEmpty()) {
                return;
            }
            GunAmmoVariantSet.Part firstPart = set.parts().get(0);
            if (firstPart.variants().isEmpty()) {
                return;
            }
            var master = set.masterLocation();
            if (master == null) {
                master = firstPart.variants().get(0).getGunLocations().stream().findFirst().orElse(null);
            }
            if (master == null) {
                return;
            }
            List<ResourceLocation> ids = new ArrayList<>(set.allGunLocations().size() + 1);
            ids.add(master);
            ids.addAll(set.allGunLocations());
            result.put(master, ids.subList(1, ids.size()));
        });
        return result;
    }
}
