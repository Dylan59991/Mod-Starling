package fr.starling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

class Santa extends Monster {
  static RegistryObject<EntityType<Santa>> type, elf, deer, gift;
  static final String[] loot = {
    "santa_hat", "santa_coat", "candy_cane", "xmas_gift", "xmas_essence", "santa_egg", "astral_cane"
  };

  static RegistryObject<EntityType<Santa>> make(String id, float w, float h) {
    return Pets.entities.register(
        id,
        () ->
            EntityType.Builder.of(Santa::new, MobCategory.MONSTER)
                .sized(w, h)
                .build("starling:" + id));
  }

  static void register(IEventBus bus) {
    gift = make("falling_gift", .8f, .8f);
    type = make("santa", 2, 4.6f);
    elf = make("elf", .55f, 1.3f);
    deer = make("reindeer", 1.3f, 1.9f);
    bus.addListener(Santa::attrs);
    for (String id : loot)
      Starling.items.put(
          id,
          Starling.ITEMS.register(
              id,
              () ->
                  switch (id) {
                    case "santa_hat", "santa_coat" ->
                        new Relics.Suit(
                            160,
                            id.endsWith("hat") ? ArmorItem.Type.HELMET : ArmorItem.Type.CHESTPLATE,
                            new Item.Properties());
                    case "candy_cane", "astral_cane" ->
                        new SwordItem(
                            Tiers.NETHERITE,
                            id.startsWith("astral") ? 14 : 8,
                            -2.3f,
                            new Item.Properties().rarity(Rarity.EPIC));
                    case "santa_egg" ->
                        new net.minecraftforge.common.ForgeSpawnEggItem(
                            type, 0xaa001e, 0xffeeee, new Item.Properties().rarity(Rarity.EPIC));
                    case "xmas_gift" ->
                        new Item(new Item.Properties()) {
                          public InteractionResultHolder<ItemStack> use(
                              Level level, Player player, InteractionHand hand) {
                            var s = player.getItemInHand(hand);
                            if (player instanceof ServerPlayer p) {
                              s.shrink(1);
                              var e = new Economy(p, "market");
                              Crates.key(e, 6, 1 + p.getRandom().nextInt(3));
                              Crates.egg(p, 1, 3);
                              p.sendSystemMessage(
                                  Component.literal("§6Cadeau • clés de Noël et 3 œufs de Noël"));
                            }
                            return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
                          }
                        };
                    default -> new Item(new Item.Properties());
                  }));
  }

  static void attrs(EntityAttributeCreationEvent e) {
    for (var t : java.util.List.of(type, elf, deer, gift)) {
      boolean boss = t == type;
      e.put(
          t.get(),
          Monster.createMonsterAttributes()
              .add(Attributes.MAX_HEALTH, boss ? 1000 : 20)
              .add(Attributes.FOLLOW_RANGE, 48)
              .add(Attributes.MOVEMENT_SPEED, boss ? .23 : .32)
              .add(Attributes.KNOCKBACK_RESISTANCE, boss ? 1 : 0)
              .add(Attributes.ATTACK_DAMAGE, boss ? 15 : 4)
              .build());
    }
  }

  final ServerBossEvent bar =
      new ServerBossEvent(
          Component.literal("Père Noël"),
          BossEvent.BossBarColor.RED,
          BossEvent.BossBarOverlay.PROGRESS);

  Santa(EntityType<? extends Santa> t, Level w) {
    super(t, w);
    if (boss()) setPersistenceRequired();
  }

  boolean boss() {
    return getType() == type.get();
  }

  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, true));
    targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
  }

  public void startSeenByPlayer(ServerPlayer p) {
    super.startSeenByPlayer(p);
    if (boss()) bar.addPlayer(p);
  }

  public void stopSeenByPlayer(ServerPlayer p) {
    super.stopSeenByPlayer(p);
    bar.removePlayer(p);
  }

  public boolean hurt(DamageSource s, float v) {
    return super.hurt(
        s, boss() && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR) ? v * .2f : v);
  }

  public boolean doHurtTarget(Entity a) {
    boolean hit = super.doHurtTarget(a);
    if (hit && a instanceof LivingEntity l && getType() != elf.get())
      l.knockback(1.6, getX() - a.getX(), getZ() - a.getZ());
    return hit;
  }

  public void tick() {
    if (getType() == gift.get()) {
      if (tickCount == 0) {
        setNoAi(true);
        setInvulnerable(true);
      }
      super.tick();
      if (level() instanceof ServerLevel world && tickCount > 40) {
        discard();
        world.explode(null, getX(), getY(), getZ(), 2.0f, Level.ExplosionInteraction.NONE);
      }
      return;
    }
    super.tick();
    if (!(level() instanceof ServerLevel w) || !isAlive()) return;
    var a = getTarget();
    if (!boss()) {
      if (tickCount > 600) discard();
      else if (a != null && getType() == deer.get() && tickCount % 45 == 0)
        setDeltaMovement(a.position().subtract(position()).normalize().scale(1.8).add(0, .15, 0));
      return;
    }
    float f = getHealth() / 1000;
    int phase = f > .7 ? 1 : f > .4 ? 2 : f > .1 ? 3 : 4;
    bar.setProgress(f);
    bar.setName(
        Component.literal(
            "Père Noël   •   Phase " + phase + "   •   " + (int) getHealth() + " PV"));
    getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(phase >= 3 ? .34 : .23);
    getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(phase == 4 ? 24 : 15);
    if (a == null) return;
    if (tickCount % 180 == 0)
      for (int s : new int[] {-1, 1}) {
        var m = (phase >= 3 ? deer : elf).get().create(w);
        m.moveTo(getX() + s * 2, getY(), getZ(), getYRot(), 0);
        m.setTarget(a);
        w.addFreshEntity(m);
      }
    if (phase < 2) return;
    if (tickCount % (phase == 4 ? 40 : 100) == 0) {
      w.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 2, getZ(), 280, 6, 2, 6, .07);
      for (Player p : w.players())
        if (distanceToSqr(p) < 144 && !p.isCreative() && !p.isSpectator()) {
          p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 65, 1));
          p.hurt(damageSources().mobAttack(this), phase == 4 ? 8 : 4);
        }
      for (int i = 0; i < (phase == 4 ? 5 : 1); i++) {
        var box = gift.get().create(w);
        box.moveTo(
            a.getX() + (i == 0 ? 0 : random.nextInt(9) - 4),
            a.getY() + 4,
            a.getZ() + (i == 0 ? 0 : random.nextInt(9) - 4),
            0,
            0);
        box.setNoAi(true);
        box.setInvulnerable(true);
        w.addFreshEntity(box);
      }
    }
  }

  public void die(DamageSource src) {
    if (boss() && !dead && src.getEntity() instanceof ServerPlayer p) {
      var e = new Economy(p, "market");
      Crates.all(e, 10);
      Crates.credit(e, "credits", 10000);
      Crates.credit(e, "money", 1000000);
      for (int j = 0; j < 5; j++)
        Crates.deliver(e, Crates.item(loot[j]).copyWithCount(j == 4 ? 12 : 1));
      p.sendSystemMessage(
          Component.literal(
              "§6Père Noël vaincu • 1 000 000 $, 10 000 crédits, 10 clés et 10 œufs de chaque"
                  + " type"));
    }
    super.die(src);
  }
}
