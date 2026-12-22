package fr.starling;

import static fr.starling.VillageData.*;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;

final class VillageBattle {
  static final String ALLY = "starling_guard";

  static String summon(Town t, ServerPlayer p, int i) {
    var w = p.serverLevel();
    if (t.stage + 1 < DANGER[i]) return "Niveau " + DANGER[i] + " requis.";
    if (w.getDifficulty() == Difficulty.PEACEFUL) return "Les sièges nécessitent des monstres.";
    if (t.boss != null && w.getEntity(t.boss) != null) return "Un siège est déjà en cours.";
    var e = SiegeLord.TYPE.get().create(w);
    e.home = t.getBlockPos();
    e.kind(i);
    e.setCustomName(Component.literal(BOSS[i] + " • " + TITLE[i]));
    e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80 + 60 * i);
    e.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5 + i * 2);
    e.setHealth(e.getMaxHealth());
    e.setPersistenceRequired();
    var pos = t.offset(e.home, 5, 0, 5);
    e.moveTo(pos, 0, 0);
    if (!w.noCollision(e) || !w.addFreshEntity(e)) return "Dégage la place devant la mairie.";
    e.setTarget(p);
    t.boss = e.getUUID();
    for (int n = 0; n <= i; n++) bandit(t, 5 + 2 * n);
    return BOSS[i] + " attaque la place de la mairie !";
  }

  static void bandit(Town t, int x) {
    var w = (ServerLevel) t.getLevel();
    var enemy = EntityType.PILLAGER.create(w);
    enemy.moveTo(t.offset(t.getBlockPos(), x, 0, 5), 0, 0);
    enemy.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
    enemy.addTag("starling_bandit");
    enemy.getPersistentData().putLong(VillageLife.HOME, t.getBlockPos().asLong());
    if (w.noCollision(enemy)) w.addFreshEntity(enemy);
  }

  static void patrol(Town t) {
    var w = (ServerLevel) t.getLevel();
    var home = t.getBlockPos();
    if (!w.hasNearbyAlivePlayer(home.getX(), home.getY(), home.getZ(), 48)) return;
    int max = Math.min(5, t.guards) + (t.known(10) ? 1 : 0) + (t.stage >= 8 ? 1 : 0);
    var area = new AABB(home).inflate(45);
    int count = w.getEntitiesOfClass(IronGolem.class, area, g -> g.getTags().contains(ALLY)).size();
    if (count < max) {
      IronGolem guard = EntityType.IRON_GOLEM.create(w);
      guard.moveTo(t.offset(home, -4 + count, 0, 5), 0, 0);
      guard.setPlayerCreated(true);
      guard.addTag(ALLY);
      guard.setPersistenceRequired();
      guard.restrictTo(home, 25);
      guard.setCustomName(
          Component.literal(count < t.guards ? "Sentinelle de Garrick" : "Golem royal"));
      if (w.noCollision(guard)) w.addFreshEntity(guard);
    }
    if (t.clock % 1200 == 0 && t.stage >= 4 && w.getDifficulty() != Difficulty.PEACEFUL) {
      for (int j = 0; j <= t.stage / 3; j++) bandit(t, 5 + 2 * j);
      for (var p : w.players())
        if (home.closerToCenterThan(p.position(), 48))
          p.displayClientMessage(
              Component.literal("§cGarrick • Des bandits sur la place !"), false);
    }
    for (var enemy :
        w.getEntitiesOfClass(Pillager.class, area, e -> e.getTags().contains("starling_bandit"))) {
      if (t.guards > 0) enemy.hurt(w.damageSources().generic(), t.guards * (t.known(8) ? 2 : 1));
      if (enemy.isAlive() && enemy.getHealth() <= 12 && t.prisoners < t.ranks[26] * 4) {
        t.prisoners++;
        t.coins += 100;
        enemy.discard();
        t.xp += 250;
      } else if (enemy.isAlive()) t.health = Town.percent(t.health - 2);
    }
  }
}
