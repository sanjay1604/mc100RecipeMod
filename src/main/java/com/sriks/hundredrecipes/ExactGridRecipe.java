package com.sriks.hundredrecipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Crafting recipe where every ingredient must be in its exact slot of the 3x3 crafting table
 * (A1..C3, see README). Unlike vanilla shaped recipes it cannot slide around the grid,
 * and it does not work in the 2x2 inventory grid.
 */
public class ExactGridRecipe implements CraftingRecipe
{
    private final ResourceLocation id;
    private final CraftingBookCategory category;
    private final NonNullList<Ingredient> grid; // always 9 entries, Ingredient.EMPTY for a blank slot
    private final ItemStack result;

    public ExactGridRecipe(ResourceLocation id, CraftingBookCategory category, NonNullList<Ingredient> grid, ItemStack result)
    {
        this.id = id;
        this.category = category;
        this.grid = grid;
        this.result = result;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level)
    {
        if (container.getWidth() != 3 || container.getHeight() != 3)
            return false;
        for (int i = 0; i < 9; i++)
        {
            if (!grid.get(i).test(container.getItem(i)))
                return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess)
    {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess)
    {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return grid;
    }

    @Override
    public ResourceLocation getId()
    {
        return id;
    }

    @Override
    public CraftingBookCategory category()
    {
        return category;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return HundredRecipesMod.EXACT_GRID_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<ExactGridRecipe>
    {
        @Override
        public ExactGridRecipe fromJson(ResourceLocation id, JsonObject json)
        {
            CraftingBookCategory category = CraftingBookCategory.CODEC.byName(GsonHelper.getAsString(json, "category", null), CraftingBookCategory.MISC);

            JsonObject keyJson = GsonHelper.getAsJsonObject(json, "key");
            Map<Character, Ingredient> key = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : keyJson.entrySet())
            {
                if (e.getKey().length() != 1 || e.getKey().equals(" "))
                    throw new JsonParseException("Invalid key '" + e.getKey() + "': must be a single non-space character");
                key.put(e.getKey().charAt(0), Ingredient.fromJson(e.getValue(), false));
            }

            JsonArray pattern = GsonHelper.getAsJsonArray(json, "pattern");
            if (pattern.size() != 3)
                throw new JsonParseException("Pattern must have exactly 3 rows (rows 1-3)");

            NonNullList<Ingredient> grid = NonNullList.withSize(9, Ingredient.EMPTY);
            for (int row = 0; row < 3; row++)
            {
                String line = GsonHelper.convertToString(pattern.get(row), "pattern[" + row + "]");
                if (line.length() != 3)
                    throw new JsonParseException("Pattern row " + (row + 1) + " must be exactly 3 characters (columns A-C)");
                for (int col = 0; col < 3; col++)
                {
                    char c = line.charAt(col);
                    if (c == ' ')
                        continue;
                    Ingredient ingredient = key.get(c);
                    if (ingredient == null)
                        throw new JsonParseException("Pattern uses '" + c + "' but it is not defined in key");
                    grid.set(row * 3 + col, ingredient);
                }
            }

            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new ExactGridRecipe(id, category, grid, result);
        }

        @Override
        public ExactGridRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
        {
            CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
            NonNullList<Ingredient> grid = NonNullList.withSize(9, Ingredient.EMPTY);
            for (int i = 0; i < 9; i++)
                grid.set(i, Ingredient.fromNetwork(buf));
            return new ExactGridRecipe(id, category, grid, buf.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ExactGridRecipe recipe)
        {
            buf.writeEnum(recipe.category);
            for (Ingredient ingredient : recipe.grid)
                ingredient.toNetwork(buf);
            buf.writeItem(recipe.result);
        }
    }
}
