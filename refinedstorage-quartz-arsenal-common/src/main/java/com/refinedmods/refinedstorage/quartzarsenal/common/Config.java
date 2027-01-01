package com.refinedmods.refinedstorage.quartzarsenal.common;

public interface Config {
    WirelessCraftingGridEntry getWirelessCraftingGrid();

    WirelessPatternGridEntry getWirelessPatternGrid();

    interface WirelessCraftingGridEntry {
        long getEnergyCapacity();

        long getOpenEnergyUsage();

        long getCraftingEnergyUsage();

        long getAutocraftingEnergyUsage();

        long getClearMatrixEnergyUsage();

        long getRecipeTransferEnergyUsage();
    }

    interface WirelessPatternGridEntry {
        long getEnergyCapacity();

        long getOpenEnergyUsage();

        long getCreatePatternEnergyUsage();

        long getAutocraftingEnergyUsage();
    }
}
