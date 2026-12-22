package fr.starling;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A small visible group represents the population. Never force-load distant plots. */
@Mod.EventBusSubscriber(modid = "starling")
final class VillageLife {
  static final String HOME = "StarlingTown";
  static final String RUNE = "StarlingRune";

  static void tick(Town t) {
    var w = (ServerLevel) t.getLevel();
    var home = t.getBlockPos();
    if (!w.hasNearbyAlivePlayer(home.getX(), home.getY(), home.getZ(), 48)) return;
    var area = new AABB(home).inflate(55);
    var locals = w.getEntitiesOfClass(Villager.class, area, e -> belongs(e, home));
    int residents = Math.min(8, t.settlers) + (t.stage >= 7 ? 1 : 0);
    if (locals.size() < residents) {
      boolean noble = t.stage >= 7 && locals.stream().noneMatch(n -> n.getTags().contains("court"));
      var pos = t.offset(t.plot(noble ? 28 : 1), 0, 0, 4);
      if (w.hasChunkAt(pos)) {
        var npc = EntityType.VILLAGER.create(w);
        npc.moveTo(pos, 0, 0);
        npc.setVillagerData(
            npc.getVillagerData()
                .setProfession(
                    noble ? VillagerProfession.CARTOGRAPHER : VillagerProfession.FARMER));
        npc.setCustomName(Component.literal(noble ? "Émissaire royal" : "Habitant de Starling"));
        if (noble) npc.addTag("court");
        npc.getPersistentData().putLong(HOME, home.asLong());
        npc.restrictTo(home, 26);
        npc.setPersistenceRequired();
        if (w.noCollision(npc)) w.addFreshEntity(npc);
      }
    } else if (locals.size() > residents)
      locals.stream()
          .filter(n -> !n.getTags().contains("court"))
          .findFirst()
          .ifPresent(Entity::discard);
    if (t.ranks[12] == 0 || !w.isDay() || t.clock < t.caravan) return;
    var spot = t.offset(t.plot(12), 0, 0, 4);
    if (!w.hasChunkAt(spot)
        || !w.getEntitiesOfClass(WanderingTrader.class, area, e -> belongs(e, home)).isEmpty())
      return;
    var trader = EntityType.WANDERING_TRADER.create(w);
    trader.moveTo(spot, 0, 0);
    trader.finalizeSpawn(w, w.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null, null);
    trader.setDespawnDelay(4800);
    trader.setWanderTarget(home);
    trader.setCustomName(Component.literal("Caravane de Dorian"));
    trader.getPersistentData().putLong(HOME, home.asLong());
    if (!w.noCollision(trader) || !w.addFreshEntity(trader)) return;
    t.caravan = t.clock + 900;
    for (int x : new int[] {-2, 2}) {
      var llama = EntityType.TRADER_LLAMA.create(w);
      llama.moveTo(t.offset(spot, x, 0, 0), 0, 0);
      if (w.noCollision(llama) && w.addFreshEntity(llama)) llama.setLeashedTo(trader, true);
    }
  }

  static boolean belongs(Entity e, BlockPos home) {
    var data = e.getPersistentData();
    return data.contains(HOME) && data.getLong(HOME) == home.asLong();
  }

  @SubscribeEvent
  public static void victory(LivingDeathEvent e) {
    var mob = e.getEntity();
    if (mob.level() instanceof ServerLevel w && mob.getTags().contains("starling_bandit")) {
      var pos = BlockPos.of(mob.getPersistentData().getLong(HOME));
      if (w.hasChunkAt(pos) && w.getBlockEntity(pos) instanceof Town town) {
        town.xp += 225;
        town.coins += 120;
        town.setChanged();
      }
    }
  }

  @SubscribeEvent
  public static void rune(LivingHurtEvent event) {
    if (!(event.getSource().getDirectEntity() instanceof net.minecraft.server.level.ServerPlayer p))
      return;
    var weapon = p.getMainHandItem();
    if (weapon.hasTag()
        && weapon.getTag().contains(RUNE)
        && event.getEntity() instanceof net.minecraft.world.entity.monster.Monster) {
      event.setAmount(event.getAmount() + weapon.getTag().getInt(RUNE));
    }
  }
}
