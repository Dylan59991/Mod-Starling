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
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public class WindmillWorldTest {
  static net.minecraft.core.BlockPos mill;
  static net.minecraft.core.Direction face;
  static int stage = 0, tick = 0;
  static final String WORLD = "Test" + System.currentTimeMillis();
  static int next, coins;

  static void press(int key) {
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
        new InputEvent.Key(key, 0, GLFW_PRESS, 0));
  }

  static void showTopic(String name) {
    for (int i = 0; i < MillerWelcome.TOPICS.length; i++) {
      if (MillerWelcome.TOPICS[MillerWelcome.page].equals(name)) return;
      press(GLFW_KEY_RIGHT);
    }
    throw new AssertionError("missing topic " + name);
  }

  static net.minecraft.world.phys.Vec3 station;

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
                            new net.minecraft.resources.ResourceLocation("starling:windmill")));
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
                System.out.println("FOUND MILL " + found.getFirst());
                var start =
                    level.structureManager().getStructureAt(found.getFirst(), target.value());
                var origin = found.getFirst();
                if (start == null || !start.isValid()) {
                  var chunk = level.getChunkAt(origin);
                  start = chunk.getStartForStructure(target.value());
                }
                check(start != null && start.isValid(), "start");
                var center = start.getPieces().get(0).getBoundingBox().getCenter();
                var pos =
                    new net.minecraft.core.BlockPos(
                        center.getX(),
                        start.getPieces().get(0).getBoundingBox().minY() + 7,
                        center.getZ());
                var engine = (MillEngine) level.getBlockEntity(pos);
                check(engine != null, "controller " + pos);
                mill = pos;
                face = engine.getBlockState().getValue(Mill.FACING);
                p.setGameMode(GameType.SPECTATOR);
                var view = pos.relative(face, 32).relative(face.getClockWise(), 8).above(8);
                p.teleportTo(
                    level,
                    view.getX() + .5,
                    view.getY(),
                    view.getZ() + .5,
                    face.getOpposite().toYRot() + 14,
                    3);
                level.setDayTime(3500);
                System.out.println("NATURAL MILL OK " + pos + " " + face);
                mc.execute(
                    () -> {
                      mc.options.pauseOnLostFocus = false;
                      mc.setScreen(null);
                      mc.options.hideGui = true;
                      tick = 0;
                      stage = 3;
                    });
              } catch (Throwable t) {
                t.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (stage == 3 && tick > 280) {
        check(mc.screen == null, "no overlay");
        save(mc, "windmill");
        stage = 4;
        server(
            mc,
            p -> {
              var front = mill.relative(face, 6).below(6);
              p.teleportTo(
                  p.serverLevel(),
                  front.getX() + .5,
                  front.getY() + .05,
                  front.getZ() + .5,
                  face.getOpposite().toYRot(),
                  0);
              mc.execute(
                  () -> {
                    mc.options.hideGui = false;
                    tick = 0;
                    stage = 5;
                  });
            });
      } else if (stage == 5 && tick > 35) {
        save(mc, "mill-title");
        stage = 6;
        server(
            mc,
            p -> {
              try {
                var w = p.serverLevel();
                var site = MillSites.at(w, mill);
                check(site != null && site.anchor().equals(mill) && site.front() == face, "site");
                check(MillSites.visits.containsKey(p), "title");
                var wall = mill.relative(face, 6).below(5).relative(face.getClockWise(), 2);
                var door = mill.relative(face, 6).below(5);
                check(!w.destroyBlock(wall, true) && !w.removeBlock(mill, false), "protected");
                check(
                    w.setBlockAndUpdate(
                            door, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState())
                        && w.destroyBlock(door, false),
                    "player blocks");
                var chestPos = mill.relative(face, 1).relative(face.getClockWise(), 2);
                var chest =
                    (net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity)
                        w.getBlockEntity(chestPos);
                check(!w.destroyBlock(chestPos, true), "protected chest");
                var p2 = mill.relative(face, 3);
                p.teleportTo(
                    w,
                    p2.getX() + .5,
                    p2.getY() + .05,
                    p2.getZ() + .5,
                    face.getOpposite().toYRot(),
                    5);
                p.setGameMode(GameType.CREATIVE);
                var pc =
                    new net.minecraft.world.item.context.BlockPlaceContext(
                        p,
                        net.minecraft.world.InteractionHand.MAIN_HAND,
                        new ItemStack(Mill.item("windmill")),
                        new net.minecraft.world.phys.BlockHitResult(
                            door.getCenter(), face, door, false));
                check(Mill.BLOCK.get().getStateForPlacement(pc) == null, "no relocation");
                var engine = (MillEngine) w.getBlockEntity(mill);
                check(engine.act(p, 0), "cleanup");
                check(engine.lootVersion == 1, "new template migration marker");
                var oldPos = mill.relative(face, 1).relative(face.getCounterClockWise(), 2);
                var old =
                    (net.minecraft.world.level.block.entity.BarrelBlockEntity)
                        w.getBlockEntity(oldPos);
                old.unpackLootTable(p);
                old.clearContent();
                var occupied =
                    (net.minecraft.world.level.block.entity.BarrelBlockEntity)
                        w.getBlockEntity(oldPos.above(6));
                occupied.unpackLootTable(p);
                occupied.clearContent();
                occupied.setItem(0, new ItemStack(Items.APPLE, 11));
                check(occupied.getItem(1).isEmpty(), "fixture before migration");
                engine.lootVersion = 0;
                MillTreasure.migrate(engine, w);
                check(occupied.getItem(1).isEmpty(), "fixture empty slot");
                check(engine.lootVersion == 1, "migration marker");
                check(old.saveWithoutMetadata().contains("LootTable"), "empty legacy barrel");
                check(
                    occupied.getItem(0).getCount() == 11 && occupied.getItem(1).isEmpty(),
                    "occupied barrel remains intact");
                System.out.println("MIGRATION OK");
                check(
                    w.getBlockState(mill.relative(face).relative(face.getClockWise())).isAir(),
                    "clean web");
                p.openMenu(chest);
                System.out.println("SITE OK title, protection, placement, cleanup");
                mc.execute(
                    () -> {
                      tick = 0;
                      stage = 7;
                    });
              } catch (Throwable ex) {
                ex.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (stage == 7
          && tick > 55
          && mc.screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen) {
        save(mc, "mill-chest");
        mc.player.closeContainer();
        stage = 70;
        tick = 0;
      } else if (stage == 70 && tick > 10 && mc.screen == null) {
        stage = 8;
        server(mc, p -> p.openMenu((MillEngine) p.serverLevel().getBlockEntity(mill)));
        tick = 0;
      } else if (stage == 8 && tick > 20 && mc.screen instanceof MillScreen c) {
        save(mc, "mill-repairs");
        c.send(14);
        mc.player.closeContainer();
        stage = 80;
        tick = 0;
      } else if (stage == 80 && tick > 15 && mc.screen == null) {
        stage = 9;
        tick = 0;
        server(
            mc,
            p -> {
              var a = mill.relative(face).relative(face.getClockWise(), 2);
              p.teleportTo(
                  p.serverLevel(),
                  a.getX() + .5,
                  a.getY() + .05,
                  a.getZ() + .5,
                  face.getOpposite().toYRot(),
                  22);
              p.setItemInHand(
                  net.minecraft.world.InteractionHand.MAIN_HAND,
                  new ItemStack(Items.OAK_PLANKS, 3));
            });
      } else if (stage == 9 && tick > 85) {
        save(mc, "mill-guide");
        stage = 10;
        server(
            mc,
            p -> {
              try {
                check(MillSites.guides.containsKey(p), "guide");
                var engine = (MillEngine) p.serverLevel().getBlockEntity(mill);
                var t = MillEngine.BUILDING.get(5);
                check(engine.install(p, t.position(engine), p.getMainHandItem()), "manual");
                check(engine.act(p, 1) && engine.stage == 2, "finish stage");
                check(p.serverLevel().getBlockState(t.position(engine)).is(t.after()), "repair");
                var repaired =
                    (net.minecraft.world.level.block.entity.BarrelBlockEntity)
                        p.serverLevel().getBlockEntity(mill.relative(face.getClockWise(), 3));
                repaired.unpackLootTable(p);
                for (int i = 0; i < 27; i++)
                  check(!repaired.getItem(i).isEmpty(), "repaired barrel slot");
                System.out.println("NATURAL GUIDE AND LOOT OK");
                var vendor = unique(p);
                station = vendor.position();
                vendor.push(1, 1, 1);
                vendor.setDeltaMovement(new net.minecraft.world.phys.Vec3(1, .5, 1));
                vendor.move(
                    net.minecraft.world.entity.MoverType.PISTON,
                    new net.minecraft.world.phys.Vec3(1, 0, 0));
                check(
                    vendor.position().equals(station) && vendor.getDeltaMovement().lengthSqr() == 0,
                    "no push or piston drift");
                vendor.setPos(station.add(.25, 0, .25));
                var expected = mill.relative(face, 2).relative(face.getCounterClockWise(), 3);
                check(
                    net.minecraft.core.BlockPos.containing(station).equals(expected),
                    "discreet corner by barrel");
                check(!engine.ledger.active, "no contracts on approach");
                var oldBook = engine.ledger.save();
                oldBook.remove("Corner");
                oldBook.putInt("Station", 3);
                oldBook.putIntArray("Completed", new int[] {1, 2, 3, 4, 5});
                var legacy = new MillerLedger();
                legacy.load(oldBook);
                check(
                    legacy.station == 0 && legacy.reputation() == 150,
                    "old position retired, progress kept");
                approach(p, false);
                p.getInventory().clearContent();
                p.setItemInHand(
                    net.minecraft.world.InteractionHand.MAIN_HAND, MillerLedger.coin(56));
                mc.execute(
                    () -> {
                      mc.options.hideGui = true;
                      mc.options.fov().set(60);
                      tick = 0;
                      stage = 11;
                    });
              } catch (Throwable ex) {
                ex.printStackTrace();
                mc.execute(mc::stop);
              }
            });
      } else if (stage == 11 && tick > 75) {
        check(MillerWelcome.remaining == 0, "no greeting through floor");
        mc.options.hideGui = false;
        server(mc, p -> approach(p, true));
        stage = 111;
        tick = 0;
      } else if (stage == 111 && tick > 30) {
        check(
            mc.screen == null && MillerWelcome.remaining > 0,
            "automatic introduction before interaction");
        save(mc, "miller-welcome");
        stage = 112;
      } else if (stage == 112 && tick > 185) {
        check(MillerWelcome.page == 1 && MillerWelcome.remaining > 0, "automatic tour");
        for (String topic : MillerWelcome.TOPICS) {
          String[] lines =
              net.minecraft.client.resources.language.I18n.get("starling.miller.tour." + topic)
                  .split("\n");
          check(lines.length == 4, "translated topic " + topic);
          for (String line : lines)
            check(!line.isBlank() && mc.font.width(line) < 330, "line length " + topic);
        }
        press(GLFW_KEY_LEFT);
        check(MillerWelcome.page == 0, "previous page");
        press(GLFW_KEY_UP);
        showTopic("wind");
        stage = 1121;
        tick = 0;
      } else if (stage == 1121 && tick > 25) {
        check(MillerWelcome.paused && MillerWelcome.remaining == MillerWelcome.DURATION, "pause");
        save(mc, "miller-tour-wind");
        showTopic("quests");
        press(GLFW_KEY_UP);
        stage = 1122;
        tick = 0;
      } else if (stage == 1122 && tick > 20) {
        check(MillerWelcome.remaining < MillerWelcome.DURATION, "resume");
        save(mc, "miller-tour-quests");
        showTopic("pass");
        MillerWelcome.remaining = 1;
        stage = 1123;
        tick = 0;
      } else if (stage == 1123 && tick > 20) {
        check(MillerWelcome.remaining == 0, "tour ends without repeating");
        System.out.println(
            "MILLER TOUR OK "
                + MillerWelcome.TOPICS.length
                + " topics, auto, controls, pause and end");
        mc.options.hideGui = true;
        stage = 113;
        tick = 0;
      } else if (stage == 113 && tick > 15) {
        save(mc, "miller-npc");
        mc.options.hideGui = false;
        stage = 114;
        tick = 0;
      } else if (stage == 114 && tick > 15) {
        save(mc, "miller-coin");
        server(mc, p -> approach(p, false));
        stage = 115;
        tick = 0;
      } else if (stage == 115 && tick > 25) {
        server(mc, p -> approach(p, true));
        stage = 12;
        tick = 0;
      } else if (stage == 12 && tick > 35) {
        check(MillerWelcome.remaining > 0 && MillerWelcome.page == 0, "new visit");
        press(GLFW_KEY_DOWN);
        check(MillerWelcome.remaining == 0, "dismiss");
        stage = 121;
        tick = 0;
      } else if (stage == 121 && tick > 20) {
        check(MillerWelcome.remaining == 0, "no restart after dismiss");
        server(mc, p -> approach(p, false));
        stage = 122;
        tick = 0;
      } else if (stage == 122 && tick > 25) {
        server(mc, p -> approach(p, true));
        stage = 123;
        tick = 0;
      } else if (stage == 123 && tick > 30) {
        check(MillerWelcome.remaining > 0, "tour visible before interaction");
        System.out.println(
            "MILLER INTRO OK discreet corner, same floor, once per approach, visit reset");
        stage = 13;
        server(
            mc,
            p -> {
              try {
                var shopkeeper = unique(p);
                check(shopkeeper.position().equals(station), "anchor restored");
                System.out.println("MILLER ANCHOR OK push, piston, velocity and displacement");
                var controller = (MillEngine) p.serverLevel().getBlockEntity(mill);
                var ledger = controller.ledger;
                check(!ledger.active, "intro does not start quests");
                ledger.start(Miller.seed(controller), p);
                var q = ledger.current(0);
                p.getInventory().add(q.target().copy());
                p.getInventory().add(q.delivery().copy());
                check(
                    shopkeeper
                        .interact(p, net.minecraft.world.InteractionHand.MAIN_HAND)
                        .consumesAction(),
                    "NPC interaction");
                System.out.println("MILLER INTERACTION OK");
              } catch (Throwable ex) {
                ex.printStackTrace();
                mc.execute(mc::stop);
              }
            });
        tick = 0;
      } else if (stage >= 13
          && stage <= 16
          && tick > 30
          && mc.screen instanceof MillerScreen screen) {
        check(MillerWelcome.remaining == 0, "interaction dismisses greeting");
        check(Economy.list(screen.data, "quests").size() == 5, "five tasks");
        check(screen.tab == stage - 13, "tab");
        save(mc, "miller-" + screen.tab);
        int x = new int[] {250, 325, 403, 250}[stage - 13];
        check(
            screen.mouseClicked(screen.ox + x * screen.zoom, screen.oy + 78 * screen.zoom, 0),
            "tab hit");
        stage++;
        tick = 0;
      } else if (stage == 17 && tick > 20 && mc.screen instanceof MillerScreen screen) {
        int reward =
            MillerLedger.quest(Economy.list(screen.data, "quests").getCompound(0).getInt("id"))
                .reward();
        coins = 56 + reward;
        check(
            screen.mouseClicked(screen.ox + 345 * screen.zoom, screen.oy + 108 * screen.zoom, 0),
            "quest click");
        stage++;
        tick = 0;
      } else if (stage == 18 && tick > 25 && mc.screen instanceof MillerScreen screen) {
        check(
            screen.data.getInt("coins") == coins && screen.data.getInt("reputation") == 10, "paid");
        next = Economy.list(screen.data, "quests").getCompound(0).getInt("id");
        save(mc, "miller-paid");
        screen.mouseClicked(screen.ox + 180 * screen.zoom, screen.oy + 78 * screen.zoom, 0);
        stage++;
        tick = 0;
      } else if (stage == 19 && tick > 15 && mc.screen instanceof MillerScreen screen) {
        coins -= Economy.list(screen.data, "deals").getCompound(3).getInt("price");
        var repeat = new Network.Request(screen.data.getLong("session"), "buy", 3, 0, "");
        check(
            screen.mouseClicked(screen.ox + 303 * screen.zoom, screen.oy + 205 * screen.zoom, 0),
            "Lucky trade");
        Network.NET.sendToServer(repeat);
        stage++;
        tick = 0;
      } else if (stage == 20 && tick > 25 && mc.screen instanceof MillerScreen screen) {
        check(screen.data.getInt("coins") == coins, "trade balance");
        screen.send("control", 0, 0);
        stage = 30;
        tick = 0;
      } else if (stage == 30 && tick > 10 && mc.screen instanceof MillScreen) {
        System.out.println("MILLER CONTROL AND DOUBLE CLICK OK");
        mc.player.closeContainer();
        stage = 21;
        tick = 0;
      } else if (stage == 21 && tick > 20) {
        mc.level.disconnect();
        var title = new TitleScreen();
        mc.clearLevel(title);
        mc.createWorldOpenFlows().loadLevel(title, WORLD);
        stage++;
        tick = 0;
      } else if (stage == 22 && mc.player != null && mc.screen == null && tick > 95) {
        stage++;
        server(
            mc,
            p -> {
              try {
                var npc = unique(p);
                check(npc.position().equals(station), "same position after reload");
                var engine = (MillEngine) p.serverLevel().getBlockEntity(mill);
                engine.ledger.start(Miller.seed(engine), p);
                check(
                    engine.ledger.current(0).id() == next && engine.ledger.reputation() == 10,
                    "quests persist");
                check(
                    MillerLedger.count(p, MillerLedger.coin(1)) == coins, "coin balance persists");
                check(
                    MillerLedger.count(p, engine.ledger.shop().get(3).item()) == 1,
                    "Lucky persists");
                System.out.println(
                    "MILLER RELOAD OK one NPC, five quests, reputation, coins and purchase");
              } catch (Throwable ex) {
                ex.printStackTrace();
              }
              mc.execute(mc::stop);
            });
      }
      if (tick > 4000) mc.stop();
    } catch (Throwable ex) {
      ex.printStackTrace();
      mc.stop();
    }
  }

  static void approach(net.minecraft.server.level.ServerPlayer p, boolean upstairs) {
    var pos = mill.relative(face, 3).below(upstairs ? 0 : 6);
    p.teleportTo(
        p.serverLevel(),
        pos.getX() + .5,
        pos.getY() + .05,
        pos.getZ() + .5,
        face.getOpposite().toYRot() + 57,
        8);
  }

  static Miller unique(net.minecraft.server.level.ServerPlayer p) {
    var npcs =
        p.serverLevel()
            .getEntitiesOfClass(Miller.class, new net.minecraft.world.phys.AABB(mill).inflate(5));
    check(npcs.size() == 1, "unique miller " + npcs.size());
    return npcs.get(0);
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
