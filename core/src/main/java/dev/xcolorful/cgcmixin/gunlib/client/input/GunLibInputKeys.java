package dev.xcolorful.cgcmixin.gunlib.client.input;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.init.registry.ClientInputCategory;

/**
 * GunLib 客户端输入按键与分类（对应上游 GunsmithLibInput）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 使用 ClientInputCategory.SHOOTER 作为按键分类；BallisticComputerKey 通过 IInputKeySubManager 注册到 CGC InputKeyManager"})
public final class GunLibInputKeys {

    /**
     * KeyMapping 分类翻译键，复用 CGC 的射手分类
     */
    public static final String CATEGORY = ClientInputCategory.SHOOTER;

    private GunLibInputKeys() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BallisticComputerKey getBallisticComputerKey() {
        return BallisticComputerKey.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchPartOrAmmoTypeKey getSwitchPartOrAmmoTypeKey() {
        return SwitchPartOrAmmoTypeKey.get();
    }
}
