package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 武器变体集合 / 部位优先级排序与冲突检测（F08，对应上游 {@code GunVariantSorting}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "priority 为合法 ResourceLocation 时，namespace 按 tacz < std < 其他、path 按 master < main < 其他排序",
        "priority 不是合法 ResourceLocation 时，按 master < main < tacz < std < 其他的特殊顺序排序",
        "同一武器或同名部位出现重复优先级时抛出 GunVariantSetPriorityConflictException"
})
public final class GunVariantSorting {

    @NeedHumanReview
    @PureAiGenerated
    public interface Prioritized {
        String priority();
    }

    private static final Comparator<Prioritized> SORTER =
            Comparator.comparing(item -> transformPriorityStrings(item.priority()));

    private static final Map<String, String> NS_PRIORITY_MAP_TABLE = Map.of(
            "tacz", "   ",
            "std", "    ");

    private static final Map<String, String> PATH_PRIORITY_MAP_TABLE = Map.of(
            "master", " ",
            "main", "  ");

    private static final Map<String, String> PRIORITY_MAP_TABLE = Util.make(new HashMap<>(), table -> {
        table.putAll(NS_PRIORITY_MAP_TABLE);
        table.putAll(PATH_PRIORITY_MAP_TABLE);
    });

    private GunVariantSorting() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static void sortChecked(java.util.List<? extends Prioritized> collection, Supplier<String> debugLabel) {
        collection.sort(SORTER);
        checkPriorityConflict(collection, debugLabel);
    }

    @NeedHumanReview
    @PureAiGenerated
    static Object variantEq(GunAmmoVariantSet.Variant variant) {
        if (variant instanceof GunAmmoVariantSet.FireModeInvariantVariant fixed) {
            return fixed.gunLocation();
        }
        if (variant instanceof GunAmmoVariantSet.FireModeVariantVariant dynamic) {
            return dynamic.getGunLocations();
        }
        throw new IllegalArgumentException("Unknown variant type: " + variant.getClass().getCanonicalName());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String transformPriorityStrings(String masterPriorityString) {
        var priorityLocation = ResourceLocation.tryParse(masterPriorityString);
        if (priorityLocation == null) {
            return PRIORITY_MAP_TABLE.getOrDefault(masterPriorityString, masterPriorityString);
        }
        String ns0 = priorityLocation.getNamespace();
        String ns = NS_PRIORITY_MAP_TABLE.getOrDefault(ns0, ns0);
        String path0 = priorityLocation.getPath();
        String path = PATH_PRIORITY_MAP_TABLE.getOrDefault(path0, path0);
        return "%s:%s".formatted(ns, path);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void checkPriorityConflict(Collection<? extends Prioritized> collection,
                                               Supplier<String> debugLabel) {
        int unsortedCount = collection.size();
        long sortedCount = collection.stream().map(Prioritized::priority).distinct().count();
        if (sortedCount != unsortedCount) {
            String msg = "Variant set priority conflict found for weapon %s with %d duplicate entries"
                    .formatted(debugLabel.get(), unsortedCount - sortedCount);
            throw new GunVariantSetPriorityConflictException(msg);
        }
    }
}
