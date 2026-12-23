package fr.starling;

import static fr.starling.Syl.*;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

final class Sky extends PathfinderMob {
  static final RegistryObject<EntityType<Sky>> TYPE =
      Pets.entities.register(
          "sky_mount",
          () ->
              EntityType.Builder.of(Sky::new, MobCategory.MISC)
                  .sized(1.45f, 1.3f)
                  .noSave()
                  .noSummon()
                  .clientTrackingRange(10)
                  .updateInterval(1)
                  .build("starling:sky_mount"));
  static final EntityDataAccessor<Integer> KIND =
      SynchedEntityData.defineId(Sky.class, EntityDataSerializers.INT);
  static final String[] names = {
    "Aigle royal",
    "Hibou ancestral",
    "Cerf céleste",
    "Griffon des Cimes",
    "Dragon lunaire",
    "Dragon de Sylve",
    "Phénix ancestral",
    "Dragon céleste"
  };
  static final int[] delay = {30, 60, 120, 180, 720, 1440, 2880, 4320},
      speed = {18, 20, 22, 25, 28, 30, 36, 40};

  static void init() {}

  Sky(EntityType<? extends Sky> type, Level w) {
    super(type, w);
    setNoAi(true);
    setNoGravity(true);
    setPersistenceRequired();
  }

  protected void defineSynchedData() {
    super.defineSynchedData();
    entityData.define(KIND, 0);
  }

  int index() {
    return entityData.get(KIND) % 8;
  }

  static String action(Economy e, Network.Request r) {
    var d = data(e);
    int k = r.id();
    if (k < 0 || k >= 8) return "Inconnue";
    String level = "ride" + k, egg = "egg" + k;
    int l = d.getInt(level);
    long now = System.currentTimeMillis();
    switch (r.op()) {
      case "egg":
        if (!spend(e, (k + 1) * 1500)) return "Solde insuffisant";
        reward(e, "mount_" + k);
        return "Œuf reçu • lance l’incubation";
      case "breed":
        if (l < 10
            || d.getInt("ride" + r.qty()) < 10
            || k == r.qty()
            || r.qty() < 0
            || r.qty() > 7
            || !spend(e, 0, stack("dragon_fruit")))
          return "Deux espèces niveau 10 et un fruit du dragon requis";
        reward(e, "mount_" + (e.p.getRandom().nextBoolean() ? k : r.qty()));
        return "Œuf de la lignée obtenu";
      case "hatchMount":
        if (l > 0) return "Déjà éclos";
        if (!d.contains(egg)) {
          if (!spend(e, 0, stack("mount_" + k))) return "Œuf manquant";
          d.putLong(egg, now + delay[k] * 60000L);
          return "Incubation lancée";
        }
        if (now < d.getLong(egg)) return "Incubation en cours";
        d.putInt(level, 1);
        d.remove(egg);
        d.putInt("selectedMount", k);
        reward(e, "syl_whistle");
        return names[k] + " • utilise le sifflet à l’extérieur";
      case "selectMount":
        if (l > 0) {
          d.putInt("selectedMount", k);
          return names[k] + " • sélectionnée";
        }
        break;
      case "train":
        if (l == 0 || l >= 100 || !spend(e, l * 100))
          return "Éclosion, niveau ou solde insuffisant";
        Pets.add(d, level, 1);
        return "Niveau " + (l + 1);
      case "gear":
        int slot = r.qty();
        if (slot < 0 || slot >= 5 || l == 0) return "Équipement indisponible";
        String key = "gear" + k + "." + slot;
        if (d.getBoolean(key)) return "Déjà équipé";
        if (!spend(e, 0, stack("gear_" + slot)) && !spend(e, 1000))
          return "Pièce ou 1 000 $ requis";
        d.putBoolean(key, true);
        return "Équipé";
    }
    return "Fais éclore ton œuf";
  }

  static void call(Economy e) {
    var d = data(e);
    var p = e.p;
    int k = d.getInt("selectedMount");
    if (p.isPassenger()
        || d.getInt("ride" + k) == 0
        || p.level().dimension() != Level.OVERWORLD
        || !p.level().canSeeSky(p.blockPosition())
        || SylMagic.combat(p)) {
      say(p, "Vol interdit • choisis une monture et rejoins le ciel dégagé hors combat.");
      return;
    }
    var m = TYPE.get().create(p.level());
    m.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
    m.entityData.set(KIND, k + (d.getBoolean("gear" + k + ".4") ? 8 : 0));
    m.setCustomName(Component.literal(names[k]));
    m.setHealth(m.getMaxHealth());
    m.setNoGravity(true);
    p.level().addFreshEntity(m);
    if (!p.startRiding(m, true)) m.discard();
  }

  public void travel(Vec3 input) {} // The integrated server moves the mount once per tick.

  int flight;

  public void tick() {
    super.tick();
    if (level().isClientSide) return;
    if (!(getFirstPassenger() instanceof ServerPlayer p)) {
      discard();
      return;
    }
    int k = index();
    var d = read(p);
    int l = d.getInt("ride" + k);
    if (flight++ % 20 == 0) {
      if (SylMagic.combat(p)
          || flight > 20 * (80 + 20 * k + l + (d.getBoolean("gear" + k + ".3") ? 60 : 0))) {
        discard();
        return;
      }
      p.displayClientMessage(
          Component.literal(
              "§6"
                  + names[k]
                  + " • Niv. "
                  + l
                  + " • "
                  + (int) (getDeltaMovement().length() * 20)
                  + " blocs/s • Maj pour descendre"),
          true);
    }
    if (flight % 600 == 0 && l < 100) {
      var save = data(new Economy(p, "market"));
      Pets.add(save, "ride" + k, 1);
      Pets.add(save, "bond" + k, 1);
    }
    setYRot(p.getYRot());
    double velocity = (speed[k] + l * .04 + (d.getBoolean("gear" + k + ".0") ? 2 : 0)) / 20;
    var motion =
        getDeltaMovement()
            .lerp(
                p.getLookAngle().scale(velocity),
                .12 + l * .002 + (d.getBoolean("gear" + k + ".2") ? .12 : 0));
    if (getY() >= level().getMaxBuildHeight() && motion.y > 0)
      motion = new Vec3(motion.x, 0, motion.z);
    setDeltaMovement(motion);
    move(MoverType.SELF, motion);
    p.fallDistance = 0;
  }

  public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float v) {
    return super.hurt(
        s,
        getFirstPassenger() instanceof ServerPlayer p && read(p).getBoolean("gear" + index() + ".1")
            ? v * .5f
            : v);
  }

  public void removePassenger(Entity e) {
    super.removePassenger(e);
    if (e instanceof ServerPlayer p)
      SylMagic.effect(p, net.minecraft.world.effect.MobEffects.SLOW_FALLING, 400, 0);
  }
}
