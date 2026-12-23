package fr.starling;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.RegistryObject;

final class SylGuardian extends Monster {
  static final RegistryObject<EntityType<SylGuardian>> TREE = type("malakar", 1.9f, 3.8f),
      SPIDER = type("arachne", 3.4f, 1.8f),
      DRAGON = type("vaelthar", 2.5f, 3);

  static RegistryObject<EntityType<SylGuardian>> type(String name, float width, float height) {
    return Pets.entities.register(
        name,
        () ->
            EntityType.Builder.of(SylGuardian::new, MobCategory.MONSTER)
                .sized(width, height)
                .fireImmune()
                .build("starling:" + name));
  }

  static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
    bus.addListener(SylGuardian::attrs);
  }

  static void attrs(EntityAttributeCreationEvent ev) {
    int i = 0;
    for (var id : java.util.List.of(TREE, SPIDER, DRAGON)) {
      ev.put(
          id.get(),
          Monster.createMonsterAttributes()
              .add(Attributes.MAX_HEALTH, 160 + 120 * i)
              .add(Attributes.MOVEMENT_SPEED, i == 1 ? .34 : .24)
              .add(Attributes.ATTACK_DAMAGE, 7 + i * 2)
              .add(Attributes.KNOCKBACK_RESISTANCE, .8)
              .add(Attributes.FOLLOW_RANGE, 44)
              .build());
      i++;
    }
  }

  final ServerBossEvent bar;

  SylGuardian(EntityType<? extends SylGuardian> t, Level w) {
    super(t, w);
    setPersistenceRequired();
    getPersistentData().putInt("sylBoss", index() + 1);
    bar =
        new ServerBossEvent(
            Component.literal(SylMagic.bosses[index()]),
            index() == 2 ? BossEvent.BossBarColor.GREEN : BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.PROGRESS);
  }

  int index() {
    return getType() == TREE.get() ? 0 : getType() == SPIDER.get() ? 1 : 2;
  }

  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, true));
    targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  public void startSeenByPlayer(ServerPlayer p) {
    super.startSeenByPlayer(p);
    bar.addPlayer(p);
  }

  public void stopSeenByPlayer(ServerPlayer p) {
    super.stopSeenByPlayer(p);
    bar.removePlayer(p);
  }

  public void tick() {
    super.tick();
    if (!level().isClientSide) {
      bar.setProgress(getHealth() / getMaxHealth());
      if (index() == 2 && getTarget() != null && tickCount % 50 == 0) {
        var v = getTarget().position().subtract(position()).normalize();
        setDeltaMovement(v.x * .6, .5, v.z * .6);
      }
    }
  }
}
