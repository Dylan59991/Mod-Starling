package fr.starling.mixin;

import net.minecraft.client.gui.screens.ConnectScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ConnectScreen.class, remap = false)
abstract class LocalConnection {
  // Includes direct connections launched without the multiplayer screen.
  @Inject(
      method = {"startConnecting", "m_278792_"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private static void starling$noRemote(CallbackInfo result) {
    result.cancel();
  }
}
