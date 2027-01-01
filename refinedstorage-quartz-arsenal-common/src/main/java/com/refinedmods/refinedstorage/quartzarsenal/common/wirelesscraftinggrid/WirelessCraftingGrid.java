package com.refinedmods.refinedstorage.quartzarsenal.common.wirelesscraftinggrid;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.common.api.storage.PlayerActor;
import com.refinedmods.refinedstorage.common.api.support.network.item.NetworkItemContext;
import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.grid.CraftingGrid;
import com.refinedmods.refinedstorage.common.grid.DirectCommitExtractTransaction;
import com.refinedmods.refinedstorage.common.grid.ExtractTransaction;
import com.refinedmods.refinedstorage.common.grid.SnapshotExtractTransaction;
import com.refinedmods.refinedstorage.common.support.RecipeMatrix;
import com.refinedmods.refinedstorage.common.support.RecipeMatrixContainer;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.quartzarsenal.common.DataComponents;
import com.refinedmods.refinedstorage.quartzarsenal.common.Platform;
import com.refinedmods.refinedstorage.quartzarsenal.common.support.AbstractWirelessGrid;

import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

class WirelessCraftingGrid extends AbstractWirelessGrid implements CraftingGrid {
    private final NetworkItemContext context;
    private final Level level;
    @Nullable
    private final RecipeMatrix<CraftingRecipe, CraftingInput> craftingRecipe;
    private final PlayerSlotReference playerSlotReference;

    WirelessCraftingGrid(final Player player, final NetworkItemContext context,
                         final PlayerSlotReference playerSlotReference) {
        super(context);
        this.level = player.level();
        this.context = context;
        this.playerSlotReference = playerSlotReference;
        this.craftingRecipe = createMatrix(player, () -> updateCraftingRecipe(player), playerSlotReference);
    }

    @Override
    protected long getOpenEnergyUsage() {
        return Platform.getConfig().getWirelessCraftingGrid().getOpenEnergyUsage();
    }

    @Override
    protected long getAutocraftingEnergyUsage() {
        return Platform.getConfig().getWirelessCraftingGrid().getAutocraftingEnergyUsage();
    }

    private static RecipeMatrix<CraftingRecipe, CraftingInput> createMatrix(
        final Player player,
        final Runnable listener,
        final PlayerSlotReference playerSlotReference
    ) {
        final RecipeMatrix<CraftingRecipe, CraftingInput> recipe = RecipeMatrix.crafting(listener, player::level);
        final ItemStack stack = playerSlotReference.get(player);
        setMatrixSlots(stack, recipe);
        return recipe;
    }

    private static void setMatrixSlots(final ItemStack stack,
                                       final RecipeMatrix<CraftingRecipe, CraftingInput> recipe) {
        final WirelessCraftingGridState state = stack.get(DataComponents.INSTANCE.getWirelessCraftingGridState());
        if (state == null) {
            return;
        }
        final CraftingInput.Positioned positioned = state.input();
        final int left = positioned.left();
        final int top = positioned.top();
        final CraftingInput input = positioned.input();
        for (int y = 0; y < input.height(); ++y) {
            for (int x = 0; x < input.width(); ++x) {
                final int matrixIndex = x + left + (y + top) * recipe.getMatrix().getWidth();
                recipe.getMatrix().setItem(matrixIndex, input.getItem(x, y).copy());
            }
        }
    }

    private void updateCraftingRecipe(final Player player) {
        if (craftingRecipe == null) {
            return;
        }
        final CraftingInput.Positioned input = craftingRecipe.getMatrix().asPositionedCraftInput();
        final ItemStack stack = playerSlotReference.get(player);
        stack.set(DataComponents.INSTANCE.getWirelessCraftingGridState(), new WirelessCraftingGridState(input));
    }

    @Override
    public RecipeMatrixContainer getCraftingMatrix() {
        return requireNonNull(craftingRecipe).getMatrix();
    }

    @Override
    public ResultContainer getCraftingResult() {
        return requireNonNull(craftingRecipe).getResult();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(final Player player, final CraftingInput craftingInput) {
        return requireNonNull(craftingRecipe).getRemainingItems(level, player, craftingInput);
    }

    @Override
    public ExtractTransaction startExtractTransaction(final Player player, final boolean directCommit) {
        return getNetworkForActiveGrid()
            .map(network -> network.getComponent(StorageNetworkComponent.class))
            .map(storage -> (ExtractTransaction) new WirelessCraftingGridExtractTransaction(
                context,
                createExtractTransaction(player, directCommit, storage)
            ))
            .orElse(ExtractTransaction.NOOP);
    }

    private ExtractTransaction createExtractTransaction(final Player player,
                                                        final boolean directCommit,
                                                        final StorageNetworkComponent storage) {
        return directCommit
            ? new DirectCommitExtractTransaction(storage)
            : new SnapshotExtractTransaction(player, storage, getCraftingMatrix());
    }

    @Override
    public boolean clearMatrix(final Player player, final boolean toPlayerInventory) {
        final boolean success = toPlayerInventory
            ? getCraftingMatrix().clearToPlayerInventory(player)
            : clearMatrixIntoStorage(player);
        if (success) {
            context.drainEnergy(Platform.getConfig().getWirelessCraftingGrid().getClearMatrixEnergyUsage());
        }
        return success;
    }

    private boolean clearMatrixIntoStorage(final Player player) {
        return getNetworkForActiveGrid()
            .map(network -> network.getComponent(StorageNetworkComponent.class))
            .map(storage -> getCraftingMatrix().clearIntoStorage(storage, player))
            .orElse(false);
    }

    @Override
    public void transferRecipe(final Player player, final List<List<ItemResource>> recipe) {
        context.drainEnergy(Platform.getConfig().getWirelessCraftingGrid().getRecipeTransferEnergyUsage());
        getCraftingMatrix().transferRecipe(
            player,
            getNetworkForActiveGrid().map(network -> network.getComponent(StorageNetworkComponent.class))
                .orElse(null),
            recipe
        );
    }

    @Override
    public void acceptQuickCraft(final Player player, final ItemStack craftedStack) {
        if (player.getInventory().add(craftedStack)) {
            return;
        }
        final long inserted = getNetworkForActiveGrid()
            .map(network -> network.getComponent(StorageNetworkComponent.class))
            .map(rootStorage -> rootStorage.insert(
                ItemResource.ofItemStack(craftedStack),
                craftedStack.getCount(),
                Action.EXECUTE,
                new PlayerActor(player)
            ))
            .orElse(0L);
        if (inserted != craftedStack.getCount()) {
            final long remainder = craftedStack.getCount() - inserted;
            final ItemStack remainderStack = craftedStack.copyWithCount((int) remainder);
            player.drop(remainderStack, false);
        }
    }

    @Override
    public boolean canMenuStayOpen(final Player player) {
        return playerSlotReference.get(player).getItem() instanceof WirelessCraftingGridItem;
    }
}
