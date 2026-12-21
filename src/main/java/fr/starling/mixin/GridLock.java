package fr.starling.mixin;

import fr.starling.CraftMastery;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CraftingMenu.class, remap = false)
abstract class GridLock {
  @Inject(
      method = {"slotChangedCraftingGrid", "m_150546_"},
      at = @At("TAIL"),
      remap = false)
  private static void starling$filter(
      AbstractContainerMenu menu,
      Level level,
      Player player,
      CraftingContainer grid,
      ResultContainer out,
      CallbackInfo ci) {
    if (player instanceof ServerPlayer p && CraftMastery.denyRecipe(p, grid, out)) {
      out.setItem(0, ItemStack.EMPTY);
      menu.setRemoteSlot(0, ItemStack.EMPTY);
      p.connection.send(
          new ClientboundContainerSetSlotPacket(
              menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
    }
  }
}
