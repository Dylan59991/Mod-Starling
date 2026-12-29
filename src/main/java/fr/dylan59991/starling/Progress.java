package fr.dylan59991.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.CropBlock;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import static fr.dylan59991.starling.Catalog.Goal.*;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID)
public final class Progress {
    private static void count(Player p, Catalog.Goal goal, int n) {
        if (p instanceof ServerPlayer sp && !p.isSpectator() && n > 0) PassData.state(sp).progress(goal, n);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof Enemy)) return;
        count(p, MONSTER, 1);
        var pets=PassData.state(p).tag().getCompound("pets");
        Pets.train(pets,pets.getInt("active"),25);
        if (e.getEntity() instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon ||
                e.getEntity() instanceof net.minecraft.world.entity.boss.wither.WitherBoss)
            Elite.progress(PassData.state(p).tag(),Elite.BOSS,1);
        if (e.getEntity() instanceof net.minecraft.world.entity.monster.warden.Warden)
            Elite.progress(PassData.state(p).tag(),Elite.SHADOW,1);
        if (e.getEntity() instanceof Zombie) count(p, ZOMBIE, 1);
        if (e.getEntity() instanceof AbstractSkeleton) count(p, SKELETON, 1);
        if (e.getEntity() instanceof Creeper) count(p, CREEPER, 1);
        if (e.getEntity() instanceof Spider) count(p, SPIDER, 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void mine(BlockEvent.BreakEvent e) {
        var b = e.getState();
        var p = e.getPlayer();
        if (b.is(net.minecraft.world.level.block.Blocks.SPAWNER) && p instanceof ServerPlayer sp)
            Elite.progress(PassData.state(sp).tag(),Elite.GENERATOR,1);
        if (b.is(Tags.Blocks.ORES)) count(p, ORE, 1);
        if (b.is(BlockTags.COAL_ORES)) count(p, COAL, 1);
        if (b.is(BlockTags.IRON_ORES)) count(p, IRON, 1);
        if (b.is(BlockTags.LOGS)) count(p, LOG, 1);
        if (b.getBlock() instanceof CropBlock crop && crop.isMaxAge(b)) count(p, CROP, 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fish(ItemFishedEvent e) {
        for (var item : e.getDrops()) if (item.is(ItemTags.FISHES)) count(e.getEntity(), FISH, item.getCount());
    }
    @SubscribeEvent public static void craft(PlayerEvent.ItemCraftedEvent e) {
        count(e.getEntity(), CRAFT, e.getCrafting().getCount());
    }
    @SubscribeEvent public static void cook(PlayerEvent.ItemSmeltedEvent e) {
        count(e.getEntity(), COOK, e.getSmelting().getCount());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void breed(BabyEntitySpawnEvent e) {
        count(e.getCausedByPlayer(), BREED, 1);
    }
    @SubscribeEvent public static void walk(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        int meters = (p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM))
                + p.getStats().getValue(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))) / 100;
        var cache = p.getPersistentData();
        if (cache.contains("starling_walk")) count(p, WALK, meters - cache.getInt("starling_walk"));
        cache.putInt("starling_walk", meters);
    }
}
