package com.refinedmods.refinedstorage.quartzarsenal.common;

import net.minecraft.client.KeyMapping;
import org.jspecify.annotations.Nullable;

public final class KeyMappings {
    public static final KeyMappings INSTANCE = new KeyMappings();

    @Nullable
    private KeyMapping openWirelessCraftingGrid;
    @Nullable
    private KeyMapping openWirelessPatternGrid;

    private KeyMappings() {
    }

    public void setOpenWirelessCraftingGrid(final KeyMapping openWirelessCraftingGrid) {
        this.openWirelessCraftingGrid = openWirelessCraftingGrid;
    }

    @Nullable
    public KeyMapping getOpenWirelessCraftingGrid() {
        return openWirelessCraftingGrid;
    }

    public void setOpenWirelessPatternGrid(final KeyMapping openWirelessPatternGrid) {
        this.openWirelessPatternGrid = openWirelessPatternGrid;
    }

    @Nullable
    public KeyMapping getOpenWirelessPatternGrid() {
        return openWirelessPatternGrid;
    }
}
