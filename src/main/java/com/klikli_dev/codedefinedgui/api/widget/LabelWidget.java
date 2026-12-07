// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui.api.widget;

import com.klikli_dev.codedefinedgui.api.style.BuiltinGuiParts;
import com.klikli_dev.codedefinedgui.api.style.GuiStyleProperties;
import com.klikli_dev.codedefinedgui.api.style.StyleContext;
import com.klikli_dev.codedefinedgui.api.texture.GuiSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Text inside a box, with an optional background sprite behind it. The text wraps at the width of the box, and is aligned both ways inside
 * it, so a title can be centred on a band with a single call. The text is read from a supplier each frame, and is clipped to the box.
 * <p>
 * The box is the widget's size. Its padding is kept clear on every side, and the text is drawn inside that. Limit the text to a number of
 * lines with {@link #withMaxLines(int)}: the last line is cut and ends with an ellipsis. A single line is a title that never overflows.
 * <p>
 * Styled with {@link BuiltinGuiParts#LABEL}: {@code SPRITE} (the background, if no {@link #withBackground} is set), {@code TEXT_COLOR} and
 * {@code SHADOW}. The alignment, padding and line limit are layout, set on the widget.
 */
public class LabelWidget extends AbstractWidget {

    /**
     * The distance between two lines of wrapped text, the same as {@link WrappedTextWidget#LINE_HEIGHT}.
     */
    public static final int LINE_HEIGHT = WrappedTextWidget.LINE_HEIGHT;

    /**
     * The height of the capitals and digits. A line is drawn {@link #LINE_HEIGHT} below the one before, the font's line height adds a row
     * of space below the baseline for descenders. A block of text is centred on its glyph height, so it looks centred on its capitals.
     */
    public static final int GLYPH_HEIGHT = 7;

    public enum HorizontalAlignment {
        LEFT,
        CENTER,
        RIGHT
    }

    public enum VerticalAlignment {
        TOP,
        MIDDLE,
        BOTTOM
    }

    private final Supplier<Component> text;
    private StyleContext style = StyleContext.defaults();
    private @Nullable GuiSprite background;
    private int color = -1;
    private int paddingX = 0;
    private int paddingY = 0;
    private int maxLines = Integer.MAX_VALUE;
    private HorizontalAlignment horizontal = HorizontalAlignment.LEFT;
    private VerticalAlignment vertical = VerticalAlignment.TOP;

    private @Nullable Component wrappedFor;
    private int wrappedWidth = -1;
    private int wrappedMaxLines = -1;
    private List<FormattedCharSequence> lines = List.of();

    /**
     * @param x      left edge of the box
     * @param y      top edge of the box
     * @param width  width of the box, the text wraps at it
     * @param height height of the box
     * @param text   the text to draw, read each frame
     */
    public LabelWidget(int x, int y, int width, int height, Supplier<Component> text) {
        super(x, y, width, height, Component.empty());
        this.text = Objects.requireNonNull(text);
        this.active = false;
    }

    public LabelWidget withStyle(StyleContext style) {
        this.style = Objects.requireNonNull(style);
        return this;
    }

    /**
     * @param background the sprite drawn behind the text, stretched to the box. Overrides the style's {@code SPRITE}.
     */
    public LabelWidget withBackground(GuiSprite background) {
        this.background = Objects.requireNonNull(background);
        return this;
    }

    /**
     * @param color an ARGB color, overrides the style's text color
     */
    public LabelWidget withColor(int color) {
        this.color = color;
        return this;
    }

    /**
     * @param horizontal where each line sits between the left and right edge of the content
     * @param vertical   where the block of lines sits between the top and bottom edge of the content
     */
    public LabelWidget withAlignment(HorizontalAlignment horizontal, VerticalAlignment vertical) {
        this.horizontal = Objects.requireNonNull(horizontal);
        this.vertical = Objects.requireNonNull(vertical);
        return this;
    }

    /**
     * @param padding the space kept clear inside the box on every side, in pixels. The text never enters it.
     */
    public LabelWidget withPadding(int padding) {
        return this.withPadding(padding, padding);
    }

    /**
     * @param horizontal the space kept clear at the left and the right, in pixels
     * @param vertical   the space kept clear at the top and the bottom, in pixels
     */
    public LabelWidget withPadding(int horizontal, int vertical) {
        this.paddingX = Math.max(0, horizontal);
        this.paddingY = Math.max(0, vertical);
        return this;
    }

    /**
     * @param maxLines the number of lines to show, at least 1. If the text needs more, the last line is cut and ends with an ellipsis.
     */
    public LabelWidget withMaxLines(int maxLines) {
        this.maxLines = Math.max(1, maxLines);
        return this;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        GuiSprite backgroundSprite = this.background != null
                ? this.background
                : this.style.get(BuiltinGuiParts.LABEL, GuiStyleProperties.SPRITE, null);
        if (backgroundSprite != null) {
            backgroundSprite.extractRenderState(graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight());
        }

        Font font = Minecraft.getInstance().font;
        this.layoutLines(font);
        if (this.lines.isEmpty()) {
            return;
        }

        int textColor = this.color != -1
                ? this.color
                : this.style.textColor(BuiltinGuiParts.LABEL, WidgetDefaults.TEXT_COLOR);
        boolean shadow = this.style.get(BuiltinGuiParts.LABEL, GuiStyleProperties.SHADOW, false);

        int left = this.getX() + this.paddingX;
        int width = this.contentWidth();
        int block = (this.lines.size() - 1) * LINE_HEIGHT + GLYPH_HEIGHT;
        int top = switch (this.vertical) {
            case TOP -> this.getY() + this.paddingY;
            case MIDDLE -> this.getY() + this.paddingY + (this.contentHeight() - block) / 2;
            case BOTTOM -> this.getY() + this.getHeight() - this.paddingY - block;
        };

        graphics.enableScissor(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight());
        for (int i = 0; i < this.lines.size(); i++) {
            FormattedCharSequence line = this.lines.get(i);
            int lineWidth = font.width(line);
            int x = switch (this.horizontal) {
                case LEFT -> left;
                case CENTER -> left + (width - lineWidth) / 2;
                case RIGHT -> left + width - lineWidth;
            };
            graphics.text(font, line, x, top + i * LINE_HEIGHT, textColor, shadow);
        }
        graphics.disableScissor();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }

    private int contentWidth() {
        return Math.max(1, this.getWidth() - 2 * this.paddingX);
    }

    private int contentHeight() {
        return Math.max(1, this.getHeight() - 2 * this.paddingY);
    }

    /**
     * Wraps the text again when it, the width or the line limit changed since the last frame.
     */
    private void layoutLines(Font font) {
        Component current = this.text.get();
        int width = this.contentWidth();
        if (!Objects.equals(current, this.wrappedFor) || width != this.wrappedWidth || this.maxLines != this.wrappedMaxLines) {
            this.wrappedFor = current;
            this.wrappedWidth = width;
            this.wrappedMaxLines = this.maxLines;
            this.lines = WrappedTextWidget.wrap(font, current, width, this.maxLines);
        }
    }
}
