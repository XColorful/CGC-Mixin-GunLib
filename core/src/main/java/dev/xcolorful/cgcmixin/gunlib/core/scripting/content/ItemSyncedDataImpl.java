package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.SyncedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * 基于物品 NBT 的同步数据实现（对应上游 {@code ItemSyncedDataImpl}）
 * <p>
 * 数据键为 {@code gunsmithlib:synced_ints}、{@code gunsmithlib:synced_doubles}、
 * {@code gunsmithlib:synced_strings}。写入后通过 {@code writeback} 触发宿主广播。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "写入后回写物品并依赖宿主广播；CGC 物品 NBT 客户端同步需由 inventoryMenu.broadcastChanges 触发，待运行时验证",
        "客户端 readonly=true 时任何写入抛出 UnsupportedOperationException"
})
public record ItemSyncedDataImpl(
        ItemStack stack,
        boolean readonly,
        Consumer<ItemStack> writeback
) implements SyncedData {

    public static final String PDK_INT = "gunsmithlib:synced_ints";
    public static final String PDK_DBL = "gunsmithlib:synced_doubles";
    public static final String PDK_STR = "gunsmithlib:synced_strings";

    public ItemSyncedDataImpl(ItemStack stack, boolean readonly) {
        this(stack, readonly, result -> {
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Integer optional_get_int(String key) {
        return this.getStorage(PDK_INT)
                .filter(ints -> ints.contains(key, Tag.TAG_INT))
                .map(ints -> ints.getInt(key))
                .orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Double optional_get_number(String key) {
        return this.getStorage(PDK_DBL)
                .filter(numbers -> numbers.contains(key, Tag.TAG_DOUBLE))
                .map(numbers -> numbers.getDouble(key))
                .orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String optional_get_string(String key) {
        return this.getStorage(PDK_STR)
                .filter(strings -> strings.contains(key, Tag.TAG_STRING))
                .map(strings -> strings.getString(key))
                .orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void set_int(String key, int value) {
        this.checkWriteAccess();
        this.getOrCreateStorage(PDK_INT).putInt(key, value);
        this.writeback.accept(this.stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void set_number(String key, double value) {
        this.checkWriteAccess();
        this.getOrCreateStorage(PDK_DBL).putDouble(key, value);
        this.writeback.accept(this.stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void set_string(String key, String value) {
        this.checkWriteAccess();
        this.getOrCreateStorage(PDK_STR).putString(key, value);
        this.writeback.accept(this.stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    private Optional<CompoundTag> getStorage(String pdk) {
        if (this.stack == null || this.stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.stack.getTag())
                .filter(itemTag -> itemTag.contains(pdk, Tag.TAG_COMPOUND))
                .map(itemTag -> itemTag.getCompound(pdk));
    }

    @NeedHumanReview
    @PureAiGenerated
    private void checkWriteAccess() {
        if (this.readonly) {
            throw new UnsupportedOperationException("Can't write to synced data on client side");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private CompoundTag getOrCreateStorage(String pdk) {
        CompoundTag itemTag = this.stack.getOrCreateTag();
        if (itemTag.contains(pdk, Tag.TAG_COMPOUND)) {
            return itemTag.getCompound(pdk);
        }
        CompoundTag storage = new CompoundTag();
        itemTag.put(pdk, storage);
        return storage;
    }
}
