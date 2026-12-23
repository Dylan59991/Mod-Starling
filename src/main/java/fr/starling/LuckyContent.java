package fr.starling;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling")
public class LuckyContent {
  static final String[] items = {
    "craft_scroll",
    "scroll_easy",
    "scroll_normal",
    "scroll_hard",
    "luck_fragment",
    "luck_elixir",
    "luck_charm",
    "sea_shell"
  };

  static ItemStack stack(String name) {
    return new ItemStack(Starling.items.get(name).get());
  }

  static ItemStack block(int n) {
    return stack("lucky_" + n);
  }

  static void register() {
    for (int i = 0; i < 20; i++) {
      final int k = i;
      String id = "lucky_" + i;
      var ro =
          Starling.BLOCKS.register(
              id,
              () ->
                  new Block(
                      BlockBehaviour.Properties.copy(Blocks.GOLD_BLOCK)
                          .strength(1.3f, 4)
                          .noOcclusion()
                          .lightLevel(s -> 4 + k % 9)) {
                    public void animateTick(
                        BlockState s, Level level, BlockPos pos, RandomSource random) {
                      if (random.nextInt(3) == 0)
                        level.addParticle(
                            new DustParticleOptions(
                                new org.joml.Vector3f(
                                    (k * 7 % 19 + 1) / 20f,
                                    (k * 11 % 21 + 1) / 22f,
                                    (k * 5 % 23 + 1) / 24f),
                                1.1f),
                            pos.getX() + random.nextDouble(),
                            pos.getY() + 1.1,
                            pos.getZ() + random.nextDouble(),
                            0,
                            .01,
                            0);
                    }

                    public InteractionResult use(
                        BlockState state,
                        Level l,
                        BlockPos pos,
                        Player p,
                        InteractionHand hand,
                        net.minecraft.world.phys.BlockHitResult h) {
                      if (p.isShiftKeyDown()) return InteractionResult.PASS;
                      if (p instanceof ServerPlayer sp)
                        sp.sendSystemMessage(
                            Component.literal(
                                "§6Récupère le bloc en le minant puis ouvre /lucky."));
                      return InteractionResult.sidedSuccess(l.isClientSide);
                    }
                  });
      Starling.items.put(
          id,
          Starling.ITEMS.register(
              id,
              () ->
                  new BlockItem(ro.get(), new Item.Properties()) {
                    public InteractionResultHolder<ItemStack> use(
                        Level l, Player p, InteractionHand h) {
                      if (p instanceof ServerPlayer sp)
                        Physical.deposit(sp, p.getItemInHand(h), k, 2);
                      return InteractionResultHolder.sidedSuccess(
                          p.getItemInHand(h), l.isClientSide);
                    }

                    public InteractionResult useOn(
                        net.minecraft.world.item.context.UseOnContext ctx) {
                      if (ctx.getPlayer() == null || ctx.getPlayer().isShiftKeyDown())
                        return super.useOn(ctx);
                      if (ctx.getPlayer() instanceof ServerPlayer sp)
                        Physical.deposit(sp, ctx.getItemInHand(), k, 2);
                      return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
                    }

                    public void appendHoverText(
                        ItemStack s, Level l, List<Component> lines, TooltipFlag f) {
                      lines.add(Component.literal("§6Clic droit • Stocker dans /lucky"));
                      lines.add(Component.literal("§7Accroupi • Placer le bloc"));
                    }
                  }));
    }
    for (int i = 0; i < items.length; i++) {
      final int k = i;
      String name = items[i];
      Starling.items.put(
          name,
          Starling.ITEMS.register(
              name,
              () ->
                  new Item(new Item.Properties().rarity(Rarity.RARE)) {
                    public void appendHoverText(
                        ItemStack s, Level l, List<Component> lines, TooltipFlag f) {
                      lines.add(
                          Component.literal(
                              "§e"
                                  + new String[] {
                                        "60 % facile • 30 % normal • 10 % difficile",
                                        "Recette facile",
                                        "Recette normale",
                                        "Recette difficile",
                                        "Fusion dans /lucky",
                                        "Chance +20 • 15 min",
                                        "Main secondaire • Chance +10",
                                        "Clic droit • 4 coquillages contre un plan marin"
                                      }
                                      [k]));
                      if (k < 4)
                        lines.add(
                            Component.literal("§dClic droit • Apprendre un craft accessible"));
                    }

                    public InteractionResultHolder<ItemStack> use(
                        Level l, Player p, InteractionHand h) {
                      ItemStack s = p.getItemInHand(h);
                      if (k == 4 || k == 6) return InteractionResultHolder.pass(s);
                      if (p instanceof ServerPlayer sp && !sp.isSpectator()) {
                        if (k >= 4 && CraftMastery.locked(sp, s))
                          return InteractionResultHolder.fail(s);
                        boolean spent = false;
                        if (k < 4) spent = scroll(sp, k);
                        if (k == 5) {
                          var d = Lucky.data(new Economy(sp, "market"));
                          d.putLong(
                              "boost",
                              Math.max(System.currentTimeMillis(), d.getLong("boost")) + 900000);
                          sp.sendSystemMessage(Component.literal("§aChance +20 • 15 minutes"));
                          spent = true;
                        }
                        if (k == 7) {
                          if (s.getCount() < 4)
                            sp.sendSystemMessage(Component.literal("4 coquillages nécessaires"));
                          else {
                            var e = new Economy(sp, "market");
                            Lucky.mail(e, new ItemStack(Items.PRISMARINE, 32));
                            Lucky.mail(e, stack("scroll_easy"));
                            s.shrink(4);
                            Lucky.collect(e);
                            sp.sendSystemMessage(
                                Component.literal(
                                    "§bPlan marin • 32 prismarines et un parchemin facile"));
                          }
                        }
                        if (spent) s.shrink(1);
                        sp.getCooldowns().addCooldown(this, 12);
                      }
                      return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
                    }
                  }));
    }
  }

  static boolean scroll(ServerPlayer p, int kind) {
    CraftMastery.catalog(p);
    var known = Economy.child(Economy.child(new Economy(p, "market").user, "mastery"), "known");
    var ready = CraftMastery.learned(CraftMastery.nodes, known);
    var choices = new CraftMastery.Node[3];
    int[] n = new int[3];
    for (var a : CraftMastery.nodes.values()) {
      if (!known.getBoolean(a.id)
          && (kind == a.tier + 1 || a.prerequisites(CraftMastery.nodes, ready))
          && p.getRandom().nextInt(++n[a.tier]) == 0) choices[a.tier] = a;
    }
    int total = 0;
    CraftMastery.Node chosen = null;
    for (int i = 0; i < 3; i++)
      if (choices[i] != null && (kind == 0 || kind == i + 1)) {
        int weight = new int[] {60, 30, 10}[i];
        if (p.getRandom().nextInt(total += weight) < weight) chosen = choices[i];
      }
    if (chosen == null) {
      p.sendSystemMessage(Component.literal("§eAucune recette éligible • parchemin conservé"));
      return false;
    }
    known.putBoolean(chosen.id, true);
    known.putBoolean("scroll/" + chosen.id, true);
    CraftMastery.syncTracker(p);
    var packet = new CompoundTag();
    packet.putString("scroll", chosen.id);
    packet.putInt("tier", chosen.tier);
    Network.view(p, packet);
    p.serverLevel()
        .sendParticles(
            ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 36, .5, .75, .5, .06);
    return true;
  }

  static boolean pet(ServerPlayer p, int species) {
    for (var a : Pets.state(p).team) if (a.getInt("n") == species) return true;
    return false;
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void inspect(PlayerInteractEvent.RightClickBlock e) {
    if (!(e.getEntity() instanceof ServerPlayer p)
        || !p.isShiftKeyDown()
        || e.getHand() != InteractionHand.MAIN_HAND
        || !pet(p, 115)) return;
    var be = p.level().getBlockEntity(e.getPos());
    if (be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest
        && chest.canOpen(p)
        && p.serverLevel().mayInteract(p, e.getPos())) {
      var s = Pets.state(p);
      var mem = Economy.child(s.d, "archive");
      for (int i = 0; i < chest.getContainerSize(); i++)
        if (!chest.getItem(i).isEmpty())
          mem.putString(
              CraftMastery.key(chest.getItem(i).getItem()),
              p.level().dimension().location() + " • " + e.getPos().toShortString());
      s.store.setDirty();
      p.displayClientMessage(Component.literal("§dCorbeau • coffre mémorisé"), true);
    }
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount % 100 != 0
        || !Pass.valid(p)) return;
    var s = Pets.state(p);
    if (pet(p, 116)
        && p.isInWater()
        && p.level().getBiome(p.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_OCEAN)) {
      String k = p.level().dimension().location() + "_" + p.chunkPosition().toLong();
      var sea = Economy.child(s.d, "ocean");
      if (!sea.contains(k)) {
        sea.putBoolean(k, true);
        s.store.setDirty();
        var eco = new Economy(p, "market");
        Lucky.mail(eco, stack("sea_shell"));
        Lucky.collect(eco);
        p.displayClientMessage(Component.literal("§bLoutre • coquillage nacré"), true);
      }
    }
    if (pet(p, 117))
      for (BlockPos pos :
          BlockPos.betweenClosed(
              p.blockPosition().offset(-4, -2, -4), p.blockPosition().offset(4, 2, 4))) {
        if (p.level().hasChunkAt(pos)
            && p.level().getBlockEntity(pos)
                instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity oven
            && !oven.getItem(0).isEmpty()
            && oven.getItem(1).isEmpty()
            && !oven.getBlockState().getValue(AbstractFurnaceBlock.LIT)) {
          p.displayClientMessage(
              Component.literal("§6Scarabée • four sans combustible  " + pos.toShortString()),
              true);
          break;
        }
      }
  }
}
