// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui.datagen;

import com.klikli_dev.codedefinedgui.datagen.lang.ENUSLanguageProvider;
import com.klikli_dev.codedefinedgui.datagen.model.ModelProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class DataGenerators {

    public static void onGatherData(GatherDataEvent.Client event) {
        event.addProvider(ENUSLanguageProvider::new);
        event.addProvider(ModelProvider::new);
    }
}


