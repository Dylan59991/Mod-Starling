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
public class SylWorldTest {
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
                "Test" + System.currentTimeMillis(),
                new LevelSettings(
                    "Vérification",
                    GameType.CREATIVE,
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
                            new net.minecraft.resources.ResourceLocation("starling:sylvarea")));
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
                System.out.println("FOUND SYL " + found.getFirst());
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
                        start.getPieces().get(0).getBoundingBox().minY() + 26,
                        center.getZ());

                int posts = 0, caches = 0;
                for (var xyz :
                    net.minecraft.core.BlockPos.betweenClosed(
                        pos.offset(-41, -16, -41), pos.offset(41, 1, 41))) {
                  if (level.getBlockEntity(xyz) instanceof Syl.Post station) {
                    if (station.station < 16) posts++;
                    else if (station.station < 36) caches++;
                  }
                }
                check(posts == 16 && caches == 20, "natural placement " + posts + " / " + caches);
                p.setGameMode(GameType.SPECTATOR);
                p.teleportTo(level, pos.getX() + 35, pos.getY() + 60, pos.getZ() + 83, 157, 31);
                level.setDayTime(3500);
                System.out.println(
                    "SYL WORLD OK " + pos + " " + posts + " posts, " + caches + " caches");
                tick = 0;
                stage = 3;
              } catch (Throwable err) {
                err.printStackTrace();
                stage = 90;
              }
            });
      } else if (stage == 3 && tick >= 460) {
        save(mc, "full-syl");
        serverView(mc);
        stage++;
        tick = 0;
      }
      if (stage == 4 && tick >= 140) {
        save(mc, "top-syl");
        mc.stop();
        stage++;
      }
      if (stage == 90 || tick > 2500) mc.stop();
    } catch (Throwable ex) {
      ex.printStackTrace();
      mc.stop();
    }
  }

  static void serverView(Minecraft mc) {
    var server = mc.getSingleplayerServer();
    server.execute(
        () -> {
          var p = server.getPlayerList().getPlayers().get(0);
          p.serverLevel().setDayTime(1700);
          p.connection.teleport(p.getX() - 35, p.getY() + 42, p.getZ() - 83, 180, 90);
        });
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
