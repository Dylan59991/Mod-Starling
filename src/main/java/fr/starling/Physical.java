package fr.starling;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

final class Physical extends Item {
  final int index;

  Physical(int i) {
    super(new Properties());
    index = i;
  }

  static void register() {
    for (int i = 0; i < Crates.types.length; i++) {
      int k = i;
      String id = "crate_" + i;
      Starling.items.put(id, Starling.ITEMS.register(id, () -> new Physical(k)));
    }
  }

  public InteractionResultHolder<ItemStack> use(Level world, Player p, InteractionHand hand) {
    var stack = p.getItemInHand(hand);
    if (p instanceof ServerPlayer sp) deposit(sp, stack, index, 0);
    return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
  }

  static void deposit(ServerPlayer p, ItemStack stack, int i, int family) {
    if (p.isSpectator() || stack.isEmpty()) return;
    int q = stack.getCount();
    var e = new Economy(p, "market");
    switch (family) {
      case 0 -> Crates.key(e, i, q);
      case 1 -> Crates.egg(p, i, q);
      case 2 -> Pets.add(Lucky.data(e), "vault" + i, q);
      default -> throw new IllegalArgumentException();
    }
    p.displayClientMessage(
        Component.literal("§a+" + q + " • ")
            .append(stack.getHoverName())
            .append(" §7/" + new String[] {"crates", "familiers", "lucky"}[family]),
        true);
    stack.shrink(q);
    p.getInventory().setChanged();
  }

  static boolean transfer(ItemStack stack) {
    String k = CraftMastery.key(stack.getItem());
    return stack.getItem() instanceof Physical
        || k.equals("starling:windmill_crate")
        || k.matches("starling:lucky_[0-9]+")
        || k.startsWith("starling:") && Arrays.asList(Pets.ids).contains(k.substring(9));
  }
}
