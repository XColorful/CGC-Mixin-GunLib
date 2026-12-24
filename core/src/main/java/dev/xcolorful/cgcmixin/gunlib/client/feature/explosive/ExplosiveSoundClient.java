package dev.xcolorful.cgcmixin.gunlib.client.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.item.ItemStack;

/**
 * F13 / F14 客户端音效：空爆挡位切换音效与弹道计算机按键音效
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "弹道计算机音效使用 ModSounds.BALLISTIC_COMPUTER（sounds.json 以原版 block.note_block.bit 作为 event 别名，无新增音频资产）",
        "普通空爆武器切换挡位复用枪械显示扩展的 SWITCH_FIRE_MODE 音效"
})
public final class ExplosiveSoundClient {

    private ExplosiveSoundClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void playComputerButtonSound() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(ModSounds.BALLISTIC_COMPUTER.get(), 1.0F, 1.0F));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void playFireSelectSound(ItemStack gunStack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gunStack);
        if (display == null) {
            return;
        }
        SoundPlayManager.get().playGunSound(display.getGunSound(GunSoundType.SWITCH_FIRE_MODE), player);
    }
}
