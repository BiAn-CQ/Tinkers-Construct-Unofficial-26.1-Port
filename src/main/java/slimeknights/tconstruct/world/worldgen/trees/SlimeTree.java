package slimeknights.tconstruct.world.worldgen.trees;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.block.FoliageType;

import net.minecraft.util.random.WeightedList;

public final class SlimeTree {
  private SlimeTree() {}

  /** Creates the native 1.21 tree grower matching the former AbstractTreeGrower selection logic. */
  public static TreeGrower create(FoliageType foliageType) {
    ResourceKey<Feature> tree = switch (foliageType) {
      case EARTH -> TinkerStructures.earthSlimeTree;
      case SKY -> TinkerStructures.skySlimeTree;
      case ENDER -> TinkerStructures.enderSlimeTree;
      case BLOOD -> TinkerStructures.bloodSlimeFungus;
      case ICHOR -> TinkerStructures.ichorSlimeFungus;
    };
    WeightedList<ResourceKey<Feature>> trees = foliageType == FoliageType.ENDER
      ? WeightedList.<ResourceKey<Feature>>builder().add(tree, 15).add(TinkerStructures.enderSlimeTreeTall, 85).build()
      : WeightedList.of(tree);
    return new TreeGrower("tconstruct_" + foliageType.getSerializedName() + "_slime", trees, WeightedList.of(), WeightedList.of(), null);
  }
}
