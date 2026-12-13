package slimeknights.tconstruct.library.recipe.casting.material;

import slimeknights.tconstruct.library.recipe.MaterialTinkerIngredients;
import slimeknights.tconstruct.library.recipe.TinkerIngredients;


import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.recipe.data.AbstractRecipeBuilder;
import slimeknights.tconstruct.library.json.predicate.material.MaterialPredicate;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.casting.material.ToolCastingRecipe.CastPurpose;
import slimeknights.tconstruct.library.recipe.ingredient.MaterialIngredient;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@SuppressWarnings({"unused", "WeakerAccess"})
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "castingRecipe")
public class MaterialCastingRecipeBuilder extends AbstractRecipeBuilder<MaterialCastingRecipeBuilder> {
  @Nullable
  private final IMaterialItem result;
  @Nullable
  private final IModifiable resultTool;
  private final RecipeType<?> recipeType;
  private final RecipeSerializer<? extends AbstractMaterialCastingRecipe> recipeSerializer;
  private Ingredient cast = TinkerIngredients.EMPTY;
  @Setter
  private int itemCost = 0;
  private CastPurpose castPurpose = CastPurpose.CATALYST;
  private boolean switchSlots = false;
  @Setter
  private IJsonPredicate<MaterialVariantId> allowedMaterials = MaterialPredicate.ANY;
  /** Extra materials for tool casting. Has no impact on part casting. */
  private final List<MaterialVariantId> extraMaterials = new ArrayList<>();
  private boolean fluidSwapping = true;

  /** Controls whether tool casting also permits replacing materials with fluid. */
  public MaterialCastingRecipeBuilder fluidSwapping(boolean enabled) {
    this.fluidSwapping = enabled;
    return this;
  }

  /**
   * Creates a new material casting recipe for an basin recipe
   * @param result            Material item result
   * @return  Builder instance
   */
  public static MaterialCastingRecipeBuilder basinRecipe(IMaterialItem result) {
    return castingRecipe(result, null, TinkerRecipeTypes.CASTING_BASIN.get(), TinkerSmeltery.basinMaterialSerializer.get());
  }

  /**
   * Creates a new material casting recipe for an table recipe
   * @param result            Material item result
   * @return  Builder instance
   */
  public static MaterialCastingRecipeBuilder tableRecipe(IMaterialItem result) {
    return castingRecipe(result, null, TinkerRecipeTypes.CASTING_TABLE.get(), TinkerSmeltery.tableMaterialSerializer.get());
  }

  /**
   * Creates a new material casting recipe for an basin recipe
   * @param result            Material item result
   * @return  Builder instance
   */
  public static MaterialCastingRecipeBuilder basinRecipe(IModifiable result) {
    return castingRecipe(null, result, TinkerRecipeTypes.CASTING_BASIN.get(), TinkerSmeltery.basinToolSerializer.get());
  }

  /**
   * Creates a new material casting recipe for an table recipe
   * @param result            Material item result
   * @return  Builder instance
   */
  public static MaterialCastingRecipeBuilder tableRecipe(IModifiable result) {
    return castingRecipe(null, result, TinkerRecipeTypes.CASTING_TABLE.get(), TinkerSmeltery.tableToolSerializer.get());
  }

  /**
   * Set the cast to the given ingredient
   * @param cast      Ingredient
   * @param purpose   Function the cast performs. For tool casting, see {@link #setCast(Ingredient, boolean)}.
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setCast(Ingredient cast, CastPurpose purpose) {
    this.cast = cast;
    this.castPurpose = purpose;
    return this;
  }

  /**
   * Set the cast to the given ingredient
   * @param cast      Ingredient
   * @param consumed  If true, cast is consumed. For tool casting, see {@link #setCast(Ingredient, CastPurpose)}.
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setCast(Ingredient cast, boolean consumed) {
    return setCast(cast, consumed ? CastPurpose.CONSUMED : CastPurpose.CATALYST);
  }

  /**
   * Sets the cast to the given item.
   * @param item      Cast item
   * @param purpose   Function the cast performs. For part casting, see {@link #setCast(ItemLike, boolean)}.
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setCast(ItemLike item, CastPurpose purpose) {
    return this.setCast(TinkerIngredients.of(item), purpose);
  }

  /**
   * Sets the cast to the given item
   * @param item      Cast item
   * @param consumed  If true, cast is consumed. For tool casting, see {@link #setCast(ItemLike, CastPurpose)}.
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setCast(ItemLike item, boolean consumed) {
    return this.setCast(TinkerIngredients.of(item), consumed);
  }

  /**
   * Sets the cast to the given tag
   * @param tag       Cast tag
   * @param consumed  If true, cast is consumed. For tool casting, see {@link #setCast(Ingredient, CastPurpose)}.
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setCast(TagKey<Item> tag, boolean consumed) {
    return this.setCast(TinkerIngredients.of(tag), consumed);
  }

  /**
   * Sets the cast to the given tool part with the proper ingredient type
   * @param part      Cast part item
   * @param first     If true, the part is the first material. If false it is the second
   * @return  Builder instance
   */
  public MaterialCastingRecipeBuilder setPart(ItemLike part, boolean first) {
    return this.setCast(MaterialTinkerIngredients.of(part), first ? CastPurpose.FIRST_MATERIAL : CastPurpose.SECOND_MATERIAL);
  }

  /**
   * Set output of recipe to be put into the input slot.
   * Mostly used for cast creation
   */
  public MaterialCastingRecipeBuilder setSwitchSlots() {
    this.switchSlots = true;
    return this;
  }

  /** Adds a material to set after the end of the parts list */
  public MaterialCastingRecipeBuilder addExtraMaterial(MaterialVariantId material) {
    extraMaterials.add(material);
    return this;
  }

  @Override
  public void save(RecipeOutput consumer) {
    this.save(consumer, BuiltInRegistries.ITEM.getKey(Objects.requireNonNull(this.result).asItem()));
  }

  @Override
  public void save(RecipeOutput consumer, Identifier id) {
    if (this.itemCost <= 0) {
      throw new IllegalStateException("Material casting recipes require a positive amount of fluid");
    }
    var advancementId = this.buildOptionalAdvancement(consumer, id, "casting");
    if (result != null) {
      saveRecipe(consumer, id, new MaterialCastingRecipe(recipeType, recipeSerializer, id, group, cast, itemCost, result, allowedMaterials, castPurpose != CastPurpose.CATALYST, switchSlots), advancementId);
    } else if (resultTool != null) {
      saveRecipe(consumer, id, new ToolCastingRecipe(recipeType, recipeSerializer, id, group, cast, itemCost, castPurpose, resultTool, allowedMaterials, extraMaterials, fluidSwapping), advancementId);
    } else {
      throw new IllegalArgumentException("Must have either result or result tool");
    }
  }
}
