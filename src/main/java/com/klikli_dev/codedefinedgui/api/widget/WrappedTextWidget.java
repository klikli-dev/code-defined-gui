// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui.api.widget;

import com.klikli_dev.codedefinedgui.api.style.BuiltinGuiParts;
import com.klikli_dev.codedefinedgui.api.style.StyleContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Multi-line, word-wrapped, non-interactive text. The text is read from a supplier each frame.
 * The height is the number of wrapped lines times the font line height, so it is only known after the first frame.
 * <p>
 * Unlike {@link GuiTextWidget}, the text wraps at the width of the widget and can be cut to a number of lines with an ellipsis.
 * Styled with {@link BuiltinGuiParts#TEXT}: {@code TEXT_COLOR}.
 */
public class WrappedTextWidget extends AbstractWidget {

    public static final int LINE_HEIGHT = 9;
    private static final String ELLIPSIS = "…";

    private final Supplier<Component> text;
    private StyleContext style = StyleContext.defaults();
    private int color = -1;
    private int maxLines = Integer.MAX_VALUE;
    private Component wrappedFor = Component.empty();
    private List<FormattedCharSequence> lines = List.of();

    /**
     * @param x left edge
     * @param y top edge
     * @param width the width the text wraps at
     * @param text the text to draw
     */
    public WrappedTextWidget(int x, int y, int width, Supplier<Component> text) {
        super(x, y, width, LINE_HEIGHT, Component.empty());
        this.text = Objects.requireNonNull(text);
        this.active = false;
    }

    public WrappedTextWidget withStyle(StyleContext style) {
        this.style = style;
        return this;
    }

    /**
     * @param color an ARGB color, overrides the style's text color
     */
    public WrappedTextWidget withColor(int color) {
        this.color = color;
        return this;
    }

    /**
     * Moves the label and sets the width it wraps at. The text is wrapped again on the next frame, so the label can follow a layout that changes.
     *
     * @param x the new left edge
     * @param width the new wrap width
     */
    public void place(int x, int width) {
        this.setX(x);
        this.setWidth(Math.max(1, width));
        this.wrappedFor = Component.empty();
    }

    /**
     * Limits the text to a number of lines. If the text needs more, the last line is cut and ends with an ellipsis, so the text never
     * spills out of its inset.
     *
     * @param maxLines the number of lines to show, at least 1
     */
    public WrappedTextWidget withMaxLines(int maxLines) {
        this.maxLines = Math.max(1, maxLines);
        this.wrappedFor = Component.empty();
        return this;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        Component current = this.text.get();
        if (!Objects.equals(current, this.wrappedFor)) {
            this.wrappedFor = current;
            this.lines = wrap(font, current, this.getWidth(), this.maxLines);
            this.setHeight(Math.max(1, this.lines.size()) * LINE_HEIGHT);
        }

        int textColor = this.color != -1
                ? this.color
                : this.style.textColor(BuiltinGuiParts.TEXT, WidgetDefaults.TEXT_COLOR);
        for (int i = 0; i < this.lines.size(); i++) {
            graphics.text(font, this.lines.get(i), this.getX(), this.getY() + i * LINE_HEIGHT, textColor, false);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }

    /**
     * Wraps the text at the width, and cuts it to the line limit with an ellipsis. Shared with {@link LabelWidget}.
     */
    static List<FormattedCharSequence> wrap(Font font, Component current, int width, int maxLines) {
        List<FormattedText> parts = font.getSplitter().splitLines(current, width, Style.EMPTY);
        if (parts.size() <= maxLines) {
            return font.split(current, width);
        }

        List<FormattedCharSequence> result = new ArrayList<>();
        for (int i = 0; i < maxLines - 1; i++) {
            result.add(font.split(parts.get(i), width).getFirst());
        }

        String last = parts.get(maxLines - 1).getString();
        int ellipsisWidth = font.width(ELLIPSIS);
        result.add(font.split(Component.literal(font.plainSubstrByWidth(last, width - ellipsisWidth) + ELLIPSIS), width).getFirst());
        return result;
    }
}
