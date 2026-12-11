package sunsetsatellite.retrostorage.util.crafting;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.IItemContainer;
import net.minecraft.core.item.ItemStack;
import sunsetsatellite.catalyst.core.util.io.IItemStackList;
import sunsetsatellite.catalyst.core.util.io.ItemStackList;
import sunsetsatellite.catalyst.fluids.util.FluidStackList;
import sunsetsatellite.retrostorage.api.INetworkController;

import java.util.List;

public class CraftingNode extends Node {
    private final RecipeEntryCrafting<?, ItemStack> recipe;

    public CraftingNode(boolean root, NetworkCraftable pattern) {
        super(root, pattern);
        this.recipe = pattern.getRecipe();
    }

    public CraftingNode(CompoundTag tag){
        readFromNbt(tag);
        this.recipe = pattern.getRecipe();
    }

    @Override
    public void update(INetworkController network, NodeList nodes, ItemStackList internalStorage, FluidStackList internalFluidStorage, CraftingTask craftingTask) {
        List<ItemStack> simulatedRequirements = requirements.getSingleItemRequirements(true);
        if (simulatedRequirements == null) {
            return;
        }

        if (internalStorage.containsAtLeast(simulatedRequirements)) {
            List<ItemStack> actualRequirements = requirements.getSingleItemRequirements(false);
            if (actualRequirements == null) {
                return;
            }

            craftingTask.processor = network.findProcessor(getPattern());

			boolean consumesContainer = this.getPattern().getRecipe().consumesContainer();
			internalStorage.removeAll(actualRequirements, false, true);

            ItemStack output = this.getPattern().getOutput().get(0).getItem();

            if (!isRoot()) {
                internalStorage.add(output);
				if(!consumesContainer){
					for (ItemStack stack : actualRequirements) {
						if (stack != null)
							if(stack.getItem() instanceof IItemContainer itemContainer && itemContainer.hasContainerItem(stack)) {
								internalStorage.add(itemContainer.getContainerItemStack(stack));
							} else if (stack.getItem().hasContainerItem()) {
								//noinspection DataFlowIssue
								internalStorage.add(stack.getItem().getContainerItem().getDefaultStack());
							}
					}
				}
            } else {
                ItemStack stack = network.addItemToNetwork(output);
                internalStorage.add(stack);
				if(!consumesContainer){
					for (ItemStack container : actualRequirements) {
						if (container != null)
							if(container.getItem() instanceof IItemContainer itemContainer && itemContainer.hasContainerItem(container)) {
								ItemStack leftover = network.addItemToNetwork(itemContainer.getContainerItemStack(container));
								if (leftover != null) internalStorage.add(leftover);
							} else if (container.getItem().hasContainerItem()) {
								//noinspection DataFlowIssue
								ItemStack leftover = network.addItemToNetwork(container.getItem().getContainerItem().getDefaultStack());
								if (leftover != null) internalStorage.add(leftover);
							}
					}
				}
            }

            next();

            craftingTask.onSingleDone(this);

            if (getQuantity() <= 0) {
                craftingTask.onAllDone(this);
            }
        }
    }

    @Override
    public void writeToNbt(CompoundTag tag) {
        super.writeToNbt(tag);
        tag.putString("Type", "CraftingNode");
    }

    @Override
    public void readFromNbt(CompoundTag tag) {
        super.readFromNbt(tag);
    }

    public RecipeEntryCrafting<?, ItemStack> getRecipe() {
        return recipe;
    }
}
