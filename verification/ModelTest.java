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
public class ModelTest {
  static final String WORLD = "Test" + System.currentTimeMillis();
  static volatile int stage = 0, tick = 0;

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
                    GameType.CREATIVE,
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
                var w = p.serverLevel();
                var origin = new net.minecraft.core.BlockPos(-42, -70, -42);
                var template =
                    srv.getStructureManager()
                        .get(new net.minecraft.resources.ResourceLocation("starling:sylvarea"))
                        .orElseThrow();
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) w.getChunk(x, z);
                check(
                    template.placeInWorld(
                        w,
                        origin,
                        origin,
                        new net.minecraft.world.level.levelgen.structure.templatesystem
                                .StructurePlaceSettings()
                            .setKnownShape(true),
                        w.random,
                        2),
                    "placement");

                w.setDayTime(4000);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, srv);
                p.setGameMode(GameType.SPECTATOR);
                var core = new net.minecraft.core.BlockPos(0, -60, 90);
                for (int i = 0; i < 18; i++) {
                  int row = i / 9;
                  var q = core.offset(i % 9 - 4, 1 - row, 2 * row);
                  int[] crops = {0, 10, 1, 5, 3, 12, 4, 11, 2, 8, 9, 6, 7, 13, 14, 15, 16, 17};
                  w.setBlock(
                      q.below(),
                      net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(),
                      2);
                  w.setBlock(
                      q,
                      SylGarden.crops
                          .get(crops[i])
                          .get()
                          .defaultBlockState()
                          .setValue(SylGarden.AGE, 3),
                      2);
                }
                int[] order = {0, 1, 6, 2, 4, 5, 7, 3, 8, 9, 10, 11, 12, 13, 14, 15};
                for (int i = 0; i < 16; i++) {
                  int row = i / 8;
                  var q = core.offset(4 - i % 8, 1 - row, 12 - 2 * row);
                  w.setBlock(
                      q.below(),
                      net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD
                          .defaultBlockState(),
                      2);
                  w.setBlock(
                      q,
                      ((BlockItem) Mill.item("machine_" + order[i])).getBlock().defaultBlockState(),
                      2);
                }
                var bonuses = new java.util.HashSet<Item>();
                for (int k = 1; k <= 95; k++)
                  if (k % 5 != 0) bonuses.add(Pass.millBonus(0, k).getItem());
                for (String id : Syl.passItems)
                  check(bonuses.contains(Mill.item(id)), "pass " + id);
                check(MillLoot.ITEMS.size() == 276, "registry");
                for (String id : MillLoot.ITEMS) {
                  int key = MillLoot.FIRST + MillLoot.ITEMS.indexOf(id);
                  boolean reachable = false;
                  for (int t = 0; t < Crates.types.length; t++) reachable |= Crates.visible(t, key);
                  check(reachable, "crate " + id);
                }

                var pass = new Pass(eco);
                pass.set(Pass.goal(95));
                for (int slot = 0; slot < 36; slot++)
                  p.getInventory().items.set(slot, new ItemStack(Items.DIRT, 64));
                check(pass.claim(51, 52) == 0, "full inventory");
                p.getInventory().clearContent();
                check(
                    pass.claim(51, 52) == 1
                        && pass.claim(51, 52) == 0
                        && Lucky.count(p, Syl.stack("syl_grapes")) == 1,
                    "unique bonus");
                var farm = core.offset(16, 0, 0);
                w.setBlockAndUpdate(farm, SylGarden.CORE.get().defaultBlockState());
                var field = (SylGarden.Field) w.getBlockEntity(farm);
                for (int k = 6; k < 16; k++) {
                  w.setBlockAndUpdate(
                      farm.east(),
                      ((BlockItem) Mill.item("machine_" + k)).getBlock().defaultBlockState());
                  check(
                      field.modules() && field.d.getBoolean("machine" + SylGarden.roles[k]),
                      "module " + k);
                }
                for (int i = 0; i < 5; i++)
                  w.setBlockAndUpdate(
                      farm.offset(i - 2, 0, -2),
                      ((BlockItem) Mill.item("machine_" + (6 + i))).getBlock().defaultBlockState());
                w.setBlockAndUpdate(
                    farm.south().below(),
                    net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState());
                field.use(p, Syl.stack("syl_fern"));
                check(field.d.getInt("crop") == 17, "fern");
                field.d.putLong(
                    "cropTime", System.currentTimeMillis() - SylFarm.duration(field.d, 17) * 2);
                field.tick(System.currentTimeMillis());
                check(field.d.getInt("store17") >= 2, "new harvest");
                var backup = field.saveWithoutMetadata();
                field.load(backup);
                check(field.d.getInt("store17") >= 2, "persistence");
                System.out.println("ALL MODELS rewards OK");
                p.connection.teleport(30, 17, 68, 157, 41);
                tick = 0;
                stage = 3;
              } catch (Throwable t) {
                t.printStackTrace();
                stage = 90;
              }
            });
      } else if (stage == 3 && tick >= 300) {
        mc.options.hideGui = true;
        save(mc, "panorama");
        server(mc, p -> p.connection.teleport(.5, 32, .5, 180, 90));
        tick = 0;
        stage++;
      } else if (stage == 4 && tick >= 125) {
        save(mc, "plan");
        mc.options.fov().set(53);
        server(mc, p -> p.connection.teleport(1, -58.7, 96.2, 0, 22));
        tick = 0;
        stage++;
      } else if (stage == 5 && tick >= 110) {
        save(mc, "workshop");
        server(mc, p -> p.connection.teleport(.5, -58.65, 97.65, 180, 19));
        tick = 0;
        stage++;
      } else if (stage == 6 && tick >= 50) {
        save(mc, "nursery");
        mc.options.hideGui = false;
        mc.setScreen(new Gallery());
        tick = 0;
        stage++;
      } else if (stage >= 7 && stage <= 9 && tick >= 15) {
        save(mc, "catalog-" + (stage - 6));
        tick = 0;
        stage++;
        if (stage == 10) {
          mc.setScreen(null);
          server(
              mc,
              p -> {
                p.setGameMode(GameType.CREATIVE);
                p.connection.teleport(.5, -43, 3.5, 180, 0);
              });
        }
      } else if (stage == 10 && tick >= 55) {
        server(
            mc,
            p -> {
              var elf =
                  p
                      .level()
                      .getEntitiesOfClass(Syl.Elf.class, p.getBoundingBox().inflate(10))
                      .stream()
                      .filter(a -> a.index() == 0)
                      .findFirst()
                      .orElseThrow();
              elf.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            });
        stage++;
        tick = 0;
      } else if (stage == 11 && mc.screen instanceof SylScreen s && tick >= 20) {
        s.openSheet(0);
        stage++;
        tick = 0;
      } else if (stage >= 12 && stage <= 14 && mc.screen instanceof SylScreen s && tick >= 20) {
        save(mc, "crops-" + (stage - 11));
        s.mouseClicked(s.ox + 810 * s.scale, s.oy + 260 * s.scale, 0);
        if (stage == 12) s.mouseClicked(s.ox + 50 * s.scale, s.oy + 260 * s.scale, 0);
        check(s.machinePage == (stage - 11) % 3 && s.focus == 10, "pages");
        if (stage == 14) {
          mc.setScreen(null);
          server(
              mc,
              p -> {
                var at = new net.minecraft.core.BlockPos(5, -60, 83);
                p.serverLevel().setBlockAndUpdate(at, SylGarden.CORE.get().defaultBlockState());
                p.getInventory().items.set(0, Syl.stack("machine_0"));
                p.connection.teleport(6.7, -60, 81.2, 24, 22);
              });
        }
        stage++;
        tick = 0;
      }
      if (stage == 15 && tick >= 210) {
        check(mc.player.getMainHandItem().is(Mill.item("machine_0")), "held generator");
        save(mc, "in-hand");
        System.out.println("GALLERY OK");
        stage++;
        mc.stop();
      }
      if (stage == 90 || tick > 1200) mc.stop();
    } catch (Throwable t) {
      t.printStackTrace();
      mc.stop();
    }
  }

  static class Gallery extends Screen {
    Gallery() {
      super(net.minecraft.network.chat.Component.literal("Catalogue"));
    }

    public void render(net.minecraft.client.gui.GuiGraphics g, int x, int y, float dt) {
      g.fillGradient(0, 0, width, height, 0xff152535, 0xff110c22);
      int part = stage - 7;
      g.drawCenteredString(
          font,
          "S T A R L I N G     •     Collection     " + (part + 1) + " / 3",
          width / 2,
          18,
          0xffffda8e);
      double size = Math.min(width / 12., (height - 44) / 8.);
      for (int i = 0; i < 96; i++) {
        int index = part * 96 + i;
        if (index >= MillLoot.ITEMS.size()) break;
        var item = Syl.stack(MillLoot.ITEMS.get(index));
        int xx = (int) ((width - size * 12) / 2 + size * (i % 12)),
            yy = (int) (36 + size * (i / 12));
        g.fill(xx + 1, yy + 1, xx + (int) size - 1, yy + (int) size - 1, 0x44425363);
        g.pose().pushPose();
        g.pose().translate(xx + 2, yy + 2, 0);
        float zoom = (float) (size - 4) / 16;
        g.pose().scale(zoom, zoom, 1);
        g.renderItem(item, 0, 0);
        g.pose().popPose();
      }
    }
  }

  static void server(
      Minecraft mc, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> f) {
    var srv = mc.getSingleplayerServer();
    srv.execute(() -> f.accept(srv.getPlayerList().getPlayers().get(0)));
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
