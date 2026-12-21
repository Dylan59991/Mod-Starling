package fr.starling.mixin;

import fr.starling.CraftMastery;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity",
    remap = false)
abstract class MachineTick {
  @Shadow(
      aliases = {"f_156428_"},
      remap = false)
  @Final
  private BlockEntity blockEntity;

  @Inject(
      method = {"tick", "m_142224_"},
      at = @At("HEAD"),
      remap = false)
  private void starling$begin(CallbackInfo ci) {
    CraftMastery.enterMachine(blockEntity);
  }

  @Inject(
      method = {"tick", "m_142224_"},
      at = @At("RETURN"),
      remap = false)
  private void starling$end(CallbackInfo ci) {
    CraftMastery.leaveMachine();
  }
}
