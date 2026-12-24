package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 枪械变体运行状态存储（F08，对应上游 {@code AmmoVariantStorage}）
 * <p>
 * NBT 键 {@code gunsmithlib:ammo_variant_storage} 直接是「部位名 -> 单部位数据」的 Compound，
 * 单部位数据包含 {@code selected_variant}、{@code stored_ammo}、{@code fire_mode}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "使用 CompoundTag 直接读写，避免引入 Mojang Codec/NbtOps 依赖；字段名与上游 Codec 保持一致",
        "写回时清理默认条目（0 / 0 / default），全部默认时移除 NBT 键"
})
public record AmmoVariantStorage(
        Map<String, OfSinglePart> byPartStorage
) {

    public static final String PDK = "gunsmithlib:ammo_variant_storage";
    public static final AmmoVariantStorage DEFAULT = new AmmoVariantStorage(Collections.emptyMap());

    @NeedHumanReview
    @PureAiGenerated
    public static AmmoVariantStorage of(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(PDK, Tag.TAG_COMPOUND)) {
            return DEFAULT;
        }
        CompoundTag root = tag.getCompound(PDK);
        Map<String, OfSinglePart> map = new HashMap<>();
        for (String partName : root.getAllKeys()) {
            if (!root.contains(partName, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag partTag = root.getCompound(partName);
            int selectedVariant = partTag.getInt("selected_variant");
            int storedAmmo = partTag.getInt("stored_ammo");
            FireModeType fireMode = FireModeType.fromString(partTag.getString("fire_mode"));
            if (fireMode == null) {
                fireMode = FireModeType.DEFAULT;
            }
            map.put(partName, new OfSinglePart(selectedVariant, storedAmmo, fireMode));
        }
        return map.isEmpty() ? DEFAULT : new AmmoVariantStorage(Collections.unmodifiableMap(map));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void set(ItemStack stack, AmmoVariantStorage value) {
        Optional<AmmoVariantStorage> cleaned = cleanup(value);
        if (cleaned.isEmpty()) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(PDK);
            }
            return;
        }
        CompoundTag root = new CompoundTag();
        cleaned.get().byPartStorage().forEach((partName, data) -> {
            CompoundTag partTag = new CompoundTag();
            partTag.putInt("selected_variant", data.selectedVariant());
            partTag.putInt("stored_ammo", data.storedAmmo());
            partTag.putString("fire_mode", data.fireMode().getTagName());
            root.put(partName, partTag);
        });
        stack.getOrCreateTag().put(PDK, root);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AmmoVariantStorage> cleanup(AmmoVariantStorage original) {
        Map<String, OfSinglePart> table = new HashMap<>(original.byPartStorage());
        table.entrySet().removeIf(entry -> OfSinglePart.DEFAULT.equals(entry.getValue()));
        return table.isEmpty()
                ? Optional.empty()
                : Optional.of(new AmmoVariantStorage(Collections.unmodifiableMap(table)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public record OfSinglePart(
            int selectedVariant,
            int storedAmmo,
            FireModeType fireMode
    ) {
        public static final OfSinglePart DEFAULT = new OfSinglePart(0, 0, FireModeType.DEFAULT);
    }
}
