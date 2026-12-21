package fr.starling;

import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.*;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class Companion extends Entity {
  static final EntityDataAccessor<Integer> TINT =
      SynchedEntityData.defineId(Companion.class, EntityDataSerializers.INT);
  static final EntityDataAccessor<Integer> LOOK =
      SynchedEntityData.defineId(Companion.class, EntityDataSerializers.INT);
  ServerPlayer owner;
  static final EntityDataAccessor<Integer> OUTFIT =
      SynchedEntityData.defineId(Companion.class, EntityDataSerializers.INT);
  int slot, uid;

  public Companion(EntityType<? extends Companion> type, Level world) {
    super(type, world);
    noPhysics = true;
    setNoGravity(true);
    setInvulnerable(true);
  }

  protected void defineSynchedData() {
    entityData.define(LOOK, 0);
    entityData.define(TINT, 0);
    entityData.define(OUTFIT, 0);
  }

  protected void addAdditionalSaveData(CompoundTag n) {}

  protected void readAdditionalSaveData(CompoundTag n) {}

  public Packet<ClientGamePacketListener> getAddEntityPacket() {
    return NetworkHooks.getEntitySpawningPacket(this);
  }

  public boolean isPickable() {
    return true;
  }

  public boolean skipAttackInteraction(Entity e) {
    return true;
  }

  public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float a) {
    return false;
  }

  public boolean isIgnoringBlockTriggers() {
    return true;
  }

  void bind(CompoundTag a) {
    entityData.set(OUTFIT, Wardrobe.worn(a));
    entityData.set(TINT, a.getInt("tint"));
    uid = a.getInt("id");
    entityData.set(LOOK, a.getInt("n") + 65536 * Pets.grade(a));
    setCustomName(Component.literal(Pets.name(a) + " • " + Pets.level(a)));
  }

  public InteractionResult interact(Player player, InteractionHand hand) {
    if (level().isClientSide) return InteractionResult.SUCCESS;
    if (player != owner || owner.isSpectator()) return InteractionResult.FAIL;
    var a = Pets.lookup(Pets.state(owner).d, uid);
    if (a == null || !a.getBoolean("on")) return InteractionResult.FAIL;
    if (player.getItemInHand(hand).is(Pets.egg(7, 1).getItem())) {
      String msg = Pets.feed(owner, a);
      if (msg.startsWith("+"))
        owner
            .serverLevel()
            .sendParticles(ParticleTypes.HEART, getX(), getY() + 1, getZ(), 3, .2, .1, .2, 0);
      owner.displayClientMessage(Component.literal(msg), true);
    } else Pets.open(owner, 0, -1);
    return InteractionResult.CONSUME;
  }

  public void tick() {
    super.tick();
    if (level().isClientSide) {
      int g = entityData.get(LOOK) / 65536;
      if (g > 0 && tickCount % (12 - g * 2) == 0) {
        ParticleOptions particle =
            switch (g) {
              case 1 -> ParticleTypes.HAPPY_VILLAGER;
              case 2 -> ParticleTypes.END_ROD;
              case 3 -> ParticleTypes.ENTITY_EFFECT;
              default -> ParticleTypes.ENCHANT;
            };
        level()
            .addParticle(
                particle,
                getRandomX(.85),
                getY() + .6,
                getRandomZ(.85),
                g == 3 ? random.nextFloat() : 0,
                g == 3 ? random.nextFloat() : .025,
                g == 3 ? random.nextFloat() : 0);
      }
      return;
    }
    if (owner == null
        || owner.isRemoved()
        || owner.level() != level()
        || !owner.isAlive()
        || owner.isSpectator()) {
      discard();
      return;
    }
    double angle = owner.getYRot() * Math.PI / 180,
        side = slot % 2 == 0 ? 1.12 : -1.12,
        back = 1.15 + 1.15 * (slot / 2);
    var point =
        owner
            .position()
            .add(
                Math.sin(angle) * back + side * Math.cos(angle),
                0,
                side * Math.sin(angle) - Math.cos(angle) * back);
    for (int j = 0;
        j < 2 && !level().noCollision(this, getBoundingBox().move(point.subtract(position())));
        j++) point = point.add(0, 0.5, 0);
    if (!level().noCollision(this, getBoundingBox().move(point.subtract(position()))))
      point = owner.position().add(0, 1.9, 0);
    var d = point.subtract(position());
    if (d.lengthSqr() > 64) setPos(point);
    else if (d.lengthSqr() > .001) setPos(position().add(d.scale(.24)));
    float yaw =
        d.horizontalDistanceSqr() > .22
            ? (float) Math.toDegrees(Math.atan2(-d.x, d.z))
            : owner.getYRot();
    setYRot(Mth.rotLerp(.25f, getYRot(), yaw));
  }
}
