package fr.starling.mixin;

import fr.starling.CraftMastery;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DispenserBlockEntity.class, remap = false)
abstract class DispenserLock {
  @Inject(
      method = {"getRandomSlot", "m_222761_"},
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private void starling$block(RandomSource random, CallbackInfoReturnable<Integer> ci) {
    var be = (DispenserBlockEntity) (Object) this;
    int slot = ci.getReturnValue();
    if (slot >= 0 && CraftMastery.denyMachine(be, be.getItem(slot))) ci.setReturnValue(-1);
  }
}
