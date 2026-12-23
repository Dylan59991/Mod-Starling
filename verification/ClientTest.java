package fr.starling;

import java.io.File;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public class ClientTest {
  static int stage = 0, tick = 0, delay = 0;
  static final String WORLD = "Test" + System.currentTimeMillis();

  @SubscribeEvent
  public static void onTick(TickEvent.ClientTickEvent e) {
    Minecraft mc = Minecraft.getInstance();
    mc.getToasts().clear();
    ShopScreen.until = 0;
    if (e.phase != TickEvent.Phase.END || mc.getOverlay() != null || ++tick % 5 != 0) return;
    if (delay > 0) {
      delay--;
      return;
    }
    try {
      if (stage == 101) {
        stage = 102;
        mc.level.disconnect();
        var title = new TitleScreen();
        mc.clearLevel(title);
        mc.createWorldOpenFlows().loadLevel(title, WORLD);
        return;
      }
      if (stage == 102 && mc.player != null && mc.screen == null) {
        stage++;
        server(
            mc,
            p -> {
              try {
                var e2 = new Economy(p, "market");
                var d = Lucky.data(e2);
                var seal = d.getCompound("sealed");
                check(
                    "starling:mill_plan".equals(seal.getCompound("first").getString("mill")),
                    "saved mill bonus");
                check(Economy.list(Crates.bank(e2), "mail").size() == 1, "saved crate");
                int serial = seal.getInt("serial");
                Lucky.settle(e2, serial, false);
                Lucky.settle(e2, serial, false);
                for (int i = 0; i < 36; i++) p.getInventory().items.set(i, ItemStack.EMPTY);
                Lucky.collect(e2);
                Lucky.collect(e2);
                Crates.mail(e2);
                Crates.mail(e2);
                check(
                    Lucky.count(p, new ItemStack(Mill.item("mill_plan"))) == 1
                        && Lucky.count(p, new ItemStack(Mill.item("repair_kit"))) == 1,
                    "one award on reload");
                System.out.println("CHECK23 saved world, pending roll and crate delivered once OK");
              } catch (Throwable ex) {
                ex.printStackTrace();
              } finally {
                mc.execute(mc::stop);
              }
            });
        return;
      }
      if (stage == 0 && mc.screen instanceof TitleScreen) {
        check(!mc.allowsMultiplayer(), "solo only");
        stage++;
        mc.createWorldOpenFlows()
            .createFreshLevel(
                WORLD,
                new LevelSettings(
                    "Vérification",
                    GameType.SURVIVAL,
                    false,
                    Difficulty.NORMAL,
                    true,
                    new GameRules(),
                    WorldDataConfiguration.DEFAULT),
                new WorldOptions(9218L, false, false),
                a ->
                    a.registryOrThrow(Registries.WORLD_PRESET)
                        .getOrThrow(WorldPresets.FLAT)
                        .createWorldDimensions());
      } else if (stage == 1 && mc.player != null && mc.screen == null) {
        stage++;
        var srv = mc.getSingleplayerServer();
        srv.execute(
            () -> {
              var p = srv.getPlayerList().getPlayers().get(0);
              try {

                check(
                    !srv.publishServer(GameType.SURVIVAL, false, 0) && !srv.isPublished(),
                    "LAN blocked");
                check(
                    srv.getCommands().getDispatcher().getRoot().getChild("pay") == null,
                    "no payments");
                var eco = new Economy(p, "market");
                CraftMastery.catalog(p);
                var rules = LuckRules.get();
                rules.validate();
                check(Pets.roster.length == 123 && CompanionRenderer.boxes.length == 123, "pets");
                for (int t = 0; t < 20; t++)
                  for (int l = 0; l <= 100; l++) {
                    int[] prob = rules.odds(t, l, false);
                    check(
                        prob[0] >= 0
                            && prob[1] >= 0
                            && prob[2] >= 0
                            && java.util.Arrays.stream(prob).sum() == 10000,
                        "odds");
                    for (int g = 0; g < 3; g++)
                      check(rules.events[rules.pick(t, g, p.getRandom())].group() == g, "table");
                  }
                loot(eco);
                var known = Economy.child(Economy.child(eco.user, "mastery"), "known");
                var everything = new net.minecraft.nbt.CompoundTag();
                CraftMastery.nodes.keySet().forEach(k -> everything.putBoolean(k, true));
                check(
                    CraftMastery.learned(CraftMastery.nodes, everything).size()
                        == CraftMastery.nodes.size(),
                    "craft reachability");
                check(
                    CraftMastery.nodes.containsKey("starling:craft_scroll"), "scroll registration");
                System.out.println(
                    "CHECK23 all "
                        + CraftMastery.nodes.size()
                        + " crafts, 2020 odds, 6060 draws, 123 pets, config OK");
                var d = Lucky.data(eco);
                var slots = p.getInventory().items;
                long money = eco.user.getLong("money");
                Lucky.purchase(eco, 6, 64);
                check(money == eco.user.getLong("money"), "daily");
                eco.user.putLong("money", 0);
                Lucky.purchase(eco, 0, 1);
                check(Lucky.stock(eco, 0, true) == 100, "no charge");
                eco.user.putLong("money", 300000);
                for (int i = 0; i < 36; i++) slots.set(i, new ItemStack(Items.DIRT, 64));
                Lucky.purchase(eco, 0, 5);
                check(
                    eco.user.getLong("money") == 294000
                        && Lucky.stock(eco, 0, true) == 95
                        && Economy.list(d, "inbox").size() == 1,
                    "full");
                slots.set(1, ItemStack.EMPTY);
                check(Lucky.collect(eco) == 1 && Lucky.collect(eco) == 0, "claim pending once");
                d.putInt("level", 10);
                Lucky.fusion(eco, 0);
                check(Lucky.count(p, LuckyContent.block(0)) == 5, "fusion atomic");
                slots.set(2, LuckyContent.stack("luck_fragment").copyWithCount(2));
                Lucky.fusion(eco, 0);
                check(
                    Lucky.count(p, LuckyContent.block(0)) == 0
                        && Lucky.count(p, LuckyContent.block(1)) == 1,
                    "fusion");
                for (int i = 0; i < 36; i++) slots.set(i, ItemStack.EMPTY);
                System.out.println(
                    "CHECK23 no balance, limits, full inventory, pending queue, fusion OK");

                d.putInt("bad", 5);
                slots.set(1, LuckyContent.block(7).copyWithCount(12));
                Lucky.roll(eco, 7, 2);
                check(!d.contains("sealed"), "level requirement");
                Lucky.roll(eco, 7, 1);
                check(
                    d.contains("sealed") && d.getInt("opens") == 0 && d.getInt("bad") == 5,
                    "unclaimed draw");
                d.getCompound("sealed")
                    .getCompound("first")
                    .putString("mill", "starling:mill_plan");
                var frozen = d.getCompound("sealed").copy();
                check(
                    frozen.getCompound("first").getInt("effect") < 10
                        && frozen.getCompound("second").getInt("effect") < 10,
                    "pity");
                Lucky.roll(eco, 7, 1);
                check(
                    frozen.equals(d.getCompound("sealed"))
                        && Lucky.count(p, LuckyContent.block(7)) == 11,
                    "double roll");
                int serial = frozen.getInt("serial");
                Lucky.settle(new Economy(p, "market"), serial, false);
                check(
                    d.getInt("opens") == 1
                        && d.getInt("bad") == 0
                        && Economy.list(d, "log").getCompound(0).getInt("event")
                            == frozen.getCompound("first").getInt("index"),
                    "keep");
                Lucky.settle(eco, serial, true);
                check(d.getInt("opens") == 1 && !d.contains("sealed"), "already settled");
                check(
                    Lucky.count(p, new ItemStack(Mill.item("mill_plan"))) == 1,
                    "sealed mill item awarded once");
                d.putInt("level", 20);
                Lucky.roll(eco, 7, 10);
                for (int j = 0; j < 10; j++) {
                  var now = d.getCompound("sealed");
                  check(now.getInt("left") == 10 - j, "batch size");
                  int selected = now.getCompound(j % 2 == 0 ? "second" : "first").getInt("index");
                  Lucky.settle(eco, now.getInt("serial"), j % 2 == 0);
                  Lucky.settle(eco, now.getInt("serial"), false);
                  check(
                      d.getInt("opens") == j + 2
                          && Economy.list(d, "log").getCompound(0).getInt("event") == selected,
                      "batch draw");
                }
                check(
                    !d.contains("sealed")
                        && d.getInt("rerolls") == 5
                        && Lucky.count(p, LuckyContent.block(7)) == 1,
                    "batch settled");
                System.out.println(
                    "CHECK23 guaranteed, keep, retry, stale choice, 10 consecutive draws OK");
                for (int i = 0; i < 36; i++) slots.set(i, ItemStack.EMPTY);
                var pass = new Pass(eco);
                var sp = new SpecialPasses(pass);
                var progress = Economy.child(pass.state, "special");
                check(!pass.owns(11) && !pass.owns(10), "previous pass layout");
                eco.user.putLong("money", 100000);
                eco.action(new Network.Request(0, "buyPass", 10, 1, ""));
                eco.action(new Network.Request(0, "buyPass", 11, 1, ""));
                eco.action(new Network.Request(0, "buyPass", 11, 1, ""));
                check(
                    pass.owns(11) && pass.owns(10) && eco.user.getLong("money") == 50000,
                    "buy and charge once");
                progress.putInt("buildXP", 12450);
                pass.state.putInt("xp", 18200);
                check(
                    sp.claim(10, 10) == 1 && new SpecialPasses(new Pass(eco)).claim(10, 10) == 0,
                    "legacy claim");
                var origin = p.blockPosition().offset(3, 3, 3);
                var w = p.serverLevel();
                var blocks =
                    new net.minecraft.world.level.block.Block[] {
                      net.minecraft.world.level.block.Blocks.OAK_PLANKS,
                      net.minecraft.world.level.block.Blocks.OAK_STAIRS,
                      net.minecraft.world.level.block.Blocks.GLASS_PANE
                    };
                Restoration.place(pass, origin, blocks[0]);
                check(sp.xp(11) == 0, "outside village");
                var npc = net.minecraft.world.entity.EntityType.VILLAGER.create(w);
                npc.moveTo(p.getX() + 2, p.getY(), p.getZ());
                npc.setNoAi(true);
                w.addFreshEntity(npc);
                for (int j = 0; j < 20; j++) {
                  var pos = origin.offset(j % 5, 0, j / 5);
                  var block = blocks[j < 12 ? 0 : j < 16 ? 1 : 2];
                  w.setBlock(pos, block.defaultBlockState(), 2);
                  Restoration.place(pass, pos, block);
                  Restoration.place(pass, pos, block);
                  if (j == 0) check(sp.xp(11) == 100, "position one-time");
                  if (j == 8) w.removeBlock(origin, false);
                  if (j == 10) {
                    w.setBlock(origin, blocks[0].defaultBlockState(), 2);
                    Restoration.place(pass, origin, blocks[0]);
                  }
                }
                check(progress.getInt("repairs") == 1 && sp.xp(11) == 4000, "repair " + progress);
                check(sp.claim(11, 4) == 1 && sp.claim(11, 4) == 0, "restoration lot");
                for (int j = 0; j < 10; j++) {
                  var pos = origin.offset(j % 5, 0, 5 + j / 5);
                  w.setBlock(
                      pos,
                      net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(),
                      2);
                  Restoration.place(pass, pos, net.minecraft.world.level.block.Blocks.COBBLESTONE);
                }
                check(progress.getInt("phase0") == 10 && sp.xp(11) == 5000, "next task");
                for (int j = 1; j <= 100; j++)
                  check(!SpecialPasses.prize(11, j, 0).item().isEmpty(), "lot");
                check(
                    sp.xp(10) == 12450 && sp.xp(11) == 5000 && pass.xp() == 18200,
                    "independent tracks");
                System.out.println(
                    "CHECK23 restoration, village, material check, 100 levels, ownership, previous"
                        + " saves OK");
                progress.putInt("mining", 12600);
                progress.putInt("today", 2600);
                progress.putLong("mineDay", pass.day);
                pass.state.putBoolean("own8", true);
                pass.state.putBoolean("own9", true);
                pass.state.putBoolean("own1", true);
                sp.contribute(25300);
                sp.choose(0, 1);
                eco.user.putLong("money", 78500);
                slots.set(0, LuckyContent.block(3).copyWithCount(8));
                p.inventoryMenu.broadcastChanges();
                Network.open(p, "passrestaurateur");
              } catch (Throwable t) {
                t.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (mc.screen instanceof ShopScreen c) {
        switch (stage++) {
          case 2:
            tick = -10;
            break;
          case 6:
            check(c.page.equals("pass") && c.track == 11, "alias");
            save(mc, "rest23");
            c.go("passplan");
            break;
          case 8:
            save(mc, "plan23");
            c.go("passlist");
            break;
          case 10:
            save(mc, "list23");
            delay = 2;
            c.mouseClicked(c.ox + 759 * c.scale, c.oy + 114 * c.scale, 0);
            check(c.extraTracks, "list23 page 2");
            break;
          case 11:
            save(mc, "list23bis");
            c.selectTrack(10);
            break;
          case 12:
            save(mc, "builder23");
            c.selectTrack(8);
            break;
          case 14:
            save(mc, "miner23");
            c.selectTrack(7);
            c.first = 493;
            break;
          case 16:
            save(mc, "community23");
            c.selectTrack(9);
            c.first = 4;
            break;
          case 18:
            save(mc, "evo23");
            c.go("passrewards");
            break;
          case 20:
            save(mc, "lots23");
            delay = 2;
            c.mouseClicked(c.ox + 195 * c.scale, c.oy + 108 * c.scale, 0);
            check(c.extraTracks, "lots23 page 2");
            break;
          case 21:
            save(mc, "lots23bis");
            c.selectTrack(1);
            c.first = 89;
            delay = 2;
            break;
          case 22:
            check(
                c.lot(c.data.getCompound("pass"), 0, 95).main().is(Mill.item(MillTreasure.CRATE)),
                "mill pass preview");
            save(mc, "mill-pass");
            c.first = 14;
            delay = 2;
            break;
          case 23:
            save(mc, "classic23");
            c.go("licenses");
            break;
          case 24:
            save(mc, "shop23");
            delay = 2;
            c.mouseClicked(c.ox + 580 * c.scale, c.oy + 154 * c.scale, 0);
            check(c.extraTracks, "shop23 page 2");
            break;
          case 25:
            save(mc, "shop23bis");
            System.out.println("CHECK23 unified tracks UI and summary OK");
            server(
                mc,
                player -> {
                  var e2 = new Economy(player, "market");
                  var d2 = Lucky.data(e2);
                  d2.putInt("bad", 5);
                  Lucky.roll(e2, 3, 2);
                  d2.getCompound("sealed")
                      .getCompound("first")
                      .putString("mill", "starling:iron_gear");
                  Lucky.open(player, 3, 0);
                });
            break;
        }
        if (stage > 26) stage = 26;
      } else if (mc.screen instanceof LuckyScreen c && !c.waiting) {
        switch (stage++) {
          case 28:
            check(
                c.d.contains("sealed") && !c.d.getCompound("sealed").contains("second"),
                "hidden choice");
            save(mc, "seal23");
            c.risk = true;
            break;
          case 30:
            save(mc, "risk23");
            c.post("retry", c.d.getCompound("sealed").getInt("serial"), 1);
            break;
          case 33:
            check(c.d.getInt("opens") == 12, "retry posted");
            c.post("keep", c.d.getCompound("sealed").getInt("serial"), 1);
            break;
          case 36:
            check(
                !c.d.contains("sealed") && c.d.getInt("opens") == 13 && c.d.getInt("rerolls") == 6,
                "keep network");
            c.change(5);
            break;
          case 39:
            save(mc, "log23");
            System.out.println("CHECK23 sealed UI, network OK");
            server(mc, p -> Crates.open(p, "crates"));
            break;
        }
      } else if (stage < 100 && mc.screen instanceof CrateScreen c) {
        if (c.section == 0) {
          c.section = 1;
          c.filterKind = 4;
          c.t = 6;
          c.sel = c.available().indexOf(65);
          check(c.sel >= 0 && c.available().size() > 30, "crate items");
          c.page = c.sel / 24;
          delay = 3;
        } else {
          save(mc, "crate23");
          System.out.println("CHECK23 crate UI OK");
          stage = 100;
          server(
              mc,
              p -> {
                var e2 = new Economy(p, "market");
                var d = Lucky.data(e2);
                for (int i = 0; i < 36; i++)
                  p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
                Crates.grant(e2, 6, 65);
                d.putInt("bad", 5);
                var seal = Lucky.prepare(e2, 0, 1, 1);
                seal.getCompound("first").putString("mill", "starling:mill_plan");
                d.put("sealed", seal);
                mc.execute(() -> stage = 101);
              });
        }
      }
      if (tick > 4000) mc.stop();
    } catch (Throwable ex) {
      ex.printStackTrace();
      mc.stop();
    }
  }

  static void loot(Economy e) {
    var random = net.minecraft.util.RandomSource.create(246);
    var found = new java.util.HashSet<Integer>();
    check(Crates.qty(5, 48) == 1 && Crates.roll(5, true, random) == 48, "exclusive rod");
    for (int t = 0; t < Crates.types.length; t++) {
      for (int j = 0; j < 8000; j++) {
        boolean pity = j % 2 == 0;
        int i = Crates.roll(t, pity, random);
        check(
            Crates.visible(t, i) && (!pity || Crates.rank(i) >= Crates.floor[t]),
            "valid crate roll");
        if (i >= MillLoot.FIRST) found.add(i);
      }
    }
    var lucky = new java.util.HashSet<String>();
    for (int j = 0; j < 40000; j++) {
      var draw = Lucky.draw(e, 0, 0, new int[] {10000, 0, 0});
      if (draw.contains("mill")) lucky.add(draw.getString("mill"));
    }
    check(
        found.size() == Starling.ITEMS.getEntries().size() && lucky.size() == found.size(),
        "all items in both pools");
    found.removeIf(i -> i >= MillLoot.NEXT);
    var slots = e.p.getInventory().items;
    for (int i = 0; i < 36; i++) slots.set(i, new ItemStack(Items.DIRT, 64));
    for (int i : found) {
      String name = MillLoot.ITEMS.get(i - MillLoot.FIRST);
      check(lucky.contains("starling:" + name) && Crates.icon(6, i).is(Mill.item(name)), name);
      Crates.grant(e, 6, i);
      Lucky.reward(e, "starling:" + name, 1, 0);
    }
    check(Economy.list(Crates.bank(e), "mail").size() == 18 && Lucky.collect(e) == 0, "full bags");
    for (int i = 0; i < 36; i++) slots.set(i, ItemStack.EMPTY);
    var reopened = new Economy(e.p, "market");
    Crates.mail(reopened);
    Crates.mail(reopened);
    check(Lucky.collect(reopened) == 18 && Lucky.collect(reopened) == 0, "mail once");
    for (int i : found)
      check(Lucky.count(e.p, Crates.icon(6, i)) == Crates.qty(6, i) + 1, "both rewards once");
    for (int i = 0; i < 36; i++) slots.set(i, ItemStack.EMPTY);
    slots.set(0, new ItemStack(Items.APPLE, 2));
    var req = new Network.Request(0, "list", 0, 1, "");
    e.action(req);
    e.action(req);
    check(e.market.size() == 1 && slots.get(0).isEmpty(), "private storage");
    int id = e.market.getCompound(0).getInt("id");
    var take = new Network.Request(0, "listing", id, 1, "");
    reopened.action(take);
    reopened.action(take);
    check(e.market.isEmpty() && slots.get(0).getCount() == 2, "single withdrawal");
    slots.set(0, ItemStack.EMPTY);
    System.out.println("CHECK23 solo, deposits, all crate and lucky rewards, pity, full bags OK");
  }

  static boolean shot;

  static void server(
      Minecraft mc, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> fn) {
    var s = mc.getSingleplayerServer();
    s.execute(() -> fn.accept(s.getPlayerList().getPlayers().get(0)));
  }

  static void check(boolean ok, String name) {
    if (!ok) throw new AssertionError(name);
  }

  static void save(Minecraft mc, String name) throws Exception {
    try (var img = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
      img.writeToFile(new File(name + ".png"));
    }
  }
}
