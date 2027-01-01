package com.refinedmods.refinedstorage.quartzarsenal.common;

import com.refinedmods.refinedstorage.quartzarsenal.common.wirelesscraftinggrid.WirelessCraftingGridContainerMenu;
import com.refinedmods.refinedstorage.quartzarsenal.common.wirelesspatterngrid.WirelessPatternGridContainerMenu;

import java.util.function.Supplier;

import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

public final class Menus {
    public static final Menus INSTANCE = new Menus();

    @Nullable
    private Supplier<MenuType<WirelessCraftingGridContainerMenu>> wirelessCraftingGrid;
    @Nullable
    private Supplier<MenuType<WirelessPatternGridContainerMenu>> wirelessPatternGrid;

    private Menus() {
    }

    public void setWirelessCraftingGrid(final Supplier<MenuType<WirelessCraftingGridContainerMenu>> supplier) {
        this.wirelessCraftingGrid = supplier;
    }

    public MenuType<WirelessCraftingGridContainerMenu> getWirelessCraftingGrid() {
        return requireNonNull(wirelessCraftingGrid).get();
    }

    public void setWirelessPatternGrid(final Supplier<MenuType<WirelessPatternGridContainerMenu>> supplier) {
        this.wirelessPatternGrid = supplier;
    }

    public MenuType<WirelessPatternGridContainerMenu> getWirelessPatternGrid() {
        return requireNonNull(wirelessPatternGrid).get();
    }
}
