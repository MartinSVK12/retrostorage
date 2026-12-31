package sunsetsatellite.retrostorage.util.crafting;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeBranch;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.retrostorage.util.VariantStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class NetworkCraftable {
    private RecipeEntryCrafting<?, ItemStack> recipe;
    private CraftingProcess process;

    public NetworkCraftable(@NotNull RecipeEntryCrafting<?, ItemStack> recipe) {
        this.recipe = recipe;
        this.process = null;
    }

    public NetworkCraftable(@NotNull CraftingProcess process) {
        this.process = process;
        this.recipe = null;
    }

    public NetworkCraftable(@NotNull CompoundTag tag) {
        readFromNBT(tag);
    }

    public RecipeEntryCrafting<?, ItemStack> getRecipe() {
        return recipe;
    }

    public CraftingProcess getProcess() {
        return process;
    }

    public CraftableType getType() {
        if (recipe != null) {
            return CraftableType.RECIPE;
        } else if (process != null) {
            return CraftableType.PROCESS;
        }
        return null;
    }

    public List<VariantStack> getOutput() {
        CraftableType type = getType();
        if (type == null) {
            return Collections.emptyList();
        }
        switch (type) {
            case RECIPE: {
                if (recipe != null) {
                    ItemStack output = recipe.getOutput();
                    if (output != null) {
                        ArrayList<VariantStack> list = new ArrayList<>();
                        list.add(new VariantStack(output.copy()));
                        return list;
                    }
                }
                return Collections.emptyList();
            }
            case PROCESS:
                if (process != null) {
                    return new ArrayList<>(process.getAllOutputs());
                }
                return Collections.emptyList();
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NetworkCraftable)) return false;

        NetworkCraftable craftable = (NetworkCraftable) o;
        return Objects.equals(getRecipe(), craftable.getRecipe()) && Objects.equals(getProcess(), craftable.getProcess());
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(getRecipe());
        result = 31 * result + Objects.hashCode(getProcess());
        return result;
    }
    
    public void readFromNBT(CompoundTag tag) {
        if (!tag.containsKey("Type")) {
            return;
        }
        CraftableType type = CraftableType.valueOf(tag.getString("Type"));
        switch (type){
            case RECIPE:
                try {
                    RecipeBranch<RecipeEntryBase<?, ?, ?>> branch = Registries.RECIPES.getRecipeFromKey(tag.getString("Recipe"));
                    if (branch != null && (branch.recipe instanceof RecipeEntryCraftingShaped || branch.recipe instanceof RecipeEntryCraftingShapeless)) {
                        recipe = (RecipeEntryCrafting<?, ItemStack>) branch.recipe;
                    }
                } catch (IllegalArgumentException ignored) {
                }
                break;
            case PROCESS:
                process = new CraftingProcess(tag.getCompound("Process"));
                break;
        }
    }
    
    public void writeToNBT(CompoundTag tag) {
        CraftableType type = getType();
        if (type == null) {
            return;
        }
        tag.putString("Type", type.name());
        switch (type){
            case RECIPE:
                tag.putString("Recipe",recipe.toString());
                break;
            case PROCESS:
                CompoundTag processTag = new CompoundTag();
                process.writeToNBT(processTag);
                tag.put("Process",processTag);
                break;
        }
    }

    @Override
    public String toString() {
        if(recipe != null){
            return "Crafting: " + recipe;
        } else if (process != null) {
            return "Process: " + process.name;
        }
        return "Invalid craftable";
    }
}
