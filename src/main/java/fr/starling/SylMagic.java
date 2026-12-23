package fr.starling;

import static fr.starling.Syl.*;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling")
public final class SylMagic {
  static final String[] skills = {
    "Sève curative",
    "Régénération naturelle",
    "Fleur de vie",
    "Purification",
    "Souffle vital",
    "Renaissance",
    "Peau d’écorce",
    "Bouclier végétal",
    "Mur de racines",
    "Armure de mousse",
    "Sanctuaire naturel",
    "Bastion ancestral",
    "Esprit de la forêt",
    "Lien animal",
    "Appel du loup",
    "Communion",
    "Invocation du tréant",
    "Armée sylvestre",
    "Croissance accélérée",
    "Récolte abondante",
    "Racines vivantes",
    "Floraison magique",
    "Communion végétale",
    "Éveil de la forêt",
    "Épine empoisonnée",
    "Fouet de lianes",
    "Nuage toxique",
    "Explosion de spores",
    "Tempête de feuilles",
    "Colère de Sylvarëa"
  };
  static final String[] bosses = {"Malakar", "Arachnë", "Vaelthar"};
  static final String[] elements = {
    "Nature", "Feu", "Eau", "Glace", "Foudre", "Vent", "Terre", "Lumière", "Ombre", "Arcane"
  };
  static final String[] forms = {"Projectile", "Rayon", "Zone", "Aura"};
  static final String[] control = {
    "Poison", "Entrave", "Soins", "Invocation", "Renaissance", "Déflagration"
  };

  static String title(int level) {
    return level < 10
        ? "Elfe novice"
        : level < 20
            ? "Apprenti sylvestre"
            : level < 30
                ? "Elfe confirmé"
                : level < 40
                    ? "Maître des Cimes"
                    : level < 50
                        ? "Elfe ancestral"
                        : level < 75
                            ? "Seigneur de Sylvarëa"
                            : level < 100 ? "Élu de la forêt" : "Avatar de la nature";
  }

  static final String[] presets = {
    "Flèche sylvestre",
    "Prison de racines",
    "Pluie curative",
    "Lame lunaire",
    "Tornade de feuilles",
    "Explosion de cristaux",
    "Invocation ancestrale",
    "Tempête céleste",
    "Renaissance sylvestre",
    "Colère de Sylvarëa"
  };
  static final int[][] recipes = {
    {0, 0, 1, 1, 1, 0},
    {6, 2, 2, 2, 3, 1},
    {7, 2, 2, 2, 4, 2},
    {8, 0, 3, 4, 1, 5},
    {5, 2, 3, 3, 2, 5},
    {9, 2, 4, 2, 3, 5},
    {0, 3, 4, 2, 5, 3},
    {4, 2, 5, 4, 3, 5},
    {7, 3, 5, 2, 5, 4},
    {0, 2, 5, 5, 2, 5}
  };

  static int preset(int[] a) {
    for (int i = 0; i < recipes.length; i++) if (Arrays.equals(a, recipes[i])) return i;
    return -1;
  }

  static int cost(int[] a) {
    int p = preset(a);
    if (p >= 0) return new int[] {20, 35, 45, 50, 60, 75, 100, 120, 150, 200}[p];
    return 5 + 5 * a[2] + 5 * a[3] + 5 * a[4] + 5 * a[5] + 5 * a[1];
  }

  static boolean valid(int[] a) {
    if (a.length != 6) return false;
    int[] max = {9, 3, 5, 5, 5, 5};
    for (int i = 0; i < 6; i++)
      if (a[i] < 0 || a[i] > max[i] || (i >= 2 && i <= 4 && a[i] == 0)) return false;
    return a[2] + a[3] + a[4] <= 12
        && (!(a[5] == 3 || a[5] == 4) || a[1] == 3)
        && !(a[1] == 0 && a[5] == 2);
  }

  static String action(Economy e, int n, Network.Request r) {
    var d = data(e);
    int i = r.id();
    if (!d.getBoolean("elf")) return "Le rituel du temple est requis.";
    if (n == 7 && i >= 0 && i < 30) {
      int rank = d.getInt("rank" + i);
      if (r.op().equals("learn")
          && rank < 5
          && d.getInt("points") > 0
          && (i % 6 == 0 || d.getInt("rank" + (i - 1)) > 0)) {
        Pets.add(d, "points", -1);
        Pets.add(d, "rank" + i, 1);
      } else if (!r.op().equals("equip") || rank == 0)
        return "Point ou compétence précédente requis • 5 rangs maximum";
      d.putInt("skill", i);
      return skills[i] + " • équipé sur le sceptre";
    }
    if (n == 3) {
      if (r.op().equals("materials")) {
        if (!spend(e, 750)) return "750 $ requis";
        for (int j = 0; j < 6; j++) reward(e, "rune_" + j);
        reward(e, "spell_book");
        reward(e, "catalyst");
        return "Six runes, grimoire et catalyseur reçus";
      }
      if (i < 0 || i >= 12) return "Emplacement invalide";
      if (r.op().equals("write")) {
        if (!r.text().matches("[0-9](,[0-9]){5}")) return "Combinaison inconnue";
        int[] a = Arrays.stream(r.text().split(",")).mapToInt(Integer::parseInt).toArray();
        if (!valid(a))
          return "Budget de 12 • invocation et renaissance en aura • soin sans projectile";
        var fees = new ItemStack[8];
        for (int j = 0; j < 6; j++) fees[j] = stack("rune_" + j);
        fees[6] = stack("spell_book");
        fees[7] = stack("catalyst");
        if (d.contains("spell" + i) || !spend(e, 0, fees))
          return "Choisis une case vide et rassemble les huit composants.";
        d.putIntArray("spell" + i, a);
      } else if (!r.op().equals("equip") || !d.contains("spell" + i)) return "Case vide";
      d.putInt("skill", 30 + i);
      return "Sort lié au sceptre";
    }
    return "Talent indisponible";
  }

  static String challenge(Economy e, int i) {
    var p = e.p;
    var w = p.serverLevel();
    if (i < 0
        || i > 2
        || data(e).getInt("quest") < 11 + i
        || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL)
      return "Histoire incomplète ou difficulté paisible";
    if (combat(p)) return "Défi déjà en cours";
    var mob =
        java.util.List.of(SylGuardian.TREE, SylGuardian.SPIDER, SylGuardian.DRAGON)
            .get(i)
            .get()
            .create(w);
    mob.getPersistentData().putInt("sylBoss", i + 1);
    mob.setCustomName(net.minecraft.network.chat.Component.literal("§6" + bosses[i]));
    mob.setCustomNameVisible(true);
    for (int radius = 5; radius <= 10; radius++)
      for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
        var spot = p.blockPosition().relative(dir, radius);
        var pos = Vec3.atBottomCenterOf(spot);
        mob.moveTo(pos.x, pos.y, pos.z, 0, 0);
        if (!w.getBlockState(spot.below()).isSolid() || !w.noCollision(mob)) continue;
        mob.setTarget(p);
        if (w.addFreshEntity(mob)) return "Défi • " + bosses[i];
      }
    return "Libère une zone de combat près du pavillon.";
  }

  static boolean combat(ServerPlayer p) {
    return !p.level()
        .getEntitiesOfClass(
            Mob.class,
            p.getBoundingBox().inflate(48),
            m -> m.getPersistentData().contains("sylBoss") && m.isAlive())
        .isEmpty();
  }

  @SubscribeEvent
  public static void impact(ProjectileImpactEvent event) {
    if (event.getProjectile() instanceof AbstractArrow arrow
        && arrow.getOwner() instanceof ServerPlayer p) {
      if (event.getRayTraceResult() instanceof BlockHitResult h
          && p.distanceToSqr(h.getLocation()) >= 25
          && p.level().getBlockEntity(h.getBlockPos()) instanceof Post post
          && post.station == 39) advance(new Economy(p, "market"), 4);
      if (arrow.getPersistentData().contains("toxin")
          && event.getRayTraceResult() instanceof EntityHitResult hit) {
        if (hit.getEntity() instanceof Mob mob
            && mob instanceof Enemy
            && p.distanceTo(mob) <= arrow.getPersistentData().getInt("reach") + 1) {
          var tag = arrow.getPersistentData();
          if (tag.getInt("toxin") > 0) effect(mob, MobEffects.POISON, tag.getInt("toxin"), 1);
          if (tag.getInt("element") == 1) mob.setSecondsOnFire(4);
          if (tag.getInt("element") == 8) effect(mob, MobEffects.WITHER, 80, 0);
          if (tag.getInt("control") == 1) effect(mob, MobEffects.MOVEMENT_SLOWDOWN, 80, 10);
        } else {
          event.setImpactResult(ProjectileImpactEvent.ImpactResult.STOP_AT_CURRENT_NO_DAMAGE);
        }
      }
    }
  }

  @SubscribeEvent
  public static void harvest(BlockEvent.BreakEvent ev) {
    if (ev.getPlayer() instanceof ServerPlayer p
        && ev.getState().getBlock() instanceof net.minecraft.world.level.block.CropBlock crop
        && crop.isMaxAge(ev.getState())) {
      var d = read(p);
      if (crop == Blocks.WHEAT && d.getInt("quest") == 3) advance(new Economy(p, "market"), 3);
      if (d.getBoolean("elf")
          && p.getRandom().nextInt(100)
              < 25 + (d.getLong("yield") > p.level().getGameTime() ? 25 : 0))
        p.addItem(new ItemStack(crop.asItem()));
    }
  }

  static void effect(LivingEntity x, MobEffect m, int t, int l) {
    x.addEffect(new MobEffectInstance(m, t, l));
  }

  @SubscribeEvent
  public static void hurt(LivingHurtEvent ev) {
    if (ev.getEntity() instanceof ServerPlayer p) {
      var d = read(p);
      if (!d.getBoolean("elf")) return;
      if (ev.getSource().is(DamageTypeTags.IS_FIRE)) ev.setAmount(ev.getAmount() * 1.15f);
      if (ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
          && p.hasEffect(MobEffects.POISON)) ev.setAmount(ev.getAmount() * .70f);
      if (d.getInt("spec") == 2) ev.setAmount(ev.getAmount() * .90f);
    } else if (ev.getSource().getEntity() instanceof ServerPlayer p && read(p).getBoolean("elf")) {
      if (ev.getSource().getDirectEntity() instanceof AbstractArrow)
        ev.setAmount(ev.getAmount() * (read(p).getInt("spec") == 0 ? 1.35f : 1.2f));
      if (read(p).getInt("spec") == 3 && p.isCrouching()) ev.setAmount(ev.getAmount() * 1.4f);
    }
  }

  @SubscribeEvent
  public static void death(LivingDeathEvent ev) {
    if (ev.getEntity() instanceof ServerPlayer p) {
      var d = read(p);
      if (d.getLong("rebirth") > p.level().getGameTime()) {
        data(new Economy(p, "market")).remove("rebirth");
        ev.setCanceled(true);
        p.setHealth(p.getMaxHealth() * .5f);
        effect(p, MobEffects.DAMAGE_RESISTANCE, 80, 4);
      }
      return;
    }
    if (!(ev.getEntity() instanceof Enemy)
        || !(ev.getSource().getEntity() instanceof ServerPlayer p)) return;
    var d = read(p);
    if (d.isEmpty()) return;
    var e = new Economy(p, "market");
    int boss = ev.getEntity().getPersistentData().getInt("sylBoss");
    if (ev.getEntity() instanceof Spider) advance(e, 9);
    if (boss > 0) {
      advance(e, 10 + boss);
      reward(e, "crate_" + (boss + 2));
    }
    if (!d.getBoolean("elf")) return;
    Pets.add(d, "xp", boss > 0 ? 100 : 10);
    int level = d.getInt("class");
    if (d.getInt("xp") >= 100 && level < 100) {
      Pets.add(d, "xp", -100);
      Pets.add(d, "class", 1);
      Pets.add(d, "points", 1);
      if (++level % 10 == 0) reward(e, "crate_4");
      say(p, title(level) + " • " + level);
    } else if (level == 100 && d.getInt("xp") >= 100) {
      Pets.add(d, "xp", -100);
      Pets.add(d, "points", 1);
    }
  }

  @SubscribeEvent
  public static void mobs(LivingEvent.LivingTickEvent ev) {
    if (!(ev.getEntity() instanceof Mob m) || m.level().isClientSide) return;
    var tag = m.getPersistentData();
    if (tag.contains("sylUntil") && m.level().getGameTime() >= tag.getLong("sylUntil")) m.discard();
    int boss = tag.getInt("sylBoss");
    if (boss == 0 || m.tickCount % 80 != 0) return;
    var p = m.level().getNearestPlayer(m, 32);
    if (p == null) return;
    ((ServerLevel) m.level())
        .sendParticles(ParticleTypes.WITCH, m.getX(), m.getY() + 1, m.getZ(), 40, 2, 1, 2, .1);
    if (boss == 1) effect(p, MobEffects.MOVEMENT_SLOWDOWN, 55, 3);
    if (boss == 2) effect(p, MobEffects.POISON, 65, 1);
    if (boss == 3) p.setSecondsOnFire(3);
  }

  static final UUID SPEED = UUID.fromString("cefc7d40-6c47-4f98-a98a-43d2ef233761");

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent ev) {
    if (ev.phase != TickEvent.Phase.END
        || !(ev.player instanceof ServerPlayer p)
        || p.tickCount % 20 != 0) return;
    var d = read(p);
    if (!d.getBoolean("elf")) return;
    var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed.getModifier(SPEED) == null)
      speed.addTransientModifier(
          new AttributeModifier(
              SPEED, "Sylvarëa", .15, AttributeModifier.Operation.MULTIPLY_TOTAL));
    if (d.getInt("mana") < 200) {
      var store =
          p.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
      store.setDirty();
      d.putInt(
          "mana",
          Math.min(
              200,
              d.getInt("mana")
                  + (d.getInt("spec") == 4 ? 9 : 5)
                  + (p.tickCount % 80 == 0 ? 0 : 1)));
    }
  }

  static void cast(Economy e) {
    var d = data(e);
    var p = e.p;
    var w = p.serverLevel();
    int id = d.getInt("skill");
    int rank = d.getInt("rank" + id);
    int[] a = d.getIntArray("spell" + (id - 30));
    boolean custom = id >= 30;
    if (!d.getBoolean("elf") || (custom ? !valid(a) : rank == 0)) {
      say(p, "Lie une compétence ou un sort à ton sceptre.");
      return;
    }
    int power = custom ? a[2] : rank,
        range = custom ? 5 * a[3] : 6 + rank,
        time = custom ? 60 * a[4] : 80 + 40 * rank;
    int fee = custom ? cost(a) : 10 + id * 2 + power;
    long now = w.getGameTime();
    if (d.getLong("economy") > now) fee = fee * 3 / 4;
    if (d.getLong("cooldown") > now || d.getInt("mana") < fee) {
      say(p, "Recharge ou mana insuffisant • " + d.getInt("mana") + " / " + fee);
      return;
    }
    int skill =
        custom
            ? switch (a[5]) {
              case 0 -> a[1] == 0 ? 24 : 26;
              case 1 -> 20;
              case 2 -> 2;
              case 3 -> 16;
              case 4 -> 5;
              default -> 27;
            }
            : id;
    if (custom && preset(a) == 9) skill = 29;
    if (custom && a[1] == 0) skill = 24;
    if (skill == 5 && d.getLong("lifeCD") > now) {
      say(p, "Renaissance en recharge");
      return;
    }
    d.putLong("cooldown", now + 40 + fee);
    Pets.add(d, "mana", -fee);
    int level = power - 1, spec = d.getInt("spec");
    if (spec == 1) time += 60;
    if (spec == 3) effect(p, MobEffects.INVISIBILITY, 60, 0);
    if (spec == 0 && skill == 24) effect(p, MobEffects.MOVEMENT_SPEED, 60, 1);
    var pos = p.position();
    var area = p.getBoundingBox().inflate(range);
    var allies =
        w.getEntitiesOfClass(
            LivingEntity.class,
            area,
            x ->
                x == p
                    || x instanceof TamableAnimal t && t.isOwnedBy(p)
                    || x.getPersistentData().hasUUID("sylOwner")
                        && x.getPersistentData().getUUID("sylOwner").equals(p.getUUID()));
    var foes =
        w.getEntitiesOfClass(Mob.class, area, x -> x instanceof Enemy && p.hasLineOfSight(x));
    foes.sort(Comparator.comparingDouble(p::distanceToSqr));
    w.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y + 1, pos.z, 45, 1, 1, 1, .1);
    switch (skill) {
      case 0 -> p.heal(power * 3);
      case 1 -> effect(p, MobEffects.REGENERATION, time, level);
      case 2 -> {
        for (var x : allies) x.heal(power * 3);
      }
      case 3 ->
          p.getActiveEffects().stream()
              .map(MobEffectInstance::getEffect)
              .filter(m -> m.getCategory() == MobEffectCategory.HARMFUL)
              .toList()
              .forEach(p::removeEffect);
      case 4 -> effect(p, MobEffects.HEALTH_BOOST, time, level);
      case 5 -> {
        d.putLong("rebirth", now + time);
        d.putLong("lifeCD", now + 2400);
      }
      case 6 -> effect(p, MobEffects.DAMAGE_RESISTANCE, time, Math.min(3, level));
      case 7 -> effect(p, MobEffects.ABSORPTION, time, power);
      case 8, 20 -> {
        for (var x : foes) {
          effect(x, MobEffects.MOVEMENT_SLOWDOWN, time, 10);
          if (skill == 8) x.knockback(2, pos.x - x.getX(), pos.z - x.getZ());
        }
      }
      case 9 -> {
        effect(p, MobEffects.REGENERATION, time, 0);
        effect(p, MobEffects.ABSORPTION, time, level);
      }
      case 10, 11, 13, 15 -> {
        if (skill == 13 || skill == 15) Pets.progress(p, "feed", 30 * power);
        for (var x : allies) {
          effect(
              x,
              skill < 12 ? MobEffects.DAMAGE_RESISTANCE : MobEffects.DAMAGE_BOOST,
              time,
              Math.min(level, 3));
          if (skill == 11 || skill == 15) effect(x, MobEffects.REGENERATION, time, 1);
        }
      }
      case 12, 14, 16, 17 -> {
        int room = 4;
        for (var x : w.getAllEntities())
          if (x.getPersistentData().hasUUID("sylOwner")
              && x.getPersistentData().getUUID("sylOwner").equals(p.getUUID())) room--;
        for (int i = 0; i < Math.min(room, skill == 17 ? 4 : 1); i++) {
          Mob m = skill == 16 ? EntityType.IRON_GOLEM.create(w) : EntityType.WOLF.create(w);
          if (m instanceof Wolf wolf) wolf.tame(p);
          m.setCustomName(net.minecraft.network.chat.Component.literal(skills[skill]));
          m.moveTo(pos.x, pos.y, pos.z, 0, 0);
          m.getPersistentData().putLong("sylUntil", now + time);
          m.getPersistentData().putUUID("sylOwner", p.getUUID());
          if (!foes.isEmpty()) m.setTarget(foes.get(0));
          effect(m, MobEffects.DAMAGE_BOOST, time, spec == 5 ? power : level);
          w.addFreshEntity(m);
        }
      }
      case 18 -> {
        for (var q :
            net.minecraft.core.BlockPos.betweenClosed(
                p.blockPosition().offset(-power, -1, -power),
                p.blockPosition().offset(power, 1, power)))
          if (w.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.CropBlock c)
            c.growCrops(w, q, w.getBlockState(q));
      }
      case 19 -> d.putLong("yield", now + time);
      case 21 -> Crates.deliver(e, new ItemStack(Items.TORCHFLOWER_SEEDS, power));
      case 22 -> d.putLong("economy", now + time);
      case 23 -> {
        d.putLong("empower", now + time);
        effect(p, MobEffects.DAMAGE_BOOST, time, level);
      }
      case 24 -> {
        for (int shot = spec == 0 ? -1 : 0; shot <= (spec == 0 ? 1 : 0); shot++) {
          var arrow = new Arrow(w, p);
          arrow.getPersistentData().putInt("toxin", custom && a[5] != 0 ? 0 : time);
          arrow.getPersistentData().putInt("reach", range);
          arrow.getPersistentData().putInt("element", custom ? a[0] : 0);
          arrow.getPersistentData().putInt("control", custom ? a[5] : 0);
          arrow.setBaseDamage((2 + power) * 1.2);
          arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
          arrow.shootFromRotation(p, p.getXRot(), p.getYRot() + shot * 8, 0, 2, 0);
          w.addFreshEntity(arrow);
        }
      }
      default -> {
        int hits = 0;
        for (var x : foes) {
          double aim =
              x.getEyePosition().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle());
          if ((skill == 25 || custom && a[1] < 2) && aim < .94) continue;
          if (skill == 26) effect(x, MobEffects.POISON, time, level);
          if (custom)
            switch (a[0]) {
              case 1 -> x.setSecondsOnFire(power * 3);
              case 2, 3 -> effect(x, MobEffects.MOVEMENT_SLOWDOWN, time, level);
              case 4 -> {
                effect(x, MobEffects.GLOWING, time, 0);
                var bolt = EntityType.LIGHTNING_BOLT.create(w);
                bolt.moveTo(x.position());
                bolt.setVisualOnly(true);
                w.addFreshEntity(bolt);
              }
              case 5 -> x.knockback(power, pos.x - x.getX(), pos.z - x.getZ());
              case 6, 8 -> effect(x, MobEffects.WEAKNESS, time, level);
              case 7 -> p.heal(1);
              case 9 -> effect(x, MobEffects.WITHER, time, 0);
            }
          float damage =
              (power * 3 + (skill == 29 ? 20 : 3)) * (d.getLong("empower") > now ? 1.65f : 1.2f);
          x.hurt(w.damageSources().indirectMagic(p, p), damage);
          if (skill == 28) x.setSecondsOnFire(power);
          if (++hits >= 12 || skill == 25 || custom && a[1] == 0) break;
        }
      }
    }
    p.displayClientMessage(
        net.minecraft.network.chat.Component.literal(
            "§a"
                + (custom ? elements[a[0]] : skills[id])
                + " • "
                + d.getInt("mana")
                + " / 200 mana"),
        true);
  }
}
