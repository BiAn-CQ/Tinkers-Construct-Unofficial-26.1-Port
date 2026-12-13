package slimeknights.tconstruct.plugin.jei.modifiers;

import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Renders the modifier as a title. */
public record ModifierIngredientRenderer(int width, int height) implements IIngredientRenderer<ModifierEntry> {
  @Override
  public int getWidth() {
    return width;
  }

  @Override
  public int getHeight() {
    return height;
  }

  @Override
  public void render(GuiGraphicsExtractor graphics, ModifierEntry ingredient) {
    render(graphics, ingredient, 0, 0);
  }

  @Override
  public void render(GuiGraphicsExtractor graphics, @Nullable ModifierEntry entry, int posX, int posY) {
    if (entry != null) {
      Component name = entry.getDisplayName();
      Font fontRenderer = getFontRenderer(Minecraft.getInstance(), entry);
      int x = (width - fontRenderer.width(name)) / 2;
      graphics.text(fontRenderer, name, posX + x, posY + 1, -1, true);
    }
  }

  @Override
  public List<Component> getTooltip(ModifierEntry entry, Item.TooltipContext context, @org.jetbrains.annotations.Nullable Player player, TooltipFlag flag) {
    List<Component> tooltip = entry.getModifier().getDescriptionList(entry.getLevel());
    if (flag.isAdvanced()) {
      tooltip = new ArrayList<>(tooltip);
      tooltip.add((Component.literal(entry.getId().toString())).withStyle(ChatFormatting.DARK_GRAY));
    }
    return tooltip;
  }
}
