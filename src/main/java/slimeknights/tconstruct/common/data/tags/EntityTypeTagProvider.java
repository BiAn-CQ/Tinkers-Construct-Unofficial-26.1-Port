package slimeknights.tconstruct.common.data.tags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.entity.EntityTypeIds;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.world.TinkerWorld;

import java.util.concurrent.CompletableFuture;

import static slimeknights.mantle.Mantle.commonResource;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.COLLECTABLES;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.DISCARDABLE_COLLECTABLES;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.NECROTIC_BLACKLIST;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.REFLECTING_BLACKLIST;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.REFLECTING_PRESERVE_OWNER;
import static slimeknights.tconstruct.common.TinkerTags.EntityTypes.TRIDENTS;

@SuppressWarnings("unchecked")
public class EntityTypeTagProvider extends EntityTypeTagsProvider {

  public EntityTypeTagProvider(PackOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, lookupProvider, TConstruct.MOD_ID);
  }

  @SuppressWarnings("removal")
  @Override
  protected void addTags(Provider provider) {
    // mob classes
    this.tag(TinkerTags.EntityTypes.SLIMES)
        .add(EntityTypeIds.SLIME, TinkerWorld.skySlimeEntity.get().builtInRegistryHolder().key(), TinkerWorld.enderSlimeEntity.get().builtInRegistryHolder().key(), TinkerWorld.terracubeEntity.get().builtInRegistryHolder().key());
    this.tag(TinkerTags.EntityTypes.CREEPERS).add(EntityTypeIds.CREEPER);
    this.tag(TinkerTags.EntityTypes.SPIDERS).add(EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);
    this.tag(TinkerTags.EntityTypes.GUARDIANS).add(EntityTypeIds.GUARDIAN, EntityTypeIds.ELDER_GUARDIAN);
    this.tag(TinkerTags.EntityTypes.SILVERFISH).add(EntityTypeIds.SILVERFISH);
    this.tag(TinkerTags.EntityTypes.BLAZES).add(EntityTypeIds.BLAZE);
    this.tag(TinkerTags.EntityTypes.GHASTS).add(EntityTypeIds.GHAST);
    this.tag(TinkerTags.EntityTypes.PHANTOMS).add(EntityTypeIds.PHANTOM);
    this.tag(TinkerTags.EntityTypes.SHULKERS).add(EntityTypeIds.SHULKER);
    this.tag(TinkerTags.EntityTypes.AXOLOTLS).add(EntityTypeIds.AXOLOTL);
    this.tag(TinkerTags.EntityTypes.BEES).add(EntityTypeIds.BEE);
    this.tag(TinkerTags.EntityTypes.FROGS).add(EntityTypeIds.FROG);
    this.tag(TinkerTags.EntityTypes.SQUIDS).add(EntityTypeIds.SQUID);
    this.tag(TinkerTags.EntityTypes.STRIDERS).add(EntityTypeIds.STRIDER);
    this.tag(TinkerTags.EntityTypes.TURTLES).add(EntityTypeIds.TURTLE);
    this.tag(TinkerTags.EntityTypes.VILLAGERS).add(EntityTypeIds.VILLAGER, EntityTypeIds.WANDERING_TRADER, EntityTypeIds.ZOMBIE_VILLAGER);
    this.tag(TinkerTags.EntityTypes.ILLAGERS).add(EntityTypeIds.EVOKER, EntityTypeIds.ILLUSIONER, EntityTypeIds.PILLAGER, EntityTypeIds.VINDICATOR, EntityTypeIds.WITCH);
    this.tag(TinkerTags.EntityTypes.PIGLINS).add(EntityTypeIds.PIGLIN, EntityTypeIds.PIGLIN_BRUTE, EntityTypeIds.ZOMBIFIED_PIGLIN);

    // behavior
    this.tag(EntityTypeTags.FROG_FOOD).add(TinkerWorld.skySlimeEntity.get().builtInRegistryHolder().key(), TinkerWorld.enderSlimeEntity.get().builtInRegistryHolder().key(), TinkerWorld.terracubeEntity.get().builtInRegistryHolder().key());

    // compatability
    this.tag(TinkerTags.EntityTypes.BOBBERS).add(TinkerTools.fishingHook.getKey());


    // tool logic
    // players use tool daamge util
    this.tag(TinkerTags.EntityTypes.DAMAGE_MODIFIER_BLACKLIST).add(EntityTypeIds.PLAYER);
    this.tag(TinkerTags.EntityTypes.PIGGYBACKPACK_BLACKLIST);
    this.tag(TinkerTags.EntityTypes.SMALL_ARMOR).addTag(TinkerTags.EntityTypes.SLIMES);

    // projectile logic
    this.tag(TRIDENTS).add(EntityTypeIds.TRIDENT, TinkerTools.thrownTool.getKey());
    this.tag(TinkerTags.EntityTypes.REUSABLE_AMMO).addTag(TRIDENTS);


    // modifiers
    this.tag(TinkerTags.EntityTypes.KILLAGERS).addTags(TinkerTags.EntityTypes.VILLAGERS, TinkerTags.EntityTypes.ILLAGERS).add(EntityTypeIds.IRON_GOLEM, EntityTypeIds.RAVAGER);
    this.tag(TinkerTags.EntityTypes.BACON_PRODUCER).add(EntityTypeIds.PIG, EntityTypeIds.PIGLIN, EntityTypeIds.HOGLIN);
    // in theory this could just be reusable ammo, but it seems better to keep separate
    this.tag(TinkerTags.EntityTypes.ENDERFERENCE_ARROW_BLACKLIST).addTag(TRIDENTS);
    // prevent dummy from healing you with necrotic
    this.tag(NECROTIC_BLACKLIST)
      .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath("dummmmmmy", "target_dummy")))
      .add(TagEntry.optionalTag(commonResource(NECROTIC_BLACKLIST.location().getPath())));

    // melting
    this.tag(TinkerTags.EntityTypes.MELTING_SHOW).add(EntityTypeIds.IRON_GOLEM, EntityTypeIds.SNOW_GOLEM, EntityTypeIds.VILLAGER, EntityTypeIds.PLAYER);
    this.tag(TinkerTags.EntityTypes.MELTING_HIDE).add(EntityTypeIds.GIANT)
      .addTag(TinkerTags.EntityTypes.MELTING_BLACKLIST)
      .add(TagEntry.optionalTag(TinkerTags.HIDDEN_FROM_RECIPE_VIEWERS));
    this.tag(TinkerTags.EntityTypes.MELTING_BLACKLIST);

    this.tag(TinkerTags.EntityTypes.MELTABLE_FARM_ANIMALS).add(
      EntityTypeIds.CHICKEN, EntityTypeIds.RABBIT, EntityTypeIds.COW, EntityTypeIds.MOOSHROOM,
      EntityTypeIds.PIG, EntityTypeIds.HOGLIN, EntityTypeIds.SHEEP, EntityTypeIds.GOAT,
      EntityTypeIds.COD, EntityTypeIds.SALMON, EntityTypeIds.TROPICAL_FISH);
    this.tag(TinkerTags.EntityTypes.MELTABLE_ZOMBIE).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.ZOMBIE_HORSE);
    this.tag(TinkerTags.EntityTypes.MELTABLE_DROWNED).add(EntityTypeIds.DROWNED);
    this.tag(TinkerTags.EntityTypes.MELTABLE_SKELETON).addTag(EntityTypeTags.SKELETONS).add(EntityTypeIds.SKELETON_HORSE);
    this.tag(TinkerTags.EntityTypes.MELTABLE_ENDER).add(EntityTypeIds.ENDERMAN, EntityTypeIds.ENDERMITE, EntityTypeIds.ENDER_DRAGON);
    this.tag(TinkerTags.EntityTypes.MELTABLE_SLIME).add(EntityTypeIds.SLIME);
    this.tag(TinkerTags.EntityTypes.MELTABLE_MAGMA).add(EntityTypeIds.MAGMA_CUBE);

    this.tag(TinkerTags.EntityTypes.SPAWNS_WITH_WAR_PICK).add(EntityTypeIds.ZOMBIE_VILLAGER, EntityTypeIds.VINDICATOR);
    this.tag(TinkerTags.EntityTypes.SPAWNS_WITH_MELTING_PAN).add(EntityTypeIds.ZOMBIE, EntityTypeIds.ZOMBIE_VILLAGER, EntityTypeIds.HUSK);
    this.tag(TinkerTags.EntityTypes.SPAWNS_WITH_SWASHER_DROWNED).add(EntityTypeIds.DROWNED);
    this.tag(TinkerTags.EntityTypes.SPAWNS_WITH_SWASHER_WITHER_SKELETON).add(EntityTypeIds.WITHER_SKELETON);
    this.tag(TinkerTags.EntityTypes.SPAWNS_WITH_BATTLE_SIGN).addTag(TinkerTags.EntityTypes.PIGLINS);

    // collecting - TODO 1.21: remove legacy tags
    this.tag(COLLECTABLES).add(
        EntityTypeIds.ITEM, TinkerTools.indestructibleItem.getKey(),
        EntityTypeIds.EXPERIENCE_ORB
      ).addTags(TRIDENTS, DISCARDABLE_COLLECTABLES)
      .add(TagEntry.optionalTag(commonResource(COLLECTABLES.location().getPath())));
    this.tag(DISCARDABLE_COLLECTABLES).add(EntityTypeIds.ARROW, EntityTypeIds.SPECTRAL_ARROW, TinkerTools.materialArrow.getKey())
      .add(TagEntry.optionalTag(commonResource(DISCARDABLE_COLLECTABLES.location().getPath())));

    // reflecting - TODO 1.21: remove legacy tags
    this.tag(REFLECTING_BLACKLIST).add(TagEntry.optionalTag(commonResource(REFLECTING_BLACKLIST.location().getPath())));
    this.tag(REFLECTING_PRESERVE_OWNER).add(EntityTypeIds.FISHING_BOBBER, TinkerTools.fishingHook.getKey())
      .add(TagEntry.optionalTag(commonResource(REFLECTING_PRESERVE_OWNER.location().getPath())));
  }

  @Override
  public String getName() {
    return "Tinkers Construct Entity Type TinkerTags";
  }
}
