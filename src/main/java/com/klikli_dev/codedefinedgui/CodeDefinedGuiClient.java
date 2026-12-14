// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui;

import com.klikli_dev.codedefinedgui.premade.filter.attribute.AttributeFilterMenu;
import com.klikli_dev.codedefinedgui.premade.filter.list.ListFilterMenu;
import com.klikli_dev.codedefinedgui.premade.filter.AttributeFilterScreen;
import com.klikli_dev.codedefinedgui.premade.filter.ListFilterScreen;
import com.klikli_dev.codedefinedgui.internal.registry.MenuTypesRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = CodeDefinedGui.MODID, dist = Dist.CLIENT)
public class CodeDefinedGuiClient {
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(CodeDefinedGui.MODID);

    static {
        MENU_SCREENS.registerScreen(MenuTypesRegistry.LIST_FILTER, ListFilterScreen<ListFilterMenu>::new);
        MENU_SCREENS.registerScreen(MenuTypesRegistry.ATTRIBUTE_FILTER, AttributeFilterScreen<AttributeFilterMenu>::new);
    }

    public CodeDefinedGuiClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        MENU_SCREENS.register(modEventBus);
        modEventBus.addListener(this::onClientSetupEvent);
    }

    void onClientSetupEvent(FMLClientSetupEvent event) {
    }
}


