package fr.starling;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.item.ItemStack;

final class HybridSeeds {
  record Pair(int left, int right, int result) {
    boolean accepts(ItemStack a, ItemStack b) {
      return a.is(item(left).getItem()) && b.is(item(right).getItem());
    }

    String description() {
      return name(left) + " + " + name(right) + " → " + name(result);
    }
  }

  static final Pair[] crosses = {
    new Pair(5, 13, 18), new Pair(1, 11, 19), new Pair(16, 17, 20), new Pair(13, 14, 21)
  };

  static ItemStack item(int index) {
    return Syl.stack(SylFarm.product[index]);
  }

  static String name(int index) {
    return item(index).getHoverName().getString();
  }

  static String cross(ServerPlayer player, BlockPos pos) {
    var main = player.getMainHandItem();
    var off = player.getOffhandItem();
    for (var pair : crosses) {
      if (!pair.accepts(main, off) && !pair.accepts(off, main)) continue;
      if (player.getCooldowns().isOnCooldown(main.getItem())) return "Croisement en cours";
      player.getCooldowns().addCooldown(main.getItem(), 10);
      main.shrink(1);
      off.shrink(1);
      Crates.deliver(new Economy(player, "market"), item(pair.result).copyWithCount(2));
      var level = player.serverLevel();
      level.blockEvent(pos, level.getBlockState(pos).getBlock(), 1, 0);
      level.sendParticles(
          net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
          pos.getX() + .5,
          pos.getY() + 1,
          pos.getZ() + .5,
          20,
          .35,
          .3,
          .35,
          .02);
      level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 1.3f);
      return "Deux semences • " + name(pair.result);
    }
    var guide = new StringBuilder("Croisement • une récolte dans chaque main");
    for (var pair : crosses) guide.append("\n").append(pair.description());
    return guide.toString();
  }
}
