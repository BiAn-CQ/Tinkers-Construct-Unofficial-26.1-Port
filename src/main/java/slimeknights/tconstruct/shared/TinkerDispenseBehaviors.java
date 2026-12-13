package slimeknights.tconstruct.shared;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.gadgets.entity.DispenseFancyArmorStand;
import slimeknights.tconstruct.gadgets.item.ShootProjectileDispenserBehavior;
import slimeknights.tconstruct.shared.block.PlaceBlockDispenserBehavior;
import slimeknights.tconstruct.tools.logic.ModifiableArrowDispenserBehavior;
import slimeknights.tconstruct.tools.logic.ModifiableShurikenDispenserBehavior;

import java.util.List;

@EventBusSubscriber(modid = TConstruct.MOD_ID)
public final class TinkerDispenseBehaviors {
  private TinkerDispenseBehaviors() {}

  public static ResourceKey<List<DispenseBehavior>> key(String name) {
    return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, TConstruct.getResource(name));
  }

  @SubscribeEvent
  static void register(RegisterEvent event) {
    event.register(Registries.DISPENSE_BEHAVIOR_TYPE, registry -> {
      registry.register(TConstruct.getResource("shoot_projectile"), ShootProjectileDispenserBehavior.CODEC);
      registry.register(TConstruct.getResource("fancy_armor_stand"), DispenseFancyArmorStand.CODEC);
      registry.register(TConstruct.getResource("arrow"), ModifiableArrowDispenserBehavior.CODEC);
      registry.register(TConstruct.getResource("shuriken"), ModifiableShurikenDispenserBehavior.CODEC);
      registry.register(TConstruct.getResource("place_tank"), PlaceBlockDispenserBehavior.CODEC);
    });
  }
}
