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

    public Style create() {
        return Objects.requireNonNull(this.style);
    }

    public TextStyleBuilder bold() {
        return this.bold(true);
    }

    public TextStyleBuilder bold(boolean value) {
        this.style = this.style.withBold(value);
        return this;
    }

    public TextStyleBuilder color(Color color) {
        this.style = this.style.withColor(TextColor.fromRgb(color.getRGB()));
        return this;
    }

    public TextStyleBuilder font(ResourceLocation fontLocation) {
        this.style = this.style.withFont(fontLocation);
        return this;
    }

    public TextStyleBuilder italic() {
        return this.italic(true);
    }

    public TextStyleBuilder italic(boolean value) {
        this.style = this.style.withItalic(value);
        return this;
    }

    public TextStyleBuilder obfuscated() {
        return this.obfuscated(true);
    }

    public TextStyleBuilder obfuscated(boolean value) {
        this.style = this.style.withObfuscated(value);
        return this;
    }

    public TextStyleBuilder strikethrough() {
        return this.strikethrough(true);
    }

    public TextStyleBuilder strikethrough(boolean value) {
        this.style = this.style.withStrikethrough(value);
        return this;
    }

    public TextStyleBuilder underline() {
        return this.underline(true);
    }

    public TextStyleBuilder underline(boolean value) {
        this.style = this.style.withUnderlined(value);
        return this;
    }
}
