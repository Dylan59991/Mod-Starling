package fr.starling;

import static org.lwjgl.glfw.GLFW.*;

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
public class VillageTest {
  static net.minecraft.core.BlockPos mill;
  static net.minecraft.core.Direction face;
  static int stage = 0, tick = 0;
  static final String WORLD = "Test" + System.currentTimeMillis();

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
                WORLD,
                new LevelSettings(
                    "Vérification",
                    GameType.SURVIVAL,
                    false,
                    Difficulty.NORMAL,
                    true,
                    new GameRules(),
                    WorldDataConfiguration.DEFAULT),
                new WorldOptions(9218L, true, false),
                a ->
                    a.registryOrThrow(Registries.WORLD_PRESET)
                        .getOrThrow(WorldPresets.NORMAL)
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
                var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
                var target =
                    registry.getHolderOrThrow(
                        net.minecraft.resources.ResourceKey.create(
                            Registries.STRUCTURE,
                            new net.minecraft.resources.ResourceLocation("starling:lost_village")));
                var found =
                    level
                        .getChunkSource()
                        .getGenerator()
                        .findNearestMapStructure(
                            level,
                            net.minecraft.core.HolderSet.direct(target),
                            p.blockPosition(),
                            12,
                            false);
                check(found != null, "placement");
                System.out.println("FOUND VILLAGE " + found.getFirst());
                var start =
                    level.structureManager().getStructureAt(found.getFirst(), target.value());
                var origin = found.getFirst();
                if (start == null || !start.isValid()) {
                  var chunk = level.getChunkAt(origin);
                  start = chunk.getStartForStructure(target.value());
                }
                check(start != null && start.isValid(), "start");
                var center = start.getPieces().get(0).getBoundingBox().getCenter();
                var y = start.getPieces().get(0).getBoundingBox().minY() + 1;
                Town foundTown = null;
                for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                  var here =
                      new net.minecraft.core.BlockPos(center.getX(), y, center.getZ())
                          .relative(d, 5);
                  if (level.getBlockEntity(here) instanceof Town t) foundTown = t;
                }
                check(foundTown != null, "missing town " + center);
                var town = foundTown;
                mill = town.getBlockPos();
                face = town.getBlockState().getValue(TownHall.FACING);
                p.setGameMode(GameType.SPECTATOR);
                var view = town.offset(mill, 18, 24, 32);
                p.teleportTo(
                    level,
                    view.getX() + .5,
                    view.getY(),
                    view.getZ() + .5,
                    face.getOpposite().toYRot() - 22,
                    34);
                level.setDayTime(1500);
                level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, srv);
                level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, srv);
                for (int i = 0; i < 30; i++) level.getChunkAt(town.plot(i));
                for (int i = 0; i < 30; i += 4) {
                  var pos = town.offset(town.plot(i), -4, 0, 2);
                  var chest = (net.minecraft.world.Container) level.getBlockEntity(pos);
                  check(chest != null, "chest " + pos);
                  for (int j = 0; j < 27; j++) check(!chest.getItem(j).isEmpty(), "empty slot");
                }
                for (int k = 0; k < 12; k++) {
                  var prize = Mill.item(MillLoot.ITEMS.get(18 + k));
                  check(
                      Pass.millBonus(0, 8 + 5 * k).is(prize) && Crates.icon(6, 67 + k).is(prize),
                      "pass and crate");
                  check(
                      level.getRecipeManager().getRecipes().stream()
                          .anyMatch(
                              recipe -> recipe.getResultItem(level.registryAccess()).is(prize)),
                      "recipe " + prize);
                }
                System.out.println("VILLAGE ITEMS OK");
                System.out.println("VILLAGE NATURAL LOOT OK " + mill + " " + face);
                mc.execute(
                    () -> {
                      mc.options.pauseOnLostFocus = false;
                      mc.options.hideGui = true;
                      stage = 3;
                      tick = 0;
                    });
              } catch (Throwable ex) {
                ex.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (stage == 3 && tick > 180) {
        save(mc, "village-ruins");
        stage = 4;
        tick = 0;
        server(
            mc,
            (p, t) -> {
              var w = p.serverLevel();
              p.setGameMode(GameType.SURVIVAL);
              var safe = t.offset(mill, 0, 0, 5);
              p.teleportTo(
                  w,
                  safe.getX() + .5,
                  safe.getY(),
                  safe.getZ() + .5,
                  face.getOpposite().toYRot(),
                  5);
              for (int i = 0; i < 36; i++)
                p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
              t.stock[0] = 16;
              t.stock[1] = 16;
              p.setGameMode(GameType.CREATIVE);
              var prize = new ItemStack(Mill.item("prosperity_chest"));
              p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, prize);
              prize.use(w, p, net.minecraft.world.InteractionHand.MAIN_HAND);
              check(
                  p.getMainHandItem().is(prize.getItem()), "full inventory keeps prosperity chest");
              p.getInventory().items.set(5, ItemStack.EMPTY);
              p.getInventory().items.set(6, ItemStack.EMPTY);
              prize.use(w, p, net.minecraft.world.InteractionHand.MAIN_HAND);
              check(
                  p.getInventory().countItem(Mill.item("starling_coins")) == 2, "prosperity chest");
              p.setGameMode(GameType.SURVIVAL);
              for (int i = 0; i < 36; i++)
                p.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
              VillageActions.apply(t, p, new Network.Request(0, "withdraw", 0, 1, ""));
              check(t.stock[0] == 16, "full bag");
              p.getInventory().clearContent();
              p.getInventory().add(new ItemStack(Items.OAK_PLANKS, 8));

              var r = new Network.Request(0, "quest", 0, 0, "");
              VillageActions.apply(t, p, r);
              check(t.coins == 300, "quest");
              var block = t.offset(mill, 0, 1, -3);
              w.setBlock(
                  block,
                  net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState(),
                  2);
              t.build(0, false);
              check(t.job < 0 && t.stock[0] == 16, "obstruction");
              w.removeBlock(block, false);
              String info = t.build(0, false);
              check(t.job == 0, "hall " + info);
              t.advance();
              int cursor = t.cursor;
              var n = t.saveWithFullMetadata();
              t.load(n);
              check(cursor > 0 && cursor == t.cursor, "progress");
              finish(t);
              check(t.ranks[0] == 1, "hall");
              System.out.println("VILLAGE RESTORE OK inventory and obstruction");
              for (int lvl = 1; lvl < 10; lvl++) {
                if (lvl > 1) {
                  t.coins = 500000;
                  t.xp = 100000;
                }
                String msg = t.evolve();
                check(t.stage == lvl, msg);
                while (t.nextFree() >= 0) {
                  int id = t.nextFree();
                  String result = t.build(id, true);
                  check(t.job == id, "plot " + id + " " + result);
                  finish(t);
                }
              }
              System.out.println("VILLAGE 10 STAGES OK");
              for (int i = 0; i < 30; i++) {
                for (int rank = 2; rank <= 5; rank++) {
                  String result = t.build(i, true);
                  check(t.job == i, "plot " + i + " rank " + rank + " " + result);
                  finish(t);
                }
              }
              System.out.println("VILLAGE 150 RANKS OK");
              for (int i = 0; i < 24; i++) {
                t.stock[1] = 100;
                t.coins = 500000;
                t.mana = 500;
                String msg = t.study(i);
                check(t.research == i, "research " + i + " " + msg);
                t.seconds = 1;
                t.advanceResearch();
                check(t.known(i), "completion");
              }
              t.stock[2] = 20;
              t.mana = 500;
              t.flour = 359999;
              t.produce();
              check(t.stock[3] == 1 && t.stock[2] == 19 && t.mana == 498, "milling");
              t.mana = 0;
              t.flour = 359999;
              t.produce();
              check(t.stock[3] == 1, "mana gate");
              for (int i = 0; i < 5; i++) {
                int rate = 8 << (i + 1);
                t.ranks[2] = i + 1;
                t.stock[2] = 500;
                t.mana = 1000;
                t.flour = 0;
                t.stock[3] = 0;
                t.bakeryPaused = true;
                int units = 0;
                for (int j = 0; j < 3600; j++) {
                  units += rate * Town.productivity(t.happiness());
                  t.produce();
                }
                check(t.stock[3] == units / 360000, "flour rate " + i);
              }
              t.bakeryPaused = false;
              System.out.println("VILLAGE PRODUCTION OK");
              Townsfolk.attend(t);
              System.out.println("VILLAGE RESEARCH MILL OK");
              mc.execute(
                  () -> {
                    if (mc.screen != null) mc.screen.onClose();
                    stage = 5;
                    tick = 0;
                  });
            });
      } else if (stage == 5 && tick > 80) {
        stage = 6;
        tick = 0;
        server(
            mc,
            (p, t) -> {
              var w = p.serverLevel();
              var view = t.offset(mill, 18, 25, 32);
              p.setGameMode(GameType.SPECTATOR);
              p.teleportTo(
                  w,
                  view.getX() + .5,
                  view.getY(),
                  view.getZ() + .5,
                  face.getOpposite().toYRot() - 22,
                  36);
            });
      } else if (stage == 6 && tick > 120) {
        save(mc, "village-kingdom");
        stage = 7;
        tick = 0;
        server(
            mc,
            (p, t) -> {
              var w = p.serverLevel();
              var view = t.offset(mill, 0, 0, 2);
              p.setGameMode(GameType.SURVIVAL);
              p.teleportTo(
                  w,
                  view.getX() + .5,
                  view.getY(),
                  view.getZ() + .5,
                  face.getOpposite().toYRot() - 63,
                  4);
              t.stock[0] = 10;
              t.stock[2] = 126;
              t.stock[4] = 70;
              t.coins = 25000;
              t.mana = 520;
              Townsfolk.attend(t);
              var npc =
                  w.getEntitiesOfClass(
                      Townsfolk.class, new net.minecraft.world.phys.AABB(mill).inflate(55));
              check(npc.size() == 15, "15 NPCs " + npc.size());
            });
      } else if (stage == 7 && tick > 35) {
        save(mc, "village-chief");
        mc.options.hideGui = false;
        server(
            mc,
            (p, t) -> {
              var a =
                  p.level()
                      .getEntitiesOfClass(
                          Townsfolk.class,
                          new net.minecraft.world.phys.AABB(mill).inflate(7),
                          actor -> actor.role() == 0)
                      .get(0);
              a.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            });
        stage = 8;
        tick = 0;
      } else if (stage >= 8 && stage < 21 && tick > 15 && mc.screen instanceof VillageScreen s) {
        int id = stage - 8;
        check(s.tab == id, "screen " + id);
        save(mc, "village-tab-" + id);
        if (id == 0) {
          long token = s.data.getLong("session");
          var once = new Network.Request(token, "deposit", 0, 1, "");
          Network.NET.sendToServer(once);
          Network.NET.sendToServer(once);
          check(s.mouseClicked(s.ox + 56 * s.zoom, s.oy + 101 * s.zoom, 0), "buildings button");
        } else if (id < 12) s.go(id + 1);
        else {
          s.onClose();
          System.out.println("VILLAGE UI OK");
        }
        stage++;
        tick = 0;
      } else if (stage == 21 && tick > 15) {
        stage = 22;
        tick = 0;
        server(
            mc,
            (p, t) -> {
              var w = p.serverLevel();
              check(
                  p.getInventory().countItem(Items.OAK_PLANKS) == 3,
                  "single debit after double click");
              System.out.println("VILLAGE DOUBLE CLICK OK");
              p.getInventory().clearContent();
              var view = t.offset(mill, 5, 1, 10);
              p.setGameMode(GameType.SPECTATOR);
              p.teleportTo(
                  w,
                  view.getX() + .5,
                  view.getY(),
                  view.getZ() + .5,
                  face.getOpposite().toYRot(),
                  12);
              pose(p, t, 0);
            });
      } else if (stage >= 22 && stage <= 25 && tick > 35) {
        int kind = stage - 22;
        save(mc, kind == 3 ? "village-boss" : "village-boss-" + kind);
        stage++;
        tick = 0;
        server(
            mc,
            (p, t) -> {
              var w = p.serverLevel();
              ((SiegeLord) w.getEntity(t.boss)).hurt(w.damageSources().playerAttack(p), 1000);
              check(t.defeated == (2 << kind) - 1, "victory " + kind);
              if (kind < 3) pose(p, t, kind + 1);
              else System.out.println("VILLAGE BOSS OK");
            });
      } else if (stage == 26 && tick > 25) {
        mc.level.disconnect();
        var title = new TitleScreen();
        mc.clearLevel(title);
        mc.createWorldOpenFlows().loadLevel(title, WORLD);
        stage++;
        tick = 0;
      } else if (stage == 27 && mc.player != null && mc.screen == null && tick > 70) {
        stage++;
        server(
            mc,
            (p, t) -> {
              check(
                  t.ranks[29] == 5
                      && t.stage == 9
                      && t.contracts[0] == 1
                      && t.defeated == 15
                      && t.tech == 16777215,
                  "village reload");
              System.out.println("VILLAGE RELOAD OK");
              mc.execute(mc::stop);
            });
      }
      if (tick > 1800) throw new AssertionError("TIMEOUT " + stage);
    } catch (Throwable e1) {
      e1.printStackTrace();
      mc.stop();
    }
  }

  // Immobilise les combattants uniquement pour les captures des quatre modèles.
  static void pose(net.minecraft.server.level.ServerPlayer p, Town t, int kind) {
    var w = p.serverLevel();
    var area = new net.minecraft.world.phys.AABB(mill).inflate(45);
    for (var m : w.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, area))
      if (m.getTags().contains(VillageBattle.ALLY) || m.getTags().contains("starling_bandit"))
        m.discard();
    String msg = VillageBattle.summon(t, p, kind);
    check(t.boss != null, msg);
    var boss = (SiegeLord) w.getEntity(t.boss);
    boss.setNoAi(true);
    boss.setYRot(face.toYRot());
    boss.setYBodyRot(face.toYRot());
    boss.setYHeadRot(face.toYRot());
  }

  static void finish(Town t) {
    for (int i = 0; i < 2000 && t.job >= 0; i++) t.advance();
    check(t.job < 0, "unfinished " + t.job + " " + t.obstruction);
  }

  static void server(
      Minecraft mc,
      java.util.function.BiConsumer<net.minecraft.server.level.ServerPlayer, Town> fn) {
    var s = mc.getSingleplayerServer();
    s.execute(
        () -> {
          try {
            var p = s.getPlayerList().getPlayers().get(0);
            fn.accept(p, (Town) p.level().getBlockEntity(mill));
          } catch (Throwable ex) {
            ex.printStackTrace();
            mc.execute(mc::stop);
          }
        });
  }

  static void check(boolean c, String message) {
    if (!c) throw new AssertionError(message);
  }

  static void save(Minecraft mc, String name) throws Exception {
    try (var img = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
      img.writeToFile(new File(name + ".png"));
    }
  }
}
