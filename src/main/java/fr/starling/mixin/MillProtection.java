package fr.starling.mixin;

import fr.starling.MillSites;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Level.class, remap = false)
abstract class MillProtection {
  // Guard before drops, including destruction by mobs.
  @Inject(
      method = {"destroyBlock", "m_7740_"},
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void starling$preventDrops(
      BlockPos p, boolean drops, Entity entity, int depth, CallbackInfoReturnable<Boolean> result) {
    if ((Object) this instanceof ServerLevel w && MillSites.blocked(w, p))
      result.setReturnValue(false);
  }

  // Protect against fire, fluid and replacement while allowing e.g. opening a barrel.
  @Inject(
      method = {
        "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
        "m_6933_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z"
      },
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void starling$protect(
      BlockPos p, BlockState next, int flags, int depth, CallbackInfoReturnable<Boolean> result) {
    if ((Object) this instanceof ServerLevel w
        && MillSites.blocked(w, p)
        && !w.getBlockState(p).is(next.getBlock())) result.setReturnValue(false);
  }
}
