package dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IItemTooltipEvent;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * 弹药物品 Tooltip 换行修复：本地化文本包含 {@code \n} 时拆分为多行独立组件
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：通过 CGC ITEM_TOOLTIP_EVENT 监听，不再需要 Forge ItemTooltipEvent 订阅"})
public final class AmmoTooltipNewLineFix implements IEventHandler {

    private static final AmmoTooltipNewLineFix INSTANCE = new AmmoTooltipNewLineFix();

    private AmmoTooltipNewLineFix() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.ITEM_TOOLTIP_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return "cgcmgunlib:ammo_tooltip_newline_fix";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (event instanceof IItemTooltipEvent tooltipEvent) {
            onTooltip(tooltipEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onTooltip(IItemTooltipEvent event) {
        Player player = event.getPlayer();
        if (player != null && !player.level().isClientSide()) {
            return;
        }
        @Nullable IAmmo ammo = IAmmoGetter.fromItemStack(event.getItemStack());
        if (ammo == null) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        List<Component> buffer = new ArrayList<>(tooltip.size());
        boolean mutated = false;
        for (Component component : tooltip) {
            if (component instanceof MutableComponent mutable
                    && mutable.getContents() instanceof TranslatableContents contents) {
                String localized = I18n.get(contents.getKey());
                if (localized.indexOf('\n') >= 0) {
                    for (String line : localized.split("\n")) {
                        buffer.add(Component.literal(line).withStyle(component.getStyle()));
                    }
                    mutated = true;
                    continue;
                }
            }
            buffer.add(component);
        }
        if (mutated) {
            tooltip.clear();
            tooltip.addAll(buffer);
        }
    }
}
