package fr.starling.mixin;

import com.mojang.datafixers.util.Pair;
import fr.starling.CraftMastery;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RecipeManager.class, remap = false)
abstract class MachineRecipe {
  @Inject(
      method = {
        "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
        "m_44015_"
      },
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private void starling$ordinary(
      RecipeType<?> type,
      Container in,
      Level level,
      CallbackInfoReturnable<Optional<Recipe<?>>> ci) {
    var v = ci.getReturnValue();
    if (v.isPresent() && CraftMastery.denyAuto(v.get(), in)) ci.setReturnValue(Optional.empty());
  }

  @Inject(
      method = {
        "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
        "m_220248_"
      },
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private void starling$cached(
      RecipeType<?> type,
      Container in,
      Level level,
      ResourceLocation id,
      CallbackInfoReturnable<Optional<Pair<ResourceLocation, Recipe<?>>>> ci) {
    var v = ci.getReturnValue();
    if (v.isPresent() && CraftMastery.denyAuto(v.get().getSecond(), in))
      ci.setReturnValue(Optional.empty());
  }
}
