package fr.starling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

final class SiegeLord extends Monster {
  static final RegistryObject<EntityType<SiegeLord>> TYPE =
      Pets.entities.register(
          "siege_lord",
          () ->
              EntityType.Builder.of(SiegeLord::new, MobCategory.MONSTER)
                  .sized(1.2f, 2.95f)
                  .fireImmune()
                  .noSummon()
                  .build("starling:siege_lord"));
  static final EntityDataAccessor<Integer> KIND =
      SynchedEntityData.defineId(SiegeLord.class, EntityDataSerializers.INT);

  static void init() {}

  static AttributeSupplier attributes() {
    return Monster.createMonsterAttributes()
        .add(Attributes.MOVEMENT_SPEED, .26)
        .add(Attributes.FOLLOW_RANGE, 42)
        .add(Attributes.KNOCKBACK_RESISTANCE, .75)
        .build();
  }

  BlockPos home = BlockPos.ZERO;
  final ServerBossEvent bar =
      new ServerBossEvent(
          Component.empty(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

  int kind() {
    return entityData.get(KIND);
  }

  void kind(int i) {
    entityData.set(KIND, i);
  }

  protected void defineSynchedData() {
    super.defineSynchedData();
    entityData.define(KIND, 0);
  }

  SiegeLord(EntityType<? extends SiegeLord> type, Level w) {
    super(type, w);
  }

  protected void registerGoals() {
    goalSelector.addGoal(1, new FloatGoal(this));
    goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
    targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  public void startSeenByPlayer(ServerPlayer p) {
    super.startSeenByPlayer(p);
    bar.addPlayer(p);
  }

  public void stopSeenByPlayer(ServerPlayer p) {
    super.stopSeenByPlayer(p);
    bar.removePlayer(p);
  }

  public void addAdditionalSaveData(CompoundTag n) {
    super.addAdditionalSaveData(n);
    n.putLong("Town", home.asLong());
    n.putInt("Variant", kind());
  }

  public void readAdditionalSaveData(CompoundTag n) {
    super.readAdditionalSaveData(n);
    home = BlockPos.of(n.getLong("Town"));
    kind(n.getInt("Variant"));
  }

  public void tick() {
    super.tick();
    if (!(level() instanceof ServerLevel w) || !isAlive()) return;
    bar.setName(getDisplayName());
    bar.setProgress(getHealth() / getMaxHealth());
    if (!home.closerToCenterThan(position(), 22)) moveTo(home.offset(5, 0, 5), 0, 0);
    if (tickCount % 120 != 0 || getTarget() == null) return;
    var victim = getTarget();
    w.sendParticles(ParticleTypes.WITCH, getX(), getY() + 1, getZ(), 30, 1, 1, 1, .05);
    switch (kind()) {
      case 0 -> addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 2));
      case 1 -> {
        if (distanceTo(victim) < 7) {
          victim.hurt(damageSources().mobAttack(this), 6);
          victim.push(0, .8, 0);
        }
      }
      case 2 -> {
        victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 65, 0));
        heal(3);
      }
      case 3 -> {
        if (hasLineOfSight(victim)) {
          victim.setSecondsOnFire(3);
          victim.hurt(damageSources().magic(), 5);
        }
      }
    }
  }

  @Override
  public void die(DamageSource source) {
    if (!dead
        && level() instanceof ServerLevel w
        && w.hasChunkAt(home)
        && w.getBlockEntity(home) instanceof Town t
        && getUUID().equals(t.boss)) {
      int i = kind();
      t.boss = null;
      t.xp += 1500 * (i + 1);
      t.coins += 3000 * (i + 1);
      t.defeated |= 1 << i;
      t.add(8, 8 * (i + 1));
      t.setChanged();
      spawnAtLocation(
          new ItemStack(
              new Item[] {Items.EMERALD, Items.AMETHYST_BLOCK, Items.DIAMOND, Items.NETHER_STAR}[i],
              1 + i));
      spawnAtLocation(new ItemStack(Mill.item("windmill_crate"), 1 + i));
      spawnAtLocation(
          new ItemStack(
              Mill.item(
                  new String[] {"royal_banner", "arcane_gear", "royal_seal", "village_heart"}[i])));
    }
    super.die(source);
  }
}
