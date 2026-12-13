package slimeknights.tconstruct.common.recipe;

/** A recipe that contributes to a Tinkers lookup after the recipe set is loaded. */
public interface IIndexedRecipe {
  void addToRecipeIndex();
}
