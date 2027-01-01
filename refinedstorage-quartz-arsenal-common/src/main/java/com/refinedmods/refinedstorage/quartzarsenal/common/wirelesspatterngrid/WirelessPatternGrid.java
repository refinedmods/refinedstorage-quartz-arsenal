package com.refinedmods.refinedstorage.quartzarsenal.common.wirelesspatterngrid;

import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.support.network.item.NetworkItemContext;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer;
import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGrid;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridState;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.ProcessingInputContainer;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.StonecutterInputContainer;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.quartzarsenal.common.DataComponents;
import com.refinedmods.refinedstorage.quartzarsenal.common.Platform;
import com.refinedmods.refinedstorage.quartzarsenal.common.support.AbstractWirelessGrid;

import java.util.List;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

class WirelessPatternGrid extends AbstractWirelessGrid implements PatternGrid {
    private final Player player;
    private final NetworkItemContext context;
    private final PlayerSlotReference playerSlotReference;
    private final PatternGridState state;

    WirelessPatternGrid(final Player player,
                        final NetworkItemContext context,
                        final PlayerSlotReference playerSlotReference) {
        super(context);
        this.player = player;
        this.context = context;
        this.playerSlotReference = playerSlotReference;
        this.state = new PatternGridState(
            this::saveState,
            player::level,
            () -> context.resolveNetwork().orElse(null)
        );
        loadState();
    }

    private void loadState() {
        final CustomData data = playerSlotReference.get(player).get(
            DataComponents.INSTANCE.getWirelessPatternGridState()
        );
        if (data == null) {
            return;
        }
        state.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), data.copyTag()));
        state.updateRecipes(player.level());
    }

    private void saveState() {
        final TagValueOutput output = TagValueOutput.createWithContext(
            ProblemReporter.DISCARDING,
            player.registryAccess()
        );
        state.store(output);
        playerSlotReference.get(player).set(
            DataComponents.INSTANCE.getWirelessPatternGridState(),
            CustomData.of(output.buildResult())
        );
    }

    @Override
    protected long getOpenEnergyUsage() {
        return Platform.getConfig().getWirelessPatternGrid().getOpenEnergyUsage();
    }

    @Override
    protected long getAutocraftingEnergyUsage() {
        return Platform.getConfig().getWirelessPatternGrid().getAutocraftingEnergyUsage();
    }

    @Override
    public Container getPatternInput() {
        return state.getPatternInput();
    }

    @Override
    public Container getPatternOutput() {
        return state.getPatternOutput();
    }

    @Override
    public PatternType getPatternType() {
        return state.getPatternType();
    }

    @Override
    public void setPatternType(final PatternType patternType) {
        state.setPatternType(patternType);
    }

    @Override
    public Container getCraftingMatrix() {
        return state.getCraftingMatrix();
    }

    @Override
    public Container getCraftingResult() {
        return state.getCraftingResult();
    }

    @Override
    public boolean isFuzzyMode() {
        return state.isFuzzyMode();
    }

    @Override
    public void setFuzzyMode(final boolean fuzzyMode) {
        state.setFuzzyMode(fuzzyMode);
    }

    @Override
    public ProcessingInputContainer getProcessingInput() {
        return state.getProcessingInput();
    }

    @Override
    public ResourceContainer getProcessingOutput() {
        return state.getProcessingOutput();
    }

    @Override
    public StonecutterInputContainer getStonecutterInput() {
        return state.getStonecutterInput();
    }

    @Override
    public int getStonecutterSelectedRecipe() {
        return state.getStonecutterSelectedRecipe();
    }

    @Override
    public void setStonecutterSelectedRecipe(final int index) {
        state.setStonecutterSelectedRecipe(index);
    }

    @Override
    public Container getSmithingTableMatrix() {
        return state.getSmithingTableMatrix();
    }

    @Override
    public Container getSmithingTableResult() {
        return state.getSmithingTableResult();
    }

    @Override
    public void clear() {
        state.clear();
    }

    @Override
    public void createPattern() {
        if (state.createPattern()) {
            context.drainEnergy(Platform.getConfig().getWirelessPatternGrid().getCreatePatternEnergyUsage());
        }
    }

    @Override
    public void copyPattern(final ItemStack stack) {
        state.copyPattern(stack);
    }

    @Override
    public void transferCraftingRecipe(final Player menuPlayer, final List<List<ItemResource>> recipe) {
        state.transferCraftingRecipe(menuPlayer, recipe);
    }

    @Override
    public void transferProcessingRecipe(final Player menuPlayer,
                                         final List<List<ResourceAmount>> inputs,
                                         final List<List<ResourceAmount>> outputs) {
        state.transferProcessingRecipe(menuPlayer, inputs, outputs);
    }

    @Override
    public void transferStonecutterRecipe(final ItemResource input, final ItemResource selectedOutput) {
        state.transferStonecutterRecipe(input, selectedOutput);
    }

    @Override
    public void transferSmithingTableRecipe(final Player menuPlayer,
                                            final List<ItemResource> templates,
                                            final List<ItemResource> bases,
                                            final List<ItemResource> additions) {
        state.transferSmithingTableRecipe(menuPlayer, templates, bases, additions);
    }

    @Override
    public boolean canMenuStayOpen(final Player menuPlayer) {
        return playerSlotReference.get(menuPlayer).getItem() instanceof WirelessPatternGridItem;
    }
}
