package dev.xcolorful.cgcmixin.gunlib.core.init.registry;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.Objects;

/**
 * 内容音效注册（沿用 {@code gunsmithlib} 命名空间以兼容上游资源 / 数据包）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC IRegistrarFactory 注册；平台侧通过 registerAll 传入 mod event bus"})
public final class ModSounds {

    public static final String LEGACY_NAMESPACE = "gunsmithlib";

    public static final IRegistrar<SoundEvent> SOUNDS =
            CustomGun.getRegistrarFactory().createSounds(LEGACY_NAMESPACE);

    public static final IRegistryObject<SoundEvent> GUN_STEEL_BLOCK_INSTRUMENT = SOUNDS.register(
            "note_block_instrument.gun_steel_block",
            () -> create("note_block_instrument.gun_steel_block"));
    public static final IRegistryObject<SoundEvent> GIGA_AMMO_BLOCK_INSTRUMENT = SOUNDS.register(
            "note_block_instrument.giga_ammo_block",
            () -> create("note_block_instrument.giga_ammo_block"));
    public static final IRegistryObject<SoundEvent> SHIELD_BLOCKS_BULLET = SOUNDS.register(
            "shield_blocks_bullet",
            () -> create("shield_blocks_bullet"));
    public static final IRegistryObject<SoundEvent> BALLISTIC_COMPUTER = SOUNDS.register(
            "ballistic_computer",
            () -> create("ballistic_computer"));

    private ModSounds() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static SoundEvent create(String path) {
        ResourceLocation location = Objects.requireNonNull(
                CustomGun.getMcRegistry().createResourceLocation(LEGACY_NAMESPACE + ":" + path),
                "Invalid sound event location: " + path);
        return SoundEvent.createVariableRangeEvent(location);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        SOUNDS.registerAll(registrarHook);
    }
}
