package com.refinedmods.refinedstorage.quartzarsenal.common;

import com.refinedmods.refinedstorage.quartzarsenal.common.wirelesscraftinggrid.WirelessCraftingGridState;

import java.util.function.Supplier;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

public final class DataComponents {
    public static final DataComponents INSTANCE = new DataComponents();

    @Nullable
    private Supplier<DataComponentType<WirelessCraftingGridState>> wirelessCraftingGridState;
    @Nullable
    private Supplier<DataComponentType<CustomData>> wirelessPatternGridState;

    private DataComponents() {
    }

    public DataComponentType<WirelessCraftingGridState> getWirelessCraftingGridState() {
        return requireNonNull(wirelessCraftingGridState).get();
    }

    public void setWirelessCraftingGridState(
        @Nullable final Supplier<DataComponentType<WirelessCraftingGridState>> supplier
    ) {
        this.wirelessCraftingGridState = supplier;
    }

    public DataComponentType<CustomData> getWirelessPatternGridState() {
        return requireNonNull(wirelessPatternGridState).get();
    }

    public void setWirelessPatternGridState(@Nullable final Supplier<DataComponentType<CustomData>> supplier) {
        this.wirelessPatternGridState = supplier;
    }
}
