package slimeknights.tconstruct.world;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.SkullBlock.Type;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.Supplier;

/** Enum representing all heads provided by Tinkers */
public enum TinkerHeadType implements Type, StringRepresentable {
  BLAZE(() -> EntityTypes.BLAZE),
  ENDERMAN(() -> EntityTypes.ENDERMAN),
  STRAY(() -> EntityTypes.STRAY),
  // zombies
  HUSK(() -> EntityTypes.HUSK),
  DROWNED(() -> EntityTypes.DROWNED),
  // spider
  SPIDER(() -> EntityTypes.SPIDER),
  CAVE_SPIDER(() -> EntityTypes.CAVE_SPIDER),
  // piglin
  PIGLIN_BRUTE(() -> EntityTypes.PIGLIN_BRUTE),
  ZOMBIFIED_PIGLIN(() -> EntityTypes.ZOMBIFIED_PIGLIN),
  // crafted
  VENOMBONE(() -> EntityTypes.SKELETON),
  BLAZING_BONE(() -> EntityTypes.WITHER_SKELETON),
  NECRONIUM(() -> EntityTypes.WITHER_SKELETON);

  /*
   * Minecraft 26.1 resolves the kind used by the native minecraft:head item
   * model through SkullBlock.Type.CODEC. NeoForge's CreateSkullModels event
   * registers the renderer, but deliberately does not add custom types to
   * the codec lookup table. Register these as soon as the enum is initialized
   * so item model parsing during the first resource reload can resolve them.
   */
  static {
    for (TinkerHeadType type : values()) {
      Type.TYPES.putIfAbsent(type.getSerializedName(), type);
    }
  }

  private final Supplier<EntityType<?>> type;

  TinkerHeadType(Supplier<EntityType<?>> type) {
    this.type = type;
  }

  /** Gets the associated entity type */
  public EntityType<?> getType() {
    return type.get();
  }

  @Override
  public String getSerializedName() {
    return this.name().toLowerCase(Locale.ROOT);
  }

  /** If true, this is a piglin head, so it uses the ears model */
  public boolean isPiglin() {
    return this == PIGLIN_BRUTE || this == ZOMBIFIED_PIGLIN;
  }

  /** If true, this belongs to a natural mob */
  public boolean isNatural() {
    return this != VENOMBONE && this != BLAZING_BONE && this != NECRONIUM;
  }

  /**
   * Gets the head type for the given entity type
   * @param type  Entity type
   * @return  Head type
   */
  @Nullable
  public static TinkerHeadType fromEntityType(EntityType<?> type) {
    for (TinkerHeadType headType : values()) {
      if (headType.isNatural() && headType.getType() == type) {
        return headType;
      }
    }
    return null;
  }
}
