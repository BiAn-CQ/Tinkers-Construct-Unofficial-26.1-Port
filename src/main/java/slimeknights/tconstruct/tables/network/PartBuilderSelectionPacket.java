package slimeknights.tconstruct.tables.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import slimeknights.mantle.network.packet.IThreadsafePacket;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.tables.menu.PartBuilderContainerMenu;

/** Selects a pattern by ID because the visible recipe list changes with the input. */
public record PartBuilderSelectionPacket(int containerId, Pattern pattern) implements IThreadsafePacket {
  public PartBuilderSelectionPacket(FriendlyByteBuf buffer) {
    this(buffer.readVarInt(), new Pattern(buffer.readIdentifier()));
  }

  @Override
  public void encode(FriendlyByteBuf buffer) {
    buffer.writeVarInt(containerId);
    buffer.writeIdentifier(pattern.location());
  }

  @Override
  public void handleThreadsafe(IPayloadContext context) {
    if (context.player() instanceof ServerPlayer player
      && !player.isSpectator()
      && player.containerMenu instanceof PartBuilderContainerMenu menu
      && menu.containerId == containerId
      && menu.stillValid(player)
      && menu.getTile() != null) {
      var tile = menu.getTile();
      tile.selectRecipe(pattern);
      if (tile.getSelectedIndex() < 0) {
        menu.broadcastFullState();
      } else {
        menu.broadcastChanges();
      }
    }
  }
}
