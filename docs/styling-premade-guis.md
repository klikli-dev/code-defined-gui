<!--
SPDX-FileCopyrightText: 2026 klikli-dev

SPDX-License-Identifier: MIT
-->

# Styling premade GUIs

CDG premade GUIs use a single generic styling system.

## Main idea

- register one `GuiStyle` under a `GuiStyleKey`
- style values are looked up by `GuiPartKey + GuiStyleProperty`
- screens and widgets choose which part keys they consume
- mods choose which `GuiStyleKey` a screen layout should use

There is only one style registry: `api.style.GuiStyleRegistry`.
Slots are not special - they use the same part/property lookup model as every other styled part.

## Key classes to check out

- `api.style.GuiStyle` - the style sheet itself
- `api.style.GuiStyleRegistry` - style registration and lookup
- `api.style.GuiStyleKey` - style ids
- `api.style.GuiPartKey` - styleable part ids
- `api.style.GuiStyleProperty` and `GuiStyleProperties` - typed properties
- `api.style.BuiltinGuiParts` and `BuiltinGuiStyles` - shared generic parts and built-in default style id
- `premade.filter.core.FilterItem` - where a style key is chosen for a layout
- `premade.filter.core.FilterMenu` - where the chosen style key is carried to the client screen
- `premade.filter.core.layout.BuiltinFilterLayouts` - built-in filter layout ids
- `premade.filter.core.layout.BuiltinFilterParts` - built-in styleable parts for filter screens
- `premade.filter.ListFilterScreen` and `premade.filter.AttributeFilterScreen` - stock screens consuming those parts

## Built-in filter parts

Some useful built-in parts are:

- `BuiltinGuiParts.PLAYER_SLOT`
- `BuiltinGuiParts.PLAYER_INVENTORY_BACKGROUND`
- `BuiltinGuiParts.PLAYER_INVENTORY_LABEL`
- `BuiltinFilterParts.FILTER_SLOT`
- `BuiltinFilterParts.BUTTON`
- `BuiltinFilterParts.INDICATOR`
- `BuiltinFilterParts.LIST_PANEL`, `LIST_TOP_BAR`, `LIST_TITLE`
- `BuiltinFilterParts.ATTRIBUTE_PANEL`, `ATTRIBUTE_TOP_BAR`, `ATTRIBUTE_TITLE`
- `BuiltinFilterParts.ATTRIBUTE_SELECTION`, `ATTRIBUTE_SELECTION_HEADER`, `ATTRIBUTE_SUMMARY`

`ATTRIBUTE_SELECTION` styles the visible selected-entry text, while `ATTRIBUTE_SELECTION_HEADER`
styles the selection tooltip title/header text.

Common properties live in `GuiStyleProperties`, for example:

- `SPRITE`
- `HOVER_SPRITE`
- `PRESSED_SPRITE`
- `ON_SPRITE`
- `OFF_SPRITE`
- `TEXT_COLOR`
- `COLOR`
- `SHADOW`

## Shared widget parts

The shared widgets look up their visuals with `BuiltinGuiParts` and the properties of `GuiStyleProperties`.
Each widget takes a `StyleContext` through `withStyle(...)`. Without one it uses `StyleContext.defaults()`,
which has no values, so the widget draws its built-in CDG look.

- `BuiltinGuiParts.TAB`: `SPRITE`, `HOVER_SPRITE`, `ON_SPRITE` (selected), `DISABLED_TINT`
- `BuiltinGuiParts.ICON_TOGGLE_BUTTON`: `SPRITE`, `HOVER_SPRITE`, `ON_SPRITE` (selected), `DISABLED_SPRITE`
- `BuiltinGuiParts.TOGGLE_SWITCH` and `TOGGLE_SWITCH_HOVER`: `ON_SPRITE`, `OFF_SPRITE`
- `BuiltinGuiParts.LIST_ROW`: `COLOR` (hover highlight), `TEXT_COLOR`
- `BuiltinGuiParts.LIST_SCROLLBAR`: `SPRITE` (track), `HANDLE_SPRITE`, `HANDLE_HOVER_SPRITE`
- `BuiltinGuiParts.PROGRESS_BAR`: `SPRITE` (background), `FILL_SPRITE`
- `BuiltinGuiParts.TEXT`: `TEXT_COLOR`
- `BuiltinGuiParts.LABEL`: `SPRITE` (background), `TEXT_COLOR`, `SHADOW`

Example, styling a tab rail and a progress bar of a downstream mod:

```java
GuiStyle.builder()
        .set(BuiltinGuiParts.TAB, GuiStyleProperties.SPRITE, GuiSprites.TAB.tinted(0xFFB78F63))
        .set(BuiltinGuiParts.TAB, GuiStyleProperties.ON_SPRITE, GuiSprites.TAB_SELECTED.tinted(0xFFF0D0A0))
        .set(BuiltinGuiParts.TAB, GuiStyleProperties.DISABLED_TINT, 0xFF707070)
        .set(BuiltinGuiParts.PROGRESS_BAR, GuiStyleProperties.FILL_SPRITE, GuiSprites.PROGRESS_BAR_FILL.tinted(0xFF30A040))
        .build();
```

Pass the style to the widget, e.g. `new ProgressBarWidget(x, y, 58, 7, fraction).withStyle(context)`.
`TabHost` takes the style in its constructor, because it creates its tab buttons itself.

The built-in look of the shared widgets uses CDG sprites:

- tabs: `GuiSprites.TAB`, `TAB_HOVER`, `TAB_SELECTED` (32x28, for a vertical rail with `TabBar.OVERLAP`)
- toggle switch: `GuiSprites.TOGGLE_ON`, `TOGGLE_OFF` and their `_HOVER` variants (26x12)
- progress bar: `GuiSprites.PROGRESS_BAR_BACKGROUND` (58x7, nine-slice) and `PROGRESS_BAR_FILL` (56x5, cropped inside a 1px border)
- icon toggle button: the filter button sprites, with `FILTER_BUTTON_DOWN` for the selected state

The scrollbar still uses vanilla's scroller sprites, because CDG has no scrollbar sprite yet.

A progress bar draws its fill cropped, never stretched. The fill is 56 pixels wide, so a bar wider than 58 pixels
shows at most 56 pixels of fill. Use a 58x7 bar, or set `FILL_SPRITE` to a wider sprite.

## Example style registration

Register styles on the client before a built-in CDG screen is opened:

```java
@Mod(value = ExampleMod.MODID, dist = Dist.CLIENT)
public final class ExampleModClient {
    public ExampleModClient(IEventBus modEventBus) {
        modEventBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> GuiStyleRegistry.register(
                GuiStyleKey.of(Identifier.fromNamespaceAndPath(ExampleMod.MODID, "warm_brass")),
                GuiStyle.builder()
                        .set(BuiltinGuiParts.PLAYER_INVENTORY_BACKGROUND, GuiStyleProperties.SPRITE, GuiSprites.GUI_BACKGROUND.tinted(0xFFC2AA88))
                        .set(BuiltinGuiParts.PLAYER_SLOT, GuiStyleProperties.SPRITE, GuiSprites.INVENTORY_SLOT.tinted(0xFFB8946A))
                        .set(BuiltinGuiParts.PLAYER_INVENTORY_LABEL, GuiStyleProperties.TEXT_COLOR, 0xFF3E2A1A)
                        .set(BuiltinFilterParts.LIST_TOP_BAR, GuiStyleProperties.SPRITE, GuiSprites.GUI_BACKGROUND.tinted(0xFF7A5A3A))
                        .set(BuiltinFilterParts.LIST_TITLE, GuiStyleProperties.TEXT_COLOR, 0xFFF8E7C5)
                        .set(BuiltinFilterParts.BUTTON, GuiStyleProperties.SPRITE, GuiSprites.FILTER_BUTTON.tinted(0xFFB78F63))
                        .set(BuiltinFilterParts.BUTTON, GuiStyleProperties.HOVER_SPRITE, GuiSprites.FILTER_BUTTON_HOVER.tinted(0xFFC89E70))
                        .set(BuiltinFilterParts.BUTTON, GuiStyleProperties.PRESSED_SPRITE, GuiSprites.FILTER_BUTTON_DOWN.tinted(0xFFB78F63))
                        .build()));
    }
}
```

If you want to tint the player inventory background and player inventory slots in a downstream mod,
those are the two part keys you usually want:

- `BuiltinGuiParts.PLAYER_INVENTORY_BACKGROUND`
- `BuiltinGuiParts.PLAYER_SLOT`

## Choosing styles per layout

Registering a style only makes it available under a `GuiStyleKey`.
It does not automatically replace styles on every CDG screen.

For the stock filter screens, the selected style is still handed over per opened screen/menu:

1. your mod registers a `GuiStyle` under a `GuiStyleKey`
2. your `FilterItem` returns the chosen `GuiStyleKey` for the opened layout
3. `FilterMenu` carries that key to the client screen
4. the screen resolves the concrete style from `GuiStyleRegistry`

`FilterItem` exposes:

```java
public GuiStyleKey guiStyleKey(ItemStack stack, GuiLayoutKey layout)
```

This lets a mod choose different styles for different built-in layouts.

Example:

```java
@Override
public GuiStyleKey guiStyleKey(ItemStack stack, GuiLayoutKey layout) {
    if (layout.equals(BuiltinFilterLayouts.ATTRIBUTE_FILTER)) {
        return MY_ATTRIBUTE_STYLE;
    }

    return MY_LIST_STYLE;
}
```

That is enough to restyle the stock list filter screen without subclassing it.
The built-in filter screens resolve backgrounds, buttons, indicators, titles, player inventory labels,
and attribute filter text through the same `GuiStyleRegistry` lookup.

## Slot visuals

Built-in filter menus use `BuiltinFilterParts.slotPart(role)` as the default slot part mapping.

- player inventory slot roles map to `BuiltinGuiParts.PLAYER_SLOT`
- filter-owned ghost slots map to `BuiltinFilterParts.FILTER_SLOT`

That means slot visuals participate in the same style system as every other premade screen element.

## Future screen subclassing

The style system only controls visuals.
Screen subclasses still control behavior and layout.

That means you can still subclass a CDG screen later to:

- add widgets
- move widgets
- change behavior
- introduce your own additional `GuiPartKey`s

without changing the style API.

## Important menu payload note

If you override `FilterItem.writeMenuData(...)`, call `super.writeMenuData(...)` first.
The stock client menu constructors expect the hand and chosen style key to be written first and in that order.
