package slimeknights.tconstruct.gadgets.entity;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.MapCodec;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.gadgets.entity.FancyArmorStandEntity.StandType;


/** Dispenser behavior for fancy armor stand. Based on vanilla armor stand dispenser behavior */
@RequiredArgsConstructor
public class DispenseFancyArmorStand implements DispenseBehavior {
  public static final MapCodec<DispenseFancyArmorStand> CODEC = StringRepresentable.fromEnum(StandType::values)
    .fieldOf("stand").xmap(DispenseFancyArmorStand::new, behavior -> behavior.type);

  @Override
  public MapCodec<DispenseFancyArmorStand> codec() {
    return CODEC;
  }

  private final StandType type;

  @Override
  public DispenseResult execute(BlockSource source, ItemStack stack) {
    Direction direction = source.state().getValue(DispenserBlock.FACING);
    BlockPos blockpos = source.pos().relative(direction);
    ServerLevel server = source.level();
    PostSpawnProcessor<FancyArmorStandEntity> consumer = EntityType.appendDefaultStackConfig(stand -> stand.setYRot(direction.toYRot()), server, stack, null);
    FancyArmorStandEntity stand = TinkerGadgets.armorStandEntity.get().spawn(server, consumer, blockpos, EntitySpawnReason.DISPENSER, false, false);
    if (stand != null) {
      stack.shrink(1);
      type.onPlace(stand);
      return DispenseResult.success(stack);
    }
    return DispenseResult.failure();
  }
}
