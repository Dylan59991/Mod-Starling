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
public class SylTest {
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
                var old = Economy.child(eco.user, "crates");
                old.putInt("found1_70", 2);
                check(
                    Crates.bank(eco)
                            .getInt("found1_" + (49 + MillLoot.ITEMS.indexOf("enchanted_flour")))
                        == 2,
                    "collection migrated");
                for (int[] design : SylMagic.recipes) check(SylMagic.valid(design), "preset");

                var d = Syl.data(eco);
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
                w.setDayTime(1000);
                var post = (Syl.Post) w.getBlockEntity(origin.offset(40, 26, 42));
                check(post.station == 0, "queen");
                var treasure = (Syl.Post) w.getBlockEntity(origin.offset(37, 27, 47));
                check(treasure.station == 16, "treasure");
                treasure.interact(p);
                check(treasure.taken, "claim");
                treasure.interact(p);
                check(Lucky.count(p, Syl.stack("crate_0")) == 1, "unique loot");
                eco.money(eco.user, 250000);
                var vault = Pets.state(p).d;
                var buy = new Network.Request(0, "buyCell", 23, 1, "");
                check(!Wardrobe.unlocked(vault, 23), "locked");
                var before = eco.user.getLong("money");
                Wardrobe.change(p, buy);
                Wardrobe.change(p, buy);
                check(
                    Wardrobe.unlocked(vault, 23)
                        && eco.user.getLong("money") == before - Wardrobe.price(23),
                    "duplicate");
                for (String name :
                    new String[] {
                      "mystery_egg",
                      "crate_3",
                      "lucky_0",
                      "prestige_egg_5",
                      "prism_egg",
                      "windmill_crate"
                    }) {
                  var s = Syl.stack(name).copyWithCount(3);
                  p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, s);
                  s.getItem().use(w, p, net.minecraft.world.InteractionHand.MAIN_HAND);
                  check(
                      s.getCount() == (name.equals("windmill_crate") ? 2 : 0), "physical " + name);
                }
                check(
                    Crates.bank(eco).getInt("k3") >= 3
                        && vault.getInt("vault13") == 3
                        && Lucky.data(eco).getInt("vault0") == 3,
                    "vaults");
                check(
                    Wardrobe.start(p, new Network.Request(0, "incubate", 22, 1, "0"))
                        .contains("indisponible"),
                    "locked start");
                Wardrobe.start(p, new Network.Request(0, "incubate", 23, 1, "0"));
                check(vault.getInt("queue23") == 1, "queue");
                check(LuckyContent.scroll(p, 2) && LuckyContent.scroll(p, 3), "scrolls");
                check(
                    SylMagic.valid(new int[] {1, 1, 1, 1, 1, 2})
                        && !SylMagic.valid(new int[] {1, 1, 5, 5, 5, 2}),
                    "spell validation");
                check(
                    !Syl.action(eco, 3, new Network.Request(0, "materials", 0, 0, ""))
                        .contains("reçus"),
                    "locked");
                d.putInt("rep", 1600);
                d.putBoolean("elf", true);
                d.putInt("points", 5);
                d.putInt("class", 5);
                d.putInt("mana", 200);
                Syl.action(eco, 7, new Network.Request(0, "learn", 0, 0, ""));
                check(d.getInt("rank0") == 1 && d.getInt("points") == 4, "druid");
                Syl.action(eco, 3, new Network.Request(0, "materials", 0, 0, ""));
                Syl.action(eco, 3, new Network.Request(0, "write", 0, 0, "0,1,2,2,2,0"));
                check(d.contains("spell0"), "spell");
                SylMagic.cast(eco);
                check(d.getInt("mana") < 200, "cast");
                Syl.action(eco, 15, new Network.Request(0, "egg", 0, 0, ""));
                Syl.action(eco, 15, new Network.Request(0, "hatchMount", 0, 0, ""));
                check(d.getLong("egg0") > System.currentTimeMillis(), "mount");
                for (int i = 0; i < 4; i++)
                  Syl.action(eco, 12, new Network.Request(0, "machine", i, 0, ""));
                p.addItem(new ItemStack(Items.WHEAT_SEEDS));
                Syl.action(eco, 12, new Network.Request(0, "plant", 0, 0, ""));
                SylFarm.update(d, System.currentTimeMillis() + 360000000L);
                check(
                    d.getInt("store0") == 9 * (8 * 3600000 / SylFarm.duration(d, 0)),
                    "offline cap");
                for (int i = 0; i < 8; i++) p.getInventory().items.set(i, Syl.stack("crate_" + i));
                p.getInventory().items.set(8, Syl.stack("windmill"));
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                p.teleportTo(.5, -42.9, 7.5);
                p.connection.teleport(.5, -42.9, 7.5, 180, 13);
                System.out.println("SYL TEST game logic, physical inventory and template OK");
                tick = 0;
                stage = 3;
              } catch (Throwable err) {
                err.printStackTrace();
                stage = 90;
              }
            });
      } else if (stage == 3 && tick < 160 && mc.screen instanceof LuckyScreen) {
        mc.setScreen(null);
      } else if (stage == 3 && tick >= 160) {
        save(mc, "cimes");
        server(
            mc,
            p -> {
              p.connection.teleport(-1.5, -43, 3.8, 180, 9);
            });
        stage++;
        tick = 0;
      } else if (stage == 4 && tick >= 40) {
        save(mc, "queen");
        server(
            mc,
            p -> {
              var list = p.level().getEntitiesOfClass(Syl.Elf.class, p.getBoundingBox().inflate(9));
              System.out.println("SYL TEST local elves " + list.size());
              var queen = list.stream().filter(m -> m.index() == 0).findFirst().orElseThrow();
              queen.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            });
        stage++;
        tick = 0;
      } else if (stage >= 5 && stage < 16 && mc.screen instanceof SylScreen s && tick >= 10) {
        save(mc, "syl-" + s.sheet);
        if (stage < 15) s.openSheet(stage - 5);
        else server(mc, p -> Pets.open(p, 12, 0));
        stage++;
        tick = 0;
      } else if (stage == 16 && mc.screen instanceof PetScreen s && s.tab == 12) {
        s.cell = 20;
        tick = 0;
        stage++;
      } else if (stage == 17 && tick >= 10) {
        save(mc, "incubators");
        server(
            mc,
            p -> {
              Crates.open(p, "home");
              Crates.handle(p, new Network.Request(0, "roll", 3, 1, ""));
            });
        stage++;
        tick = 0;
      } else if (stage == 18 && mc.screen instanceof CrateScreen c && c.sequence.fraction > .23) {
        save(mc, "opening");
        server(
            mc,
            p -> {
              Lucky.roll(new Economy(p, "market"), 0, 1);
              Lucky.open(p, 0, 0);
            });
        stage++;
        tick = 0;
      } else if (stage == 19
          && mc.screen instanceof LuckyScreen s
          && s.d.contains("sealed")
          && tick >= 22) {
        save(mc, "lucky-roll");
        server(mc, p -> CraftMastery.open(p));
        tick = 0;
        stage++;
      } else if (stage == 20 && mc.screen instanceof CraftScreen && tick >= 32) {
        save(mc, "mastery");
        System.out.println("SYL TEST interface OK");
        mc.setScreen(null);
        stage++;
        tick = 0;
        server(
            mc,
            p -> {
              p.connection.teleport(0, 19, 20, 180, 4);
              for (int i = 0; i < 3; i++) {
                var mob =
                    java.util.List.of(SylGuardian.TREE, SylGuardian.SPIDER, SylGuardian.DRAGON)
                        .get(i)
                        .get()
                        .create(p.level());
                mob.setNoGravity(true);
                mob.setNoAi(true);
                mob.moveTo(6 - i * 6, 18, 10, 0, 0);
                p.level().addFreshEntity(mob);
              }
            });
      } else if (stage == 21 && tick > 80) {
        save(mc, "guardians");
        stage++;
        tick = 0;
        server(
            mc,
            p -> {
              for (var boss :
                  p.level().getEntitiesOfClass(SylGuardian.class, p.getBoundingBox().inflate(64)))
                boss.discard();
              p.connection.teleport(.5, 20, 34, 180, 10);
              var m = Sky.TYPE.get().create(p.level());
              m.moveTo(.5, 20, 28, 0, 0);
              p.level().addFreshEntity(m);
              p.startRiding(m, true);
            });
      } else if (stage == 22 && tick > 15 && tick <= 30) {
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
      } else if (stage == 22 && tick > 70) {
        save(mc, "mount");
        check(mc.player.isPassenger(), "riding");
        System.out.println("SYL TEST entities OK");
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        stage++;
        tick = 0;
        server(
            mc,
            p -> {
              p.stopRiding();
              p.removeAllEffects();
              var world = p.serverLevel();
              var core = new net.minecraft.core.BlockPos(0, -60, 55);
              for (var q :
                  net.minecraft.core.BlockPos.betweenClosed(
                      core.offset(-4, -1, -4), core.offset(4, -1, 4)))
                world.setBlockAndUpdate(
                    q, net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState());
              for (int i = 0; i < 6; i++)
                world.setBlockAndUpdate(
                    i == 0 ? core : core.offset(i - 3, 0, -2),
                    ((BlockItem) Mill.item("machine_" + i)).getBlock().defaultBlockState());
              var f = (SylGarden.Field) world.getBlockEntity(core);
              f.use(p, new ItemStack(Mill.item("mana_crystal")));
              f.use(p, new ItemStack(Mill.item("mana_crystal")));
              f.use(p, new ItemStack(Mill.item("magic_crystal")));
              check(f.d.contains("cropTime"), "garden seeded");
              f.d.putLong(
                  "cropTime", System.currentTimeMillis() - SylFarm.duration(f.d, 5) * 19 / 10);
              f.tick(System.currentTimeMillis());
              check(f.d.getInt("store5") > 0, "physical harvest");
              p.connection.teleport(0, -57, 61, 180, 36);
              System.out.println("SYL TEST actual farm OK");
            });
      } else if (stage == 23 && tick > 100) {
        save(mc, "garden");
        mc.level.disconnect();
        var title = new TitleScreen();
        mc.clearLevel(title);
        mc.createWorldOpenFlows().loadLevel(title, WORLD);
        stage++;
        tick = 0;
      } else if (stage == 24 && mc.player != null && mc.screen == null && tick > 90) {
        stage++;
        server(
            mc,
            p -> {
              try {
                var eco = new Economy(p, "market");
                var d = Syl.data(eco);
                check(
                    d.getInt("quest") == 1 && d.contains("spell0") && d.getInt("rank0") == 1,
                    "saved quests, skills and spell");
                check(
                    Wardrobe.unlocked(Pets.state(p).d, 23)
                        && Pets.state(p).d.getInt("vault13") == 3,
                    "saved cell and eggs");
                check(Lucky.data(eco).getInt("vault0") == 2, "lucky stock");
                var garden =
                    (SylGarden.Field)
                        p.level().getBlockEntity(new net.minecraft.core.BlockPos(0, -60, 55));
                check(garden.d.getInt("store5") > 0, "stored harvest");
                System.out.println("SYL TEST reload OK");
              } finally {
                mc.execute(mc::stop);
              }
            });

        stage = 100;
      }
      if (stage == 90 || tick > 2500) {
        System.out.println("SYL TEST failed stage " + stage);
        mc.stop();
      }
    } catch (Throwable ex) {
      ex.printStackTrace();
      mc.stop();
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
