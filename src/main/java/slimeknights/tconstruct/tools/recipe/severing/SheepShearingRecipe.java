package slimeknights.tconstruct.tools.recipe.severing;

import slimeknights.tconstruct.library.recipe.TinkerIngredients;

import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.helper.ItemOutput;
import slimeknights.mantle.recipe.ingredient.EntityIngredient;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipe;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.Map;

public class SheepShearingRecipe extends SeveringRecipe {
  public static final Map<DyeColor,ItemLike> WOOL_BY_COLOR = Util.make(Maps.newEnumMap(DyeColor.class), map -> {
    map.put(DyeColor.WHITE, Blocks.WOOL.pick(DyeColor.WHITE));
    map.put(DyeColor.ORANGE, Blocks.WOOL.pick(DyeColor.ORANGE));
    map.put(DyeColor.MAGENTA, Blocks.WOOL.pick(DyeColor.MAGENTA));
    map.put(DyeColor.LIGHT_BLUE, Blocks.WOOL.pick(DyeColor.LIGHT_BLUE));
    map.put(DyeColor.YELLOW, Blocks.WOOL.pick(DyeColor.YELLOW));
    map.put(DyeColor.LIME, Blocks.WOOL.pick(DyeColor.LIME));
    map.put(DyeColor.PINK, Blocks.WOOL.pick(DyeColor.PINK));
    map.put(DyeColor.GRAY, Blocks.WOOL.pick(DyeColor.GRAY));
    map.put(DyeColor.LIGHT_GRAY, Blocks.WOOL.pick(DyeColor.LIGHT_GRAY));
    map.put(DyeColor.CYAN, Blocks.WOOL.pick(DyeColor.CYAN));
    map.put(DyeColor.PURPLE, Blocks.WOOL.pick(DyeColor.PURPLE));
    map.put(DyeColor.BLUE, Blocks.WOOL.pick(DyeColor.BLUE));
    map.put(DyeColor.BROWN, Blocks.WOOL.pick(DyeColor.BROWN));
    map.put(DyeColor.GREEN, Blocks.WOOL.pick(DyeColor.GREEN));
    map.put(DyeColor.RED, Blocks.WOOL.pick(DyeColor.RED));
    map.put(DyeColor.BLACK, Blocks.WOOL.pick(DyeColor.BLACK));
  });
  public static final RecordLoadable<SheepShearingRecipe> LOADER = RecordLoadable.create(ContextKey.ID.requiredField(), BASE_CHANCE_FIELD, LOOTING_BONUS_FIELD, SheepShearingRecipe::new);

  public SheepShearingRecipe(Identifier id, float baseChance, float lootingBonus) {
    super(id, EntityIngredient.of(EntityTypes.SHEEP), ItemOutput.fromItem(Blocks.WOOL.pick(DyeColor.WHITE), 2), baseChance, lootingBonus);
  }

  @Override
  public RecipeSerializer getSerializer() {
    return TinkerModifiers.sheepShearing.get();
  }

  @Override
  public ItemStack getOutput(Entity entity) {
    if (entity instanceof Sheep sheep) {
      if (!sheep.isSheared() && !sheep.isBaby()) {
        return new ItemStack(WOOL_BY_COLOR.get(sheep.getColor()), 2);
      }
    }
    return ItemStack.EMPTY;
  }
}
