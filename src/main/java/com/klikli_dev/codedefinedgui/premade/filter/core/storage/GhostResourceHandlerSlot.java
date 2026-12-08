// SPDX-FileCopyrightText: 2026 klikli-dev
//
// SPDX-License-Identifier: MIT

package com.klikli_dev.codedefinedgui.premade.filter.core.storage;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class GhostResourceHandlerSlot extends ResourceHandlerSlot {
    public GhostResourceHandlerSlot(GhostItemStorage storage, int slot, int xPosition, int yPosition) {
        this(storage, slot, xPosition, yPosition, Slot.Section.CONTAINER);
    }

    public GhostResourceHandlerSlot(GhostItemStorage storage, int slot, int xPosition, int yPosition, Slot.Section section) {
        super(storage, (index, resource, amount) -> storage.setStackInSlot(index, resource.toStack(amount)), slot, xPosition, yPosition, section);
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }
}


