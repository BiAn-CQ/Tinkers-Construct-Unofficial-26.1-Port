package slimeknights.tconstruct.tables.menu;

import net.minecraft.util.Prediction;
import lombok.Getter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import slimeknights.tconstruct.library.tools.definition.ArmorSlotType;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.layout.LayoutSlot;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.block.entity.table.TinkerStationBlockEntity;
import slimeknights.tconstruct.tables.menu.slot.ArmorSlot;
import slimeknights.tconstruct.tables.menu.slot.LazyResultSlot;
import slimeknights.tconstruct.tables.menu.slot.TinkerStationSlot;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TinkerStationContainerMenu extends TabbedContainerMenu<TinkerStationBlockEntity> {
  @Getter
  private final List<Slot> inputSlots;
  private final LazyResultSlot resultSlot;

  /**
   * Standard constructor
   * @param id    Window ID
   * @param inv   Player inventory
   * @param tile  Relevant tile entity
   */
  @SuppressWarnings("deprecation")
  public TinkerStationContainerMenu(int id, Inventory inv, @Nullable TinkerStationBlockEntity tile) {
    super(TinkerTables.tinkerStationContainer.get(), id, inv, tile);

    // unfortunately, nothing works with no tile
    if (tile != null) {
      tile.setItemName("");
      // send the player the current recipe, as we only sync to open containers
      tile.syncRecipe(inv.player);

      inputSlots = new ArrayList<>();
      this.addSlot(new TinkerStationSlot(tile, TinkerStationBlockEntity.TINKER_SLOT, 0, 0));

      for (int index = 0; index < tile.getContainerSize() - 1; index++) {
        inputSlots.add(this.addSlot(new TinkerStationSlot(tile, index + TinkerStationBlockEntity.INPUT_SLOT, 0, 0)));
      }

      // add result slot, will fetch result cache
      this.addSlot(this.resultSlot = new LazyResultSlot(tile.getCraftingResult(), 114, 38));
      // set initial slot filters and activations
      setToolSelection(StationSlotLayoutLoader.getInstance().get(BuiltInRegistries.BLOCK.getKey(tile.getBlockState().getBlock())));
    }
    else {
      // requirement for final variable
      this.resultSlot = null;
      this.inputSlots = Collections.emptyList();
    }

    // add armor and offhand slots, for convenience
    for (ArmorSlotType slotType : slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial.ARMOR_TYPES) {
      this.addSlot(new ArmorSlot(inv, armorSlot(slotType), 152, 20 + slotType.ordinal() * 18));
    }
    this.addSlot(new Slot(inv, 40, 132, 74, Slot.Section.EQUIPMENT));

    this.addInventorySlots();
  }

  private static EquipmentSlot armorSlot(ArmorSlotType type) {
    return switch (type) {
      case BOOTS -> EquipmentSlot.FEET;
      case LEGGINGS -> EquipmentSlot.LEGS;
      case CHESTPLATE -> EquipmentSlot.CHEST;
      case HELMET -> EquipmentSlot.HEAD;
    };
  }

  /**
   * Factory constructor
   * @param id   Window ID
   * @param inv  Player inventory
   * @param buf  Buffer for fetching tile
   */
  public TinkerStationContainerMenu(int id, Inventory inv, FriendlyByteBuf buf) {
    this(id, inv, getTileEntityFromBuf(buf, TinkerStationBlockEntity.class));
  }

  @Override
  protected int getInventoryYOffset() {
    return 102;
  }

  @Override
  public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
    return slot != this.resultSlot && super.canTakeItemForPickAll(stack, slot);
  }

  /**
   * Updates the active slots from the screen
   * @param layout     New layout
   */
  public void setToolSelection(StationSlotLayout layout) {
    assert this.tile != null;
    int maxSize = tile.getContainerSize();
    for (int i = 0; i < maxSize; i++) {
      Slot slot = this.slots.get(i);
      if (slot instanceof TinkerStationSlot slotToolPart) {
        // activate or deactivate the slots, sets the filters
        LayoutSlot layoutSlot = layout.getSlot(i);
        if (layoutSlot.isHidden()) {
          slotToolPart.deactivate();
        }
        else {
          slotToolPart.activate(layoutSlot);
        }
      }
    }
  }

  /** Checks the same slots and stack limits used by the quick-move merge. */
  private boolean hasResultSpace(ItemStack result, int start, int end) {
    for (int index = start; index < end; index++) {
      Slot target = this.slots.get(index);
      if (!this.canTakeItemForPickAll(result, target)) {
        continue;
      }
      int limit = Math.min(result.getMaxStackSize(), target.getMaxStackSize(result));
      ItemStack present = target.getItem();
      if (present.isEmpty()) {
        if (limit > 0 && target.mayPlace(result)) {
          return true;
        }
      } else if (result.isStackable() && present.getCount() < limit && ItemStack.isSameItemSameComponents(result, present)) {
        return true;
      }
    }
    return false;
  }

  private boolean hasResultSpace(ItemStack result) {
    if (this.playerInventoryStart > 0 && hasResultSpace(result, this.playerInventoryStart, this.slots.size())) {
      return true;
    }
    for (var container : this.subContainers) {
      var range = this.subContainerSlotRanges.get(container);
      if (hasResultSpace(result, range.getLeft(), range.getRight())) {
        return true;
      }
    }
    return false;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = this.slots.get(index);
    if (slot != resultSlot) {
      return super.quickMoveStack(player, index);
    }
    if (tile == null || !slot.hasItem() || !hasResultSpace(slot.getItem())) {
      return ItemStack.EMPTY;
    }

    ItemStack original = slot.getItem().copy();
    ItemStack result = original.copy();
    // Crafting events may modify the result before it enters an inventory.
    tile.onCraft(player, result, result.getCount());
    this.refillAnyContainer(result, this.subContainers);
    this.moveToPlayerInventory(result);
    this.moveToAnyContainer(result, this.subContainers);
    if (!result.isEmpty()) {
      player.drop(result, false, Prediction.SERVER_ONLY);
    }
    tile.getCraftingResult().clearContent();
    return original;
  }
}
