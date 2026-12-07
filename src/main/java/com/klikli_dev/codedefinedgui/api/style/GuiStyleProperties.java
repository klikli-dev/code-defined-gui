// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui.api.style;

import com.klikli_dev.codedefinedgui.api.texture.GuiSprite;

public final class GuiStyleProperties {
    public static final GuiStyleProperty<GuiSprite> SPRITE = property("sprite");
    public static final GuiStyleProperty<GuiSprite> HOVER_SPRITE = property("hover_sprite");
    public static final GuiStyleProperty<GuiSprite> PRESSED_SPRITE = property("pressed_sprite");
    public static final GuiStyleProperty<GuiSprite> ON_SPRITE = property("on_sprite");
    public static final GuiStyleProperty<GuiSprite> OFF_SPRITE = property("off_sprite");
    public static final GuiStyleProperty<GuiSprite> DISABLED_SPRITE = property("disabled_sprite");
    public static final GuiStyleProperty<GuiSprite> FILL_SPRITE = property("fill_sprite");
    public static final GuiStyleProperty<GuiSprite> HANDLE_SPRITE = property("handle_sprite");
    public static final GuiStyleProperty<GuiSprite> HANDLE_HOVER_SPRITE = property("handle_hover_sprite");
    public static final GuiStyleProperty<Integer> TEXT_COLOR = property("text_color");
    public static final GuiStyleProperty<Integer> COLOR = property("color");
    public static final GuiStyleProperty<Integer> DISABLED_TINT = property("disabled_tint");
    public static final GuiStyleProperty<Boolean> SHADOW = property("shadow");

    private GuiStyleProperties() {
    }

    private static <T> GuiStyleProperty<T> property(String name) {
        return GuiStyleProperty.of(name);
    }
}


