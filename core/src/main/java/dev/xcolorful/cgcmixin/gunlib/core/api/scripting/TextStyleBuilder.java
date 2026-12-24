package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

import java.awt.Color;
import java.util.Objects;

/**
 * 文本样式构造器（对应上游 {@code TextStyleBuilder}）
 * <p>
 * 由标准库 {@code gunsmithlib.new_style_builder()} 创建。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"1.20.1 使用 Style#withFont(ResourceLocation)"})
@SuppressWarnings("unused")
public class TextStyleBuilder {

    private Style style = Style.EMPTY;

    @NeedHumanReview
    @PureAiGenerated
    public Style create() {
        return Objects.requireNonNull(this.style);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder bold() {
        return this.bold(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder bold(boolean value) {
        this.style = this.style.withBold(value);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder color(Color color) {
        this.style = this.style.withColor(TextColor.fromRgb(color.getRGB()));
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder font(ResourceLocation fontLocation) {
        this.style = this.style.withFont(fontLocation);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder italic() {
        return this.italic(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder italic(boolean value) {
        this.style = this.style.withItalic(value);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder obfuscated() {
        return this.obfuscated(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder obfuscated(boolean value) {
        this.style = this.style.withObfuscated(value);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder strikethrough() {
        return this.strikethrough(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder strikethrough(boolean value) {
        this.style = this.style.withStrikethrough(value);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder underline() {
        return this.underline(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public TextStyleBuilder underline(boolean value) {
        this.style = this.style.withUnderlined(value);
        return this;
    }
}
