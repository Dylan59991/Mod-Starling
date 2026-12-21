package fr.starling;

import static fr.starling.LuckRules.*;
import static fr.starling.Lucky.*;

import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling")
public class LuckyEffects {
  static boolean arena(ServerPlayer p) {
    return get().allowed(p)
        && get().in(p, get().arenas, p.getBlockX(), p.getBlockZ(), 10)
        && p.level().getDifficulty() != Difficulty.PEACEFUL
        && p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
  }

  static boolean safe(ServerPlayer p, BlockPos at) {
    ServerLevel w = p.serverLevel();
    return w.hasChunkAt(at)
        && w.getWorldBorder().isWithinBounds(at)
        && w.mayInteract(p, at)
        && !get().in(p, get().protectedZones, at.getX(), at.getZ(), -2)
        && w.getBlockState(at.below()).isFaceSturdy(w, at.below(), Direction.UP)
        && !w.getBlockState(at.below()).is(Blocks.MAGMA_BLOCK)
        && !w.getBlockState(at.below()).is(Blocks.CAMPFIRE)
        && !w.getBlockState(at.below()).is(Blocks.SOUL_CAMPFIRE)
        && w.isEmptyBlock(at)
        && w.isEmptyBlock(at.above())
        && w.isEmptyBlock(at.above(2));
  }

  static boolean summon(ServerPlayer p, boolean mimic, boolean trial) {
    if (!arena(p)) return false;
    var w = p.serverLevel();
    if (w.getEntitiesOfClass(
                Mob.class, p.getBoundingBox().inflate(20), m -> m.getTags().contains("lb_event"))
            .size()
        >= 6) return false;
    for (int i = 0; i < 20; i++) {
      var at =
          p.blockPosition().offset(p.getRandom().nextInt(11) - 5, 0, p.getRandom().nextInt(11) - 5);
      if (!safe(p, at) || at.distSqr(p.blockPosition()) < 5) continue;
      Mob mob = mimic ? EntityType.HUSK.create(w) : EntityType.ZOMBIE.create(w);
      if (mob == null) return false;
      mob.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5);
      mob.setCustomName(
          Component.literal(
              mimic ? "§6Mimique hostile" : trial ? "§dGardien du donjon" : "§cEnvahisseur"));
      mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(mimic ? Items.CHEST : Items.IRON_HELMET));
      mob.setDropChance(EquipmentSlot.HEAD, 0);
      mob.addTag("lb_event");
      mob.setTarget(p);
      var info = mob.getPersistentData();
      info.putUUID("owner", p.getUUID());
      info.putBoolean("trial", trial);
      info.putLong("expiry", w.getGameTime() + 1200);
      if (w.addFreshEntity(mob)) return true;
    }
    return false;
  }

  @SubscribeEvent
  public static void leash(LivingEvent.LivingTickEvent e) {
    if (!(e.getEntity() instanceof Mob mob)
        || !(mob.level() instanceof ServerLevel w)
        || !mob.getTags().contains("lb_event")) return;
    var tag = mob.getPersistentData();
    var p =
        tag.hasUUID("owner") ? w.getServer().getPlayerList().getPlayer(tag.getUUID("owner")) : null;
    if (p == null
        || p.level() != w
        || !p.isAlive()
        || w.getGameTime() >= tag.getLong("expiry")
        || !arena(p)
        || mob.distanceToSqr(p) > 64
        || get().in(p, get().protectedZones, mob.getBlockX(), mob.getBlockZ(), -1)) mob.discard();
    else mob.setTarget(p);
  }

  @SubscribeEvent
  public static void protect(LivingAttackEvent e) {
    if (e.getSource().getEntity() instanceof Mob m
        && m.getTags().contains("lb_event")
        && (!m.getPersistentData().hasUUID("owner")
            || !e.getEntity().getUUID().equals(m.getPersistentData().getUUID("owner"))))
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void win(LivingDeathEvent e) {
    if (e.getEntity().getTags().contains("lb_event")
        && e.getEntity().getPersistentData().getBoolean("trial")
        && e.getSource().getEntity() instanceof ServerPlayer p
        && e.getEntity().getPersistentData().getUUID("owner").equals(p.getUUID()))
      gift(new Economy(p, "market"), 2, 1);
  }

  static String enter(Economy e) {
    if (data(e).getLong("portal") <= e.now) return "Portail expiré";
    if (!summon(e.p, false, true)) return "Rejoins une arène Lucky autorisée et dégagée";
    data(e).remove("portal");
    return "Élimine le gardien en une minute";
  }

  static void fire(Economy e, Event event, int t, boolean last) {
    ServerPlayer p = e.p;
    ServerLevel w = p.serverLevel();
    int power = event.power;
    var d = data(e);
    if (last)
      w.sendParticles(
          ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 20 + power, .6, .7, .6, .05);
    int ticks = 40 + power * 15;
    switch (event.effect) {
      case 0 ->
          w.sendParticles(
              new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.DIAMOND)),
              p.getX(),
              p.getY() + 3,
              p.getZ(),
              20 + power * 4,
              1,
              .6,
              1,
              .14);
      case 3 -> {
        d.putLong("portal", e.now + 300000);
        w.sendParticles(
            ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 100, .7, 1, .7, .12);
      }
      case 5 -> d.putLong("merchant", e.now + 300000);
      case 6 -> {
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, 1));
        w.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY(), p.getZ(), 70, .6, 1, .6, .2);
      }
      case 10 -> {
        if (get().weather
            && w.dimension() == Level.OVERWORLD
            && w.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE))
          w.setWeatherParameters(0, ticks * 3, true, false);
        else
          w.sendParticles(
              ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 2, p.getZ(), 120, 2, 1, 2, .03);
      }
      case 11 -> {
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0));
        p.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, ticks, 0));
      }
      case 12 -> {
        if (!p.isPassenger() && !p.isSleeping())
          for (int i = 0; i < 16; i++) {
            var pos =
                p.blockPosition()
                    .offset(p.getRandom().nextInt(11) - 5, 0, p.getRandom().nextInt(11) - 5);
            if (safe(p, pos) && pos.distSqr(p.blockPosition()) > 4) {
              p.teleportTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
              p.fallDistance = 0;
              break;
            }
          }
      }
      case 13 ->
          w.sendParticles(
              ParticleTypes.FIREWORK, p.getX(), p.getY() + 3, p.getZ(), 90, .5, .5, .5, .36);
      case 14, 18 -> {
        if (!summon(p, event.effect == 18, false))
          p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0));
        else if (event.effect == 14 && power >= 5) summon(p, false, false);
      }
      case 15 -> {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 5));
        for (int i = 0; i < 24; i++)
          w.sendParticles(
              ParticleTypes.SNOWFLAKE,
              p.getX() + Math.sin(i * .27),
              p.getY() + 1,
              p.getZ() + Math.cos(i * .27),
              6,
              .01,
              .8,
              .01,
              0);
      }
      case 16 -> p.addEffect(new MobEffectInstance(MobEffects.UNLUCK, ticks * 2, 1));
      case 17 -> {
        w.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 3, p.getZ(), 90, 1, 1, 1, .1);
        if (arena(p)) p.hurt(p.damageSources().magic(), Math.min(4, 1 + power * .3f));
        else p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, ticks, 0));
      }
      case 19 -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, ticks, 0));
    }
  }

  static final String[] badges = {
    "", "Enfant des étoiles", "Maître de la chance", "Légende des mille"
  };

  @SubscribeEvent
  public static void title(PlayerEvent.NameFormat e) {
    if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null) {
      var saved =
          p.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
      if (saved == null) return;
      int t =
          saved
              .root
              .getCompound("players")
              .getCompound(p.getStringUUID())
              .getCompound("lucky22")
              .getInt("badge");
      if (t > 0 && t < 4)
        e.setDisplayname(Component.literal("§6[" + badges[t] + "] §r").append(e.getDisplayname()));
    }
  }

  @SubscribeEvent
  public static void aura(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount % 12 != 0
        || p.isSpectator()) return;
    var saved =
        p.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
    if (saved != null
        && saved
            .root
            .getCompound("players")
            .getCompound(p.getStringUUID())
            .getCompound("lucky22")
            .getBoolean("shine"))
      p.serverLevel()
          .sendParticles(
              ParticleTypes.END_ROD, p.getX(), p.getY() + .8, p.getZ(), 2, .45, .6, .45, .01);
  }
}
