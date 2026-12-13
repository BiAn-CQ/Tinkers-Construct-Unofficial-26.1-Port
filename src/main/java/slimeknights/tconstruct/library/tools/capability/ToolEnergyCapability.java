package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.build.ModifierTraitModule;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider.IToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.CapacityStat;
import slimeknights.tconstruct.library.tools.stat.ToolStatId;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.function.Supplier;

/** Standard implementation of energy capability on a tool. Not currently used in the mod directly, but should help addons have more unity. */
public final class ToolEnergyCapability implements EnergyHandler {
  /** Format string to display energy amounts, used internally by the stat */
  public static final String ENERGY_FORMAT = TConstruct.makeDescriptionId("tool_stat", "energy");
  /** Stat marking the max capacity */
  public static final CapacityStat MAX_STAT = new CapacityStat(new ToolStatId(TConstruct.MOD_ID, "max_energy"), 0xa00000, ENERGY_FORMAT);
  /** Persistent data key for fetching the current energy */
  public static final Identifier ENERGY_KEY = TConstruct.getResource("energy");
  /** Include this module in a modifier adding energy capacity or functionality to ensure capacity changes are properly cleaned up */
  public static final ModifierModule ENERGY_HANDLER = new ModifierTraitModule(TinkerModifiers.energyHandler.getId(), 1, true);

  private final Supplier<? extends IToolStackView> tool;
  private final EnergyJournal journal = new EnergyJournal();

  public ToolEnergyCapability(Supplier<? extends IToolStackView> tool) {
    this.tool = tool;
  }

  /** Gets the energy capacity for the given tool */
  public static int getMaxEnergy(IToolStackView tool) {
    return tool.getStats().getIntOr(MAX_STAT, 0);
  }

  /** Gets the current energy on a tool */
  public static int getEnergy(IToolStackView tool) {
    return tool.getPersistentData().getIntOr(ENERGY_KEY, 0);
  }

  /** Internal method to set energy, skips a capacity check */
  private static void setEnergyRaw(IToolStackView tool, int energy) {
    if (energy == 0) {
      tool.getPersistentData().remove(ENERGY_KEY);
    } else {
      tool.getPersistentData().putInt(ENERGY_KEY, energy);
    }
  }

  /** Sets the energy on the tool */
  public static void setEnergy(IToolStackView tool, int energy) {
    setEnergyRaw(tool, Math.clamp(energy, 0, getMaxEnergy(tool)));
  }

  /** Adds the given amount of energy to the tool. Can use negative to subtract energy. */
  public static void addEnergy(IToolStackView tool, int energy) {
    if (energy != 0) {
      setEnergy(tool, getEnergy(tool) + energy);
    }
  }

  /** Ensures the tool's energy is within the cap. Generally not necessary to call this directly as it's called by {@link #ENERGY_HANDLER} on tool change. */
  public static void checkEnergy(IToolStackView tool) {
    int energy = ToolEnergyCapability.getEnergy(tool);
    if (energy < 0) {
      ToolEnergyCapability.setEnergyRaw(tool, 0);
    } else {
      int capacity = ToolEnergyCapability.getMaxEnergy(tool);
      if (energy > capacity) {
        ToolEnergyCapability.setEnergyRaw(tool, capacity);
      }
    }
  }

  @Override
  public long getAmountAsLong() {
    return getEnergy(tool.get());
  }

  @Override
  public long getCapacityAsLong() {
    return getMaxEnergy(tool.get());
  }

  @Override
  public int insert(int maxReceive, TransactionContext transaction) {
    TransferPreconditions.checkNonNegative(maxReceive);
    if (maxReceive == 0) {
      return 0;
    }
    IToolStackView tool = this.tool.get();
    int current = getEnergy(tool);
    int filled = Math.min(getMaxEnergy(tool) - current, maxReceive);
    if (filled > 0) {
      journal.updateSnapshots(transaction);
      setEnergyRaw(tool, current + filled);
    }
    return filled;
  }

  @Override
  public int extract(int maxExtract, TransactionContext transaction) {
    TransferPreconditions.checkNonNegative(maxExtract);
    if (maxExtract == 0) {
      return 0;
    }
    IToolStackView tool = this.tool.get();
    int current = getEnergy(tool);
    if (current <= 0) {
      return 0;
    }
    int drained = maxExtract;
    if (current < drained) {
      drained = current;
    }
    if (drained > 0) {
      journal.updateSnapshots(transaction);
      setEnergyRaw(tool, current - drained);
    }
    return drained;
  }

  private class EnergyJournal extends SnapshotJournal<Integer> {
    @Override
    protected Integer createSnapshot() {
      return getEnergy(tool.get());
    }

    @Override
    protected void revertToSnapshot(Integer snapshot) {
      setEnergyRaw(tool.get(), snapshot);
    }
  }

  /** Provider instance for the energy capability. */
  public static class Provider implements IToolCapabilityProvider {
    private final EnergyHandler energyCap;
    public Provider(Supplier<? extends IToolStackView> toolStack) {
      this.energyCap = new ToolEnergyCapability(toolStack);
    }

    @Override
    public <T,C> T getCapability(IToolStackView tool, ItemCapability<T,C> cap, C context) {
      if (cap == Capabilities.Energy.ITEM && tool.getStats().getIntOr(MAX_STAT, 0) > 0) {
        return cap.typeClass().cast(energyCap);
      }
      return null;
    }
  }
}
