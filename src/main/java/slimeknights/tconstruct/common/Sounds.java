package slimeknights.tconstruct.common;

import net.minecraft.resources.ResourceKey;
import lombok.Getter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** All sounds registered by Tinkers, should be used instead of vanilla events when subtitles need to be distinguished */
@net.neoforged.fml.common.EventBusSubscriber(modid = TConstruct.MOD_ID)
public enum Sounds {
  // blocks
  SAW("little_saw"),
  ITEM_FRAME_CLICK,
  CASTING_COOLS,
  CASTING_CLICKS,

  // earth crystals
  EARTH_CRYSTAL_CHIME("block.earth_crystal.chime"),
  SKY_CRYSTAL_CHIME("block.sky_crystal.chime"),
  ICHOR_CRYSTAL_CHIME("block.ichor_crystal.chime"),
  ENDER_CRYSTAL_CHIME("block.ender_crystal.chime"),

  // tools
  SLIME_SLING,
  SLIME_SLING_TELEPORT("slime_sling.teleport"),
  THROWBALL_THROW("throw.throwball"),
  SHURIKEN_THROW("throw.shuriken"),
  LONGBOW_CHARGE("longbow.charge"),
  CRYSTALSHOT,
  BONK,
  SPIT,
  TOY_SQUEAK,

  // modifiers
  NECROTIC_HEAL,
  ENDERPORTING,
  EXTRA_JUMP,

  // entity
  SLIME_TELEPORT,
  SLIMY_BOUNCE("slimy_bounce"),

  // equip sounds
  EQUIP_SLIME("equip.slime"),
  EQUIP_TRAVELERS("equip.travelers"),
  EQUIP_PLATE("equip.plate"),

  // unused
  CROSSBOW_RELOAD,
  STONE_HIT,
  WOOD_HIT,
  CHARGED,
  DISCHARGE;

  @Getter
  private final SoundEvent sound;

  public SoundEvent getSound() {
    return sound;
  }

  public static final ResourceKey<BlockSoundSet> EARTH_CRYSTAL = crystalSound("earth_crystal");
  public static final Map<BudSize,ResourceKey<BlockSoundSet>> EARTH_CRYSTAL_CLUSTER = clusterSounds("earth_crystal");
  public static final ResourceKey<BlockSoundSet> SKY_CRYSTAL = crystalSound("sky_crystal");
  public static final Map<BudSize,ResourceKey<BlockSoundSet>> SKY_CRYSTAL_CLUSTER = clusterSounds("sky_crystal");
  public static final ResourceKey<BlockSoundSet> ICHOR_CRYSTAL = crystalSound("ichor_crystal");
  public static final Map<BudSize,ResourceKey<BlockSoundSet>> ICHOR_CRYSTAL_CLUSTER = clusterSounds("ichor_crystal");
  public static final ResourceKey<BlockSoundSet> ENDER_CRYSTAL = crystalSound("ender_crystal");
  public static final Map<BudSize,ResourceKey<BlockSoundSet>> ENDER_CRYSTAL_CLUSTER = clusterSounds("ender_crystal");

  /** Creates a new event */
  private static SoundEvent createEvent(String name) {
    return SoundEvent.createVariableRangeEvent(TConstruct.getResource(name));
  }

  Sounds(String name) {
    sound = createEvent(name);
  }

  Sounds() {
    sound = createEvent(name().toLowerCase(Locale.US));
  }

  @SubscribeEvent
  public static void registerSounds(RegisterEvent event) {
    if (event.getRegistryKey() == Registries.SOUND_EVENT) {
      for (Sounds sound : values()) {
        Registry.register(BuiltInRegistries.SOUND_EVENT, sound.sound.location(), sound.getSound());
      }
    }
  }

  private static ResourceKey<BlockSoundSet> crystalSound(String name) {
    return ResourceKey.create(Registries.BLOCK_SOUND_SET, TConstruct.getResource(name));
  }

  private static Map<BudSize,ResourceKey<BlockSoundSet>> clusterSounds(String name) {
    Map<BudSize,ResourceKey<BlockSoundSet>> map = new EnumMap<>(BudSize.class);
    for (BudSize size : BudSize.values()) {
      map.put(size, crystalSound(name + "_" + size.getName()));
    }
    return map;
  }
}
