package com.refinedmods.refinedstorage.quartzarsenal.common;

import com.refinedmods.refinedstorage.quartzarsenal.common.wirelesscraftinggrid.WirelessCraftingGridItem;
import com.refinedmods.refinedstorage.quartzarsenal.common.wirelesspatterngrid.WirelessPatternGridItem;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

public final class Items {
    public static final Items INSTANCE = new Items();

    @Nullable
    private Supplier<WirelessCraftingGridItem> wirelessCraftingGrid;
    @Nullable
    private Supplier<WirelessCraftingGridItem> creativeWirelessCraftingGrid;
    @Nullable
    private Supplier<WirelessPatternGridItem> wirelessPatternGrid;
    @Nullable
    private Supplier<WirelessPatternGridItem> creativeWirelessPatternGrid;

    private Items() {
    }

    public WirelessCraftingGridItem getWirelessCraftingGrid() {
        return requireNonNull(wirelessCraftingGrid).get();
    }

    public void setWirelessCraftingGrid(final Supplier<WirelessCraftingGridItem> supplier) {
        this.wirelessCraftingGrid = supplier;
    }

    public WirelessCraftingGridItem getCreativeWirelessCraftingGrid() {
        return requireNonNull(creativeWirelessCraftingGrid).get();
    }

    public void setCreativeWirelessCraftingGrid(final Supplier<WirelessCraftingGridItem> supplier) {
        this.creativeWirelessCraftingGrid = supplier;
    }

    public WirelessPatternGridItem getWirelessPatternGrid() {
        return requireNonNull(wirelessPatternGrid).get();
    }

    public void setWirelessPatternGrid(final Supplier<WirelessPatternGridItem> supplier) {
        this.wirelessPatternGrid = supplier;
    }

    public WirelessPatternGridItem getCreativeWirelessPatternGrid() {
        return requireNonNull(creativeWirelessPatternGrid).get();
    }

    public void setCreativeWirelessPatternGrid(final Supplier<WirelessPatternGridItem> supplier) {
        this.creativeWirelessPatternGrid = supplier;
    }
}
