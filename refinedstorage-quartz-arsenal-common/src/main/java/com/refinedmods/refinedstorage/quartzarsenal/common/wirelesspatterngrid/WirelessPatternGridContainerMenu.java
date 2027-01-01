package com.refinedmods.refinedstorage.quartzarsenal.common.wirelesspatterngrid;

import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.AbstractPatternGridContainerMenu;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGrid;
import com.refinedmods.refinedstorage.quartzarsenal.common.Menus;

import net.minecraft.world.entity.player.Inventory;

public class WirelessPatternGridContainerMenu extends AbstractPatternGridContainerMenu {
    public WirelessPatternGridContainerMenu(final int syncId,
                                            final Inventory playerInventory,
                                            final WirelessPatternGridData data) {
        super(Menus.INSTANCE.getWirelessPatternGrid(), syncId, playerInventory, data.patternGridData());
        this.disabledSlot = data.playerSlotReference();
        resized(0, 0, 0);
    }

    WirelessPatternGridContainerMenu(final int syncId,
                                     final Inventory playerInventory,
                                     final PatternGrid patternGrid,
                                     final PlayerSlotReference playerSlotReference) {
        super(Menus.INSTANCE.getWirelessPatternGrid(), syncId, playerInventory, patternGrid);
        this.disabledSlot = playerSlotReference;
        resized(0, 0, 0);
    }
}
