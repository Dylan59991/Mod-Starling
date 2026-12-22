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
public class MillTest {
  static int stage = 0, tick = 0;

  @SubscribeEvent
  public static void onTick(TickEvent.ClientTickEvent e) {
    Minecraft mc = Minecraft.getInstance();
    mc.getToasts().clear();
    ShopScreen.until = 0;
    if (e.phase != TickEvent.Phase.END || mc.getOverlay() != null || ++tick % 5 != 0) return;
    try {
      if (stage == 0 && mc.screen instanceof TitleScreen) {
        stage++;
        mc.createWorldOpenFlows()
            .createFreshLevel(
                "Test" + System.currentTimeMillis(),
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

                var eco = new Economy(p, "market");
                CraftMastery.catalog(p);
                var level = p.serverLevel();
                var template =
                    srv.getStructureManager()
                        .get(new net.minecraft.resources.ResourceLocation("starling:windmill"))
                        .orElseThrow();
                var pos = p.blockPosition().above(7);
                var base = pos.offset(-10, -7, -10);
                check(
                    template.placeInWorld(
                        level,
                        base,
                        base,
                        new net.minecraft.world.level.levelgen.structure.templatesystem
                            .StructurePlaceSettings(),
                        level.random,
                        2),
                    "structure");
                var engine = (MillEngine) level.getBlockEntity(pos);
                check(engine != null, "controller");
                p.teleportTo(pos.getX() + .5, pos.getY(), pos.getZ() - 2.5);
                var known = Economy.child(Economy.child(eco.user, "mastery"), "known");
                CraftMastery.nodes.keySet().forEach(k -> known.putBoolean(k, true));
                check(Milling.recipes(level).size() == 9, "recipes");
                check(
                    CraftMastery.learned(CraftMastery.nodes, known).size()
                        == CraftMastery.nodes.size(),
                    "reachable");
                p.setItemInHand(
                    net.minecraft.world.InteractionHand.MAIN_HAND,
                    new ItemStack(Mill.item("mill_plan")));
                Mill.item("mill_plan").use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
                check(p.containerMenu instanceof MillMenu, "plan opened");
                p.closeContainer();
                for (String id :
                    java.util.List.of(
                        "mill_plan",
                        "corn",
                        "barley",
                        "rice",
                        "drive_shaft",
                        "iron_gear",
                        "machine_oil",
                        "millstone",
                        "repair_kit",
                        "wheat_flour",
                        "raw_salt",
                        "fine_salt",
                        "coal_powder",
                        "cocoa_powder",
                        "dough")) check(CraftMastery.nodes.containsKey("starling:" + id), id);
                var catalogs = new java.util.ArrayList<String>();
                catalogs.add("Identifiant;Maximum par case;Groupe garanti supplémentaire");
                for (var item : MillTreasure.available(level)) {
                  String id =
                      net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).toString();
                  String group =
                      id.startsWith("starling:lucky_")
                          ? "Lucky Block"
                          : id.equals("starling:windmill_crate") ? "Caisse" : "";
                  for (int index : Crates.eggs)
                    if (item == Mill.item(Pets.ids[index])) group = "Œuf de familier";
                  catalogs.add(
                      id + ";" + Math.min(64, new ItemStack(item).getMaxStackSize()) + ";" + group);
                }
                java.nio.file.Files.write(java.nio.file.Path.of("Loot-Moulin-1.0.csv"), catalogs);
                var pools = new java.util.HashSet<String>();
                for (int y : new int[] {-6, 0, 6, 12})
                  for (int x : new int[] {-2, 2}) {
                    var chest =
                        (net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity)
                            level.getBlockEntity(pos.offset(x, y, -1));
                    chest.unpackLootTable(p);
                    boolean crate = false, lucky = false, egg = false;
                    var summary = new StringBuilder();
                    for (int slot = 0; slot < 27; slot++) {
                      var stack = chest.getItem(slot);
                      check(
                          !stack.isEmpty()
                              && stack.getCount() <= stack.getMaxStackSize()
                              && stack.getCount() <= 64,
                          "legal stack " + slot);
                      summary.append(stack.toString());
                      crate |= stack.is(Mill.item(MillTreasure.CRATE));
                      for (int i = 0; i < 20; i++)
                        lucky |= stack.is(LuckyContent.block(i).getItem());
                      for (int index : Crates.eggs) egg |= stack.is(Mill.item(Pets.ids[index]));
                    }
                    check(
                        crate && lucky && egg && pools.add(summary.toString()),
                        "unique and guaranteed loot");
                    chest.removeItemNoUpdate(0);
                    chest.unpackLootTable(p);
                    check(chest.getItem(0).isEmpty(), "no refill");
                  }
                System.out.println(
                    "LOOT OK " + (catalogs.size() - 1) + " items, 216 stacks, 8 unique containers");
                contracts(p, engine);
                var bonuses = new java.util.HashSet<Item>();
                for (int i = 5; i <= 95; i += 5) bonuses.add(Pass.millBonus(0, i).getItem());
                check(bonuses.size() == 19, "free bonus");
                var extraPass = new Pass(eco);
                extraPass.set(Pass.goal(5));
                var input = new ItemStack(Mill.item("corn"));
                int before = Lucky.count(p, input);
                for (int i = 0; i < 36; i++)
                  p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
                check(extraPass.claim(4, 5) == 0, "claim blocked");
                p.getInventory().clearContent();
                check(
                    extraPass.claim(4, 5) == 1
                        && extraPass.claim(4, 5) == 0
                        && Lucky.count(p, input) == before + 4,
                    "bonus once");
                p.getInventory().clearContent();
                System.out.println("PASS OK 19, full bag, one grant");
                for (int j = 0; j < 6; j++) {
                  if (j == 1) check(!engine.act(p, 1), "missing cost");
                  if (j == 1 || j == 3) {
                    var target = MillEngine.targets(j).get(0);
                    var stack = new ItemStack(target.material(), target.count());
                    check(
                        engine.install(p, target.position(engine), stack) && stack.isEmpty(),
                        "manual");
                    engine.load(engine.saveWithFullMetadata());
                    check(
                        engine.installed == 1
                            && !engine.install(
                                p,
                                target.position(engine),
                                new ItemStack(target.material(), target.count())),
                        "manual persistence");
                  }
                  for (var s : MillEngine.remaining(j, 0, engine.installed))
                    p.getInventory().add(s.copy());
                  check(engine.act(p, j) && !engine.act(p, j), "stage " + j);
                }
                check(
                    level
                        .getBlockState(pos.offset(3, 0, 0))
                        .is(net.minecraft.world.level.block.Blocks.BARREL),
                    "storage repaired");
                check(
                    level
                        .getBlockState(pos.offset(4, 16, -7))
                        .is(net.minecraft.world.level.block.Blocks.WHITE_WOOL),
                    "blade repaired");
                check(
                    engine.getSlotsForFace(net.minecraft.core.Direction.DOWN).length == 9,
                    "hopper");
                engine.wind = 2;
                var top =
                    engine
                        .getCapability(
                            net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER,
                            net.minecraft.core.Direction.UP)
                        .orElseThrow(AssertionError::new);
                var drain =
                    engine
                        .getCapability(
                            net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER,
                            net.minecraft.core.Direction.DOWN)
                        .orElseThrow(AssertionError::new);
                check(
                    top.insertItem(0, new ItemStack(Items.WHEAT), false).isEmpty()
                        && drain.extractItem(0, 1, false).isEmpty(),
                    "sided feed");
                known.remove("starling:wheat_flour");
                check(engine.process() == 6 && engine.work == 0, "locked processing");
                known.putBoolean("starling:wheat_flour", true);
                engine.clearContent();
                for (var r : Milling.recipes(level)) {
                  var in = r.getIngredients().get(0).getItems()[0].copyWithCount(1);
                  check(engine.canPlaceItem(0, in), "feed");
                  engine.setItem(0, in);
                  for (int j = 0; j < r.seconds * 20; j++)
                    check(engine.process() == 5, "process " + r.getId());
                  check(
                      ItemStack.matches(engine.getItem(9), r.getResultItem(level.registryAccess()))
                          && in.isEmpty(),
                      "yield");
                  check(drain.extractItem(0, 1, false).getCount() == 1, "output extraction");
                  engine.clearContent();
                }
                engine.setItem(0, new ItemStack(Items.WHEAT, 64));
                engine.wind = 0;
                check(engine.process() == 2, "calm");
                engine.wind = 4;
                for (int j = 9; j < 18; j++) engine.setItem(j, new ItemStack(Items.SUGAR, 64));
                check(engine.process() == 4, "full");
                engine.removeItemNoUpdate(9);
                for (int i = 0; i < 100; i++) engine.process();
                check(engine.life[0] == 4988, "wear " + engine.life[0]);
                engine.life[0] = 0;
                check(engine.process() == 3, "broken");
                p.getInventory().add(new ItemStack(Mill.item("repair_kit")));
                check(engine.act(p, 8) && engine.life[0] == 1250, "kit");
                for (int t = 0; t < 4; t++) {
                  for (var cost : MillEngine.bill(6, t)) p.getInventory().add(cost.copy());
                  check(engine.act(p, 6), "tier");
                }
                var saved = engine.saveWithFullMetadata();
                engine.load(saved);
                check(
                    engine.tier == 4
                        && engine.stage == 6
                        && engine.life[0] == 1250
                        && engine.total == 22,
                    "persistence");
                engine.clearContent();
                engine.setItem(0, new ItemStack(Items.WHEAT, 64));
                for (int t = 0; t < 5; t++) {
                  engine.tier = t;
                  engine.wind = 2;
                  engine.work = 0;
                  int previous = engine.total;
                  for (int i = 0; i < 400; i++) engine.process();
                  check(engine.total - previous == 2 * MillEngine.SPEED[t], "rate " + t);
                }
                check(drain.getSlots() == 54, "hopper grows");
                p.getInventory().add(new ItemStack(Mill.item("machine_oil")));
                check(engine.act(p, 7) && !engine.act(p, 7), "oil");
                p.getInventory().add(new ItemStack(Items.WHITE_WOOL, 6));
                check(engine.act(p, 9) && engine.life[0] == 5000, "replacement");
                var pass = new Pass(eco);
                var sp = new SpecialPasses(pass);
                eco.user.putLong("money", 46000);
                for (int i = 12; i <= 13; i++) {
                  eco.action(new Network.Request(0, "buyPass", i, 1, ""));
                  check(pass.owns(i), "pass " + i);
                  sp.discover(i, "test");
                  int xp = sp.xp(i);
                  sp.discover(i, "test");
                  check(xp > 0 && sp.xp(i) == xp, "unique");
                }
                check(eco.user.getLong("money") == 0, "licenses");
                sp.cook(new ItemStack(Items.BREAD));
                check(
                    sp.claim(12, 1) == 1 && sp.claim(12, 1) == 0 && sp.claim(13, 1) == 1, "claim");
                var pets = Pets.state(p);
                for (int i = 119; i <= 122; i++) {
                  var a = Pets.obtain(pets.d, i, 0, "Test");
                  a.putBoolean("on", true);
                  pets.refresh();
                  FieldPets.tick(p, pets);
                  a.putBoolean("on", false);
                }
                pets.refresh();
                var keys = Crates.bank(eco);
                int initial = 0;
                for (int i = 0; i < 8; i++) initial += keys.getInt("k" + i);
                var crate = new ItemStack(Mill.item(MillTreasure.CRATE), 2);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, crate);
                crate.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
                int after = 0;
                for (int i = 0; i < 8; i++) after += keys.getInt("k" + i);
                check(after == initial + 1 && crate.getCount() == 1, "crate redeemed once");
                System.out.println("CRATE KEY OK");
                System.out.println("MILL OK");
                Mill.BLOCK
                    .get()
                    .use(
                        engine.getBlockState(),
                        level,
                        pos,
                        p,
                        net.minecraft.world.InteractionHand.MAIN_HAND,
                        null);
              } catch (Throwable t) {
                t.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (mc.screen instanceof MillScreen c) {
        if (stage == 2) {
          for (var face : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var state = Mill.BLOCK.get().defaultBlockState().setValue(Mill.FACING, face);
            var model = mc.getBlockRenderer().getBlockModel(state);
            var quads = model.getQuads(state, null, net.minecraft.util.RandomSource.create(0));
            check(quads.size() > 6, "3D controller " + face);
            check(
                quads.stream()
                    .allMatch(
                        q ->
                            q.getSprite()
                                .contents()
                                .name()
                                .toString()
                                .equals("starling:item/windmill")),
                "controller matches held item " + face);
            // The crystal projects farther than any rivet on the front.
            int axis = face.getStepX() == 0 ? 2 : 0;
            check(
                quads.stream()
                    .anyMatch(
                        q -> {
                          float position = Float.intBitsToFloat(q.getVertices()[axis]);
                          return q.getDirection() == face
                              && (face.getStepX() + face.getStepZ() > 0
                                  ? position > .99f
                                  : position < .01f);
                        }),
                "controller crystal facing " + face);
          }
          System.out.println("CONTROLLER MODEL OK 4 directions");
          tick = -20;
          mc.options.hideGui = true;
        }
        if (stage == 5) {
          double x = c.getGuiLeft() + 46 * c.zoom, y = c.getGuiTop() + 163 * c.zoom;
          c.mouseClicked(x, y, 0);
          c.mouseReleased(x, y, 0);
          check(c.getMenu().inventory, "drawer click");
        }
        if (stage == 8) save(mc, "mill-inventory");
        if (stage == 10 || stage == 13) {
          double x = c.getGuiLeft() + 106 * c.zoom, y = c.getGuiTop() + 215 * c.zoom;
          c.mouseClicked(x, y, 0);
          c.mouseReleased(x, y, 0);
          if (stage == 10)
            check(c.getMenu().getCarried().is(Mill.item(MillTreasure.CRATE)), "grab stack");
          else check(c.getMenu().getCarried().isEmpty(), "put stack back");
        }
        if (stage == 16) {
          c.getMenu().inventory = false;
        }
        if (stage >= 20 && stage % 3 == 2) {
          save(mc, "mill" + c.getMenu().tab);
          if (c.getMenu().tab == 4) {
            System.out.println("MILL UI OK");
            mc.player.closeContainer();
            server(mc, p -> Pets.open(p, 6, -1));
          } else c.getMenu().tab++;
        }
        stage++;
      }
      if (mc.screen instanceof PetScreen pets && !(mc.screen instanceof CrateScreen)) {
        pets.page = 7;
        pets.atlas = 120;
        if (++stage > 37) {
          save(mc, "fieldpets");
          System.out.println("PETS UI OK");
          mc.stop();
        }
      }
      if (tick > 4000) mc.stop();
    } catch (Throwable ex) {
      ex.printStackTrace();
      mc.stop();
    }
  }

  static void contracts(net.minecraft.server.level.ServerPlayer p, MillEngine engine)
      throws Exception {
    var book = engine.ledger;
    long seed = Miller.seed(engine);
    book.start(seed, p);
    var other = new MillerLedger();
    other.start(seed ^ net.minecraft.util.Mth.getSeed(engine.getBlockPos().offset(400, 0, 100)), p);
    var unique = new java.util.HashSet<String>();
    var ids = new java.util.HashSet<Integer>();
    var table = new java.util.ArrayList<String>();
    table.add("Nº;Famille;Action;Cible;Quantité cible;Livraison;Quantité livrée;Pièces");
    for (int id = 0; id < 1500; id++) {
      var q = MillerLedger.quest(id);
      String target =
          q.target().is(Mill.item("millstone"))
              ? "Toutes les recettes"
              : net.minecraftforge.registries.ForgeRegistries.ITEMS
                  .getKey(q.target().getItem())
                  .toString();
      String extra =
          net.minecraftforge.registries.ForgeRegistries.ITEMS
              .getKey(q.delivery().getItem())
              .toString();
      check(
          !q.target().isEmpty()
              && !q.delivery().isEmpty()
              && q.reward() > 0
              && !q.target().is(q.delivery().getItem()),
          "quest items " + id);
      check(unique.add(q.lane() + ";" + target + ";" + extra), "duplicate objective " + id);
      table.add(
          (id + 1)
              + ";"
              + MillerLedger.TITLES[q.lane()]
              + ";"
              + MillerLedger.VERBS[q.lane()]
              + ";"
              + target
              + ";"
              + q.target().getCount()
              + ";"
              + extra
              + ";"
              + q.delivery().getCount()
              + ";"
              + q.reward());
    }
    java.nio.file.Files.write(java.nio.file.Path.of("Quetes-Meunier.csv"), table);
    for (int lane = 0; lane < 5; lane++) {
      check(book.current(lane).id() != other.current(lane).id(), "site quest " + lane);
      for (int n = 0; n < 300; n++) {
        book.completed[lane] = n;
        check(ids.add(book.current(lane).id()), "deck duplicate");
      }
      book.completed[lane] = 0;
    }
    check(!book.shop().toString().equals(other.shop().toString()), "site stock");
    check(book.shop().get(4).item().is(Mill.item(MillTreasure.CRATE)), "crate");
    var q = book.current(0);
    p.getInventory().clearContent();
    for (int i = 0; i < 36; i++) p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
    p.getInventory().items.set(0, q.target().copyWithCount(64));
    p.getInventory().items.set(1, q.delivery().copyWithCount(64));
    check(
        book.claim(p, 0).equals(MillerLedger.FULL)
            && book.reputation() == 0
            && book.progress(p, q) == 64,
        "full bag quest");
    p.getInventory().items.set(0, MillerLedger.coin(64));
    check(
        book.buy(p, 4).equals(MillerLedger.FULL)
            && MillerLedger.count(p, MillerLedger.coin(1)) == 64,
        "full bag purchase");
    p.getInventory().clearContent();
    book.buy(p, 4);
    check(MillerLedger.count(p, book.shop().get(4).item()) == 0, "no credit");
    p.getInventory().add(q.target().copy());
    p.getInventory().add(q.delivery().copy());
    book.claim(p, 0);
    book.claim(p, 0);
    check(
        book.reputation() == 10 && MillerLedger.count(p, MillerLedger.coin(1)) == q.reward(),
        "one payment");
    for (int lane = 1; lane <= 4; lane++) {
      var task = book.current(lane);
      int amount = task.target().getCount();
      if (lane == 1) p.getInventory().add(task.target().copy());
      if (lane == 2)
        p.awardStat(net.minecraft.stats.Stats.ITEM_CRAFTED.get(task.target().getItem()), amount);
      if (lane == 3)
        p.awardStat(
            net.minecraft.stats.Stats.BLOCK_MINED.get(
                net.minecraft.world.level.block.Block.byItem(task.target().getItem())),
            amount);
      if (lane == 4) {
        book.produced(
            task.target().is(Mill.item("millstone"))
                ? new ItemStack(Items.SUGAR, amount)
                : task.target(),
            seed);
        check(other.output == 0, "site output");
      }
      p.getInventory().add(task.delivery().copy());
      book.claim(p, lane);
      check(book.completed[lane] == 1, "quest family " + lane);
    }
    var copy = new MillerLedger();
    copy.load(book.save());
    copy.start(seed, p);
    check(
        copy.reputation() == 50
            && copy.shop().toString().equals(book.shop().toString())
            && copy.current(2).id() == book.current(2).id(),
        "reload");
    for (int i = 0; i < 10; i++) {
      p.getInventory().clearContent();
      p.getInventory().add(MillerLedger.coin(64));
      book.buy(p, i);
      check(
          MillerLedger.count(p, MillerLedger.coin(1)) == 64 - book.shop().get(i).price()
              && MillerLedger.count(p, book.shop().get(i).item())
                  == book.shop().get(i).item().getCount(),
          "trade " + i);
    }
    p.getInventory().clearContent();
    System.out.println(
        "MILLER OK 1500 unique quests, 5 families, 2 sites, 10 trades, no credit, full bag, one"
            + " payment, reload");
  }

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
