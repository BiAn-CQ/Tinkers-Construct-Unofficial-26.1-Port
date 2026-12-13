package slimeknights.tconstruct.gadgets.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

/** Entity type based projectile shooting dispenser behavior */
@RequiredArgsConstructor
public class ShootProjectileDispenserBehavior implements DispenseBehavior {
  public static final MapCodec<ShootProjectileDispenserBehavior> CODEC = EntityType.CODEC.fieldOf("entity")
    .xmap(ShootProjectileDispenserBehavior::new, behavior -> behavior.entity);

  @Override
  public MapCodec<ShootProjectileDispenserBehavior> codec() {
    return CODEC;
  }

  private final EntityType<?> entity;
  private final float power;
  private final float inaccuracy;

  public ShootProjectileDispenserBehavior(EntityType<?> entity) {
    this(entity, 1.1f, 6.0f);
  }

  @Override
  public DispenseResult execute(BlockSource source, ItemStack stack) {
    Level level = source.level();
    Entity spawned = entity.create(level, EntitySpawnReason.DISPENSER);
    if (spawned instanceof ThrowableItemProjectile projectile) {
      Position position = DispenserBlock.getDispensePosition(source);
      Direction direction = source.state().getValue(DispenserBlock.FACING);
      projectile.setPos(position.x(), position.y(), position.z());
      projectile.setItem(stack);
      projectile.shoot(direction.getStepX(), ((float)direction.getStepY() + 0.1F), direction.getStepZ(), power, inaccuracy);
      level.addFreshEntity(projectile);
      stack.shrink(1);
      return DispenseResult.success(stack);
    }
    return DispenseResult.failure();
  }

  @Override
  public void playSuccessSound(BlockSource pSource) {
    pSource.level().playSound(null, pSource.pos(), SoundEvents.DISPENSER_LAUNCH.value(), SoundSource.BLOCKS, 1, 1.2f);
  }
}
