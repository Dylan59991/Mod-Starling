package fr.starling.mixin;

import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IntegratedServer.class, remap = false)
abstract class LocalWorld {
  // Both the LAN menu and /publish go through this method.
  @Inject(
      method = {"publishServer", "m_7386_"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void starling$localOnly(CallbackInfoReturnable<Boolean> result) {
    result.setReturnValue(false);
  }
}
