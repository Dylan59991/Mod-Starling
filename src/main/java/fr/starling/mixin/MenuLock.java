package fr.starling.mixin;

import fr.starling.CraftMastery;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractContainerMenu.class, remap = false)
abstract class MenuLock {
  @Inject(
      method = {"clicked", "m_150399_"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void starling$prevent(
      int index, int button, ClickType type, Player player, CallbackInfo ci) {
    if (player instanceof ServerPlayer p
        && CraftMastery.denyClick((AbstractContainerMenu) (Object) this, index, button, type, p))
      ci.cancel();
  }
}
