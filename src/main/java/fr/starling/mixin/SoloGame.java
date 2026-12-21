package fr.starling.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Minecraft.class, remap = false)
abstract class SoloGame {
  @Inject(
      method = {"allowsMultiplayer", "m_91400_"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void starling$soloOnly(CallbackInfoReturnable<Boolean> result) {
    result.setReturnValue(false);
  }
}
