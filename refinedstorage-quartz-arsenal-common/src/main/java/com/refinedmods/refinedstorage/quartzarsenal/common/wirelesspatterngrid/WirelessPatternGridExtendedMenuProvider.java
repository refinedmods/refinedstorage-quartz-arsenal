package com.refinedmods.refinedstorage.quartzarsenal.common.wirelesspatterngrid;

import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGrid;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridData;
import com.refinedmods.refinedstorage.common.support.containermenu.ExtendedMenuProvider;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class WirelessPatternGridExtendedMenuProvider implements ExtendedMenuProvider<WirelessPatternGridData> {
    private final Component name;
    private final PatternGrid patternGrid;
    private final PlayerSlotReference playerSlotReference;

    WirelessPatternGridExtendedMenuProvider(final Component name,
                                            final PatternGrid patternGrid,
                                            final PlayerSlotReference playerSlotReference) {
        this.name = name;
        this.patternGrid = patternGrid;
        this.playerSlotReference = playerSlotReference;
    }

    @Override
    public WirelessPatternGridData getMenuData() {
        return new WirelessPatternGridData(PatternGridData.of(patternGrid), playerSlotReference);
    }

    @Override
    public StreamEncoder<RegistryFriendlyByteBuf, WirelessPatternGridData> getMenuCodec() {
        return WirelessPatternGridData.STREAM_CODEC;
    }

    @Override
    public Component getDisplayName() {
        return name;
    }

    @Override
    public AbstractContainerMenu createMenu(final int syncId, final Inventory inventory, final Player player) {
        return new WirelessPatternGridContainerMenu(syncId, inventory, patternGrid, playerSlotReference);
    }
}
