package slimeknights.tconstruct.tools.modifiers.loot;

import net.minecraft.world.level.storage.loot.ValidationContext;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.shared.TinkerAttributes;

import java.util.Set;

/** Condition to check if the enemy has the chrysophilite modifier */
public class ChrysophiliteLootCondition implements LootItemCondition {
  public static final ChrysophiliteLootCondition INSTANCE = new ChrysophiliteLootCondition();
  public static final MapCodec<ChrysophiliteLootCondition> CODEC = MapCodec.unit(INSTANCE);

  private ChrysophiliteLootCondition() {}

  public boolean test(LootContext context) {
    return context.getOptional(LootContextParams.THIS_ENTITY) instanceof LivingEntity living
           && living.getAttributeValue(TinkerAttributes.CHRYSOPHILITE) >= 1;
  }

  @Override
  public MapCodec<? extends LootItemCondition> codec() {
    return CODEC;
  }
  @Override
  public Boolean constantValue(ConstantConditionEvaluationContext context) {
    return null;
  }

  @Override
  public void validate(ValidationContext context) {}


}
