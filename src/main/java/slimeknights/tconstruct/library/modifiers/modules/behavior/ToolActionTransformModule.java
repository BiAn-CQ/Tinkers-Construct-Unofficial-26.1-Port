package slimeknights.tconstruct.library.modifiers.modules.behavior;

import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.component.BlockTransformers;
import net.neoforged.neoforge.common.DataMapHooks;
import javax.annotation.Nullable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.BooleanLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolActionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.special.BlockTransformModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition.ConditionalModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModuleBuilder;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.utils.Util;

import java.util.List;

/**
 * Module which transforms a block using a tool action
 */
public record ToolActionTransformModule(ItemAbility action, SoundEvent sound, boolean requireGround, int eventId, ModifierCondition<IToolStackView> condition) implements BlockTransformModule, ToolActionModifierHook, ConditionalModule<IToolStackView> {
  private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<ToolActionTransformModule>defaultHooks(ModifierHooks.BLOCK_INTERACT, ModifierHooks.TOOL_ACTION, ModifierHooks.AOE_HIGHLIGHT);
  public static final RecordLoadable<ToolActionTransformModule> LOADER = RecordLoadable.create(
    Loadables.TOOL_ACTION.requiredField("tool_action", ToolActionTransformModule::action),
    Loadables.SOUND_EVENT.requiredField("sound", ToolActionTransformModule::sound),
    BooleanLoadable.INSTANCE.requiredField("require_ground", ToolActionTransformModule::requireGround),
    IntLoadable.FROM_MINUS_ONE.defaultField("event_id", -1, ToolActionTransformModule::eventId),
    ModifierCondition.TOOL_FIELD,
    ToolActionTransformModule::new);

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    return DEFAULT_HOOKS;
  }

  @Override
  public boolean canPerformAction(IToolStackView tool, ModifierEntry modifier, ItemAbility toolAction) {
    return condition.matches(tool, modifier) && this.action == toolAction;
  }

  @Override
  public boolean shouldHighlight(IToolStackView tool, ModifierEntry modifier, UseOnContext context, BlockPos offset, BlockState state) {
    return condition.matches(tool, modifier) && transformedState(state, Util.offset(context, offset), action, sound, true) != null;
  }

  @Override
  public boolean transform(IToolStackView tool, UseOnContext context, BlockState original, boolean playSound) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockPos above = pos.above();

    // hoes and shovels: air or plants above
    if (requireGround) {
      // TODO: more planty checks?
      BlockState state = level.getBlockState(above);
      if (!state.canBeReplaced()) {
        return false;
      }
    }

    // normal action transform
    Player player = context.getPlayer();
    BlockState transformed = transformedState(original, context, action, sound, false);
    if (transformed != null) {
      if (playSound) {
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (eventId != -1) {
          level.levelEvent(player, eventId, pos, 0);
        }
      }
      if (!level.isClientSide()) {
        level.setBlock(pos, transformed, Block.UPDATE_ALL_IMMEDIATE);
        if (requireGround) {
          level.destroyBlock(above, true);
        }
        BlockTransformModifierHook.afterTransformBlock(tool, context, original, pos, action);
      }
      return true;
    }
    return false;
  }

  /** Resolves legacy mod hooks and native data-driven tool transformations. */
  @Nullable
  public static BlockState transformedState(BlockState original, UseOnContext context, ItemAbility action, SoundEvent sound, boolean simulate) {
    BlockState custom = original.getToolModifiedState(context, action, simulate);
    if (custom != null) {
      return custom;
    }
    ResourceKey<BlockTransformer> key = switch (action.name()) {
      case "axe_strip", "axe_scrape", "axe_wax_off" -> BlockTransformers.AXE;
      case "shovel_flatten" -> BlockTransformers.SHOVEL;
      case "hoe_till" -> BlockTransformers.HOE;
      default -> null;
    };
    if (key == null) {
      return null;
    }
    Level level = context.getLevel();
    var transformer = level.registryAccess().lookup(Registries.BLOCK_TRANSFORMER)
      .flatMap(registry -> registry.get(key)).orElse(null);
    if (transformer == null) {
      return null;
    }
    var random = simulate ? RandomSource.create(context.getClickedPos().asLong()) : level.getRandom();
    for (var entry : DataMapHooks.appendDatamapTransformers(transformer, transformer.value().transforms())) {
      if (entry.sound().map(net.minecraft.core.Holder::value).orElse(null) == sound && !entry.disallowedFaces().contains(context.getClickedFace())) {
        BlockState transformed = entry.blockStateProvider().value().getOptionalState(level, random, context.getClickedPos());
        if (transformed != null) {
          return transformed;
        }
      }
    }
    return null;
  }

  @Override
  public RecordLoadable<ToolActionTransformModule> getLoader() {
    return LOADER;
  }


  /* Builder */

  public static Builder builder(ItemAbility action, SoundEvent sound) {
    return new Builder(action, sound);
  }

  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static class Builder extends ModuleBuilder.Stack<Builder> {
    private final ItemAbility action;
    private final SoundEvent sound;
    private boolean requireGround;
    /**
     * Event ID to play upon success
     * @see Level#levelEvent(int, BlockPos, int)
     * @see net.minecraft.world.level.block.LevelEvent
     */
    @Setter
    @Accessors(fluent = true)
    private int eventId = -1;

    /** Sets the module to require the block above to be empty */
    public Builder requireGround() {
      this.requireGround = true;
      return this;
    }

    /** Builds the module */
    public ToolActionTransformModule build() {
      return new ToolActionTransformModule(action, sound, requireGround, eventId, condition);
    }
  }
}
