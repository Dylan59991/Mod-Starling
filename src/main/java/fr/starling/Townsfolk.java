package fr.starling;

import static fr.starling.VillageData.*;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

final class Townsfolk extends PathfinderMob {
  static final RegistryObject<EntityType<Townsfolk>> TYPE =
      Pets.entities.register(
          "townsfolk",
          () ->
              EntityType.Builder.of(Townsfolk::new, MobCategory.MISC)
                  .sized(.65f, 1.95f)
                  .fireImmune()
                  .noSave()
                  .noSummon()
                  .build("starling:townsfolk"));
  static final EntityDataAccessor<Integer> ROLE =
      SynchedEntityData.defineId(Townsfolk.class, EntityDataSerializers.INT);

  static void init() {}

  static AttributeSupplier attributes() {
    return Mob.createMobAttributes().build();
  }

  BlockPos home;

  int role() {
    return entityData.get(ROLE);
  }

  protected void defineSynchedData() {
    super.defineSynchedData();
    entityData.define(ROLE, 0);
  }

  Townsfolk(EntityType<? extends Townsfolk> type, Level w) {
    super(type, w);
    setNoAi(true);
    setInvulnerable(true);
    setPersistenceRequired();
    setNoGravity(true);
  }

  public boolean isPushable() {
    return false;
  }

  public boolean canBeLeashed(Player p) {
    return false;
  }

  public boolean canChangeDimensions() {
    return false;
  }

  public void push(double x, double y, double z) {}

  public void move(MoverType type, Vec3 shift) {}

  static void attend(Town t) {
    var w = t.getLevel();
    var hall = t.getBlockPos();
    if (!w.hasNearbyAlivePlayer(hall.getX(), hall.getY(), hall.getZ(), 72)) return;
    var local =
        w.getEntitiesOfClass(
            Townsfolk.class, new AABB(hall).inflate(55), npc -> hall.equals(npc.home));
    for (int i = 0; i < 15; i++) {
      if (!t.active(i)) continue;
      BlockPos post = i == 1 && t.job >= 0 ? t.plot(t.job) : t.plot(PEOPLE[i].post());
      int x = i == 1 ? 3 : i == 0 ? -2 : 1;
      var pos = t.offset(post, x, 0, i == 0 ? 1 : 4);
      if (!w.hasChunkAt(pos)) continue;
      Townsfolk npc = null;
      for (var prev : local) if (prev.role() == i) npc = prev;
      if (!w.getBlockState(pos).getCollisionShape(w, pos).isEmpty()
          || !w.getBlockState(pos.above()).getCollisionShape(w, pos.above()).isEmpty()) continue;
      boolean spawn = npc == null;
      if (spawn) {
        npc = TYPE.get().create(w);
        npc.home = hall;
        npc.entityData.set(ROLE, i);
        npc.setCustomName(Component.literal(PEOPLE[i].name() + " • " + PEOPLE[i].role()));
        npc.setCustomNameVisible(false);
      }
      if (!npc.blockPosition().equals(pos))
        npc.moveTo(pos, t.getBlockState().getValue(TownHall.FACING).toYRot(), 0);
      if (spawn) w.addFreshEntity(npc);
    }
  }

  public void tick() {
    super.tick();
    if (level().isClientSide || tickCount % 5 != 0) return;
    if (home == null
        || !level().hasChunkAt(home)
        || !(level().getBlockEntity(home) instanceof Town t)) {
      discard();
      return;
    }
    if (role() == 1 && t.job >= 0) swing(InteractionHand.MAIN_HAND);
    var p = level().getNearestPlayer(this, 6);
    if (p != null)
      setYRot((float) Math.toDegrees(Math.atan2(getZ() - p.getZ(), getX() - p.getX())) + 90);
  }

  @Override
  protected InteractionResult mobInteract(Player player, InteractionHand hand) {
    if (player instanceof ServerPlayer p
        && home != null
        && level().getBlockEntity(home) instanceof Town t
        && !p.isSpectator()) {
      t.open(
          p,
          this,
          0,
          role() == 0 && t.stage > 0 ? "Bienvenue • " + STAGES[t.stage] : PEOPLE[role()].tip());
    }
    return InteractionResult.sidedSuccess(level().isClientSide);
  }
}
