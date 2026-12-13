package slimeknights.tconstruct.common.data.loot;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.shared.TinkerCommons;

import java.util.function.BiConsumer;

public class AdvancementLootTableProvider implements LootTableSubProvider {
  private final Context output;

  public AdvancementLootTableProvider(Context output) {
    this.output = output;
  }

  @Override
  public void run() {
    ResourceKey<LootTable> id = ResourceKey.create(Registries.LOOT_TABLE, TConstruct.getResource("gameplay/starting_book"));
    output.accept(id, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(TinkerCommons.materialsAndYou))));
  }
}
