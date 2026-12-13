package slimeknights.tconstruct.world.logic;

import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.core.Holder;
import java.util.Optional;
import slimeknights.mantle.data.MantleCodecs;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

/** Replaces a trade's placeholder result with a randomized ancient tool. */
public class AncientToolTradeFunction extends LootItemConditionalFunction {
  public static final MapCodec<AncientToolTradeFunction> CODEC = RecordCodecBuilder.mapCodec(
    instance -> instance.group(MantleCodecs.LOOT_CONDITION.forGetter(function -> function.condition)).apply(instance, AncientToolTradeFunction::new));

  private AncientToolTradeFunction(Optional<Holder<LootItemCondition>> conditions) {
    super(conditions);
  }

  @Override
  protected ItemStack run(ItemStack stack, LootContext context) {
    return AncientToolItemListing.createResult(context.getRandom());
  }

  @Override
  public MapCodec<? extends LootItemConditionalFunction> codec() {
    return CODEC;
  }
  @Override
  protected void validateCustom(ValidationContext context) {}

}
