package slimeknights.tconstruct.common.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import slimeknights.mantle.recipe.data.IRecipeHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.utils.ResourceId;


/**
 * Shared logic for each module's recipe provider
 */
public abstract class BaseRecipeProvider extends RecipeProvider implements IRecipeHelper {
  public BaseRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
    super(recipes, advancements, TConstruct.MOD_ID);
    TConstruct.sealTinkersClass(this, "BaseRecipeProvider", "BaseRecipeProvider is trivial to recreate and directly extending can lead to addon recipes polluting our namespace.");
  }

  @Override
  protected final void buildRecipes() {
    buildTinkersRecipes(output);
  }

  /** Builds recipes through the native 1.21 recipe sink. */
  protected abstract void buildTinkersRecipes(RecipeOutput output);

  /** Resolves the visibility conflict between the native provider and Mantle's recipe helper. */
  @Override
  public Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item) {
    return super.has(item);
  }

  /** Resolves the visibility conflict between the native provider and Mantle's recipe helper. */
  @Override
  public Criterion<InventoryChangeTrigger.TriggerInstance> has(TagKey<Item> tag) {
    return IRecipeHelper.super.has(tag);
  }

  @Override
  public String getModId() {
    return TConstruct.MOD_ID;
  }

  /** Extends a typed Tinkers ID while preserving the recipe provider namespace. */
  protected Identifier wrap(ResourceId id, String prefix, String suffix) {
    return wrap(id.location(), prefix, suffix);
  }

  /** Prefixes a typed Tinkers ID. */
  protected Identifier prefix(ResourceId id, String prefix) {
    return prefix(id.location(), prefix);
  }

  /** Suffixes a typed Tinkers ID. */
  protected Identifier suffix(ResourceId id, String suffix) {
    return suffix(id.location(), suffix);
  }
}
