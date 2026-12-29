package fr.dylan59991.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import java.util.IdentityHashMap;
import java.util.Map;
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

    static void itemUsed(Player player,int id) {
        if(player instanceof ServerPlayer p && !p.isSpectator()) {
            var state=PassData.state(p);
            if(!state.data().root.getBoolean("paused")) Festival.itemProgress(state.tag(),id,1);
        }
    }

    private static int index(Item item) { return CollectionIndex.IDS.getOrDefault(item,-1); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if(!(e.getEntity() instanceof ServerPlayer p)) return;
        int id=index(e.getPlacedBlock().getBlock().asItem());
        if(id>=0 && id<13) itemUsed(p,id);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void consumed(LivingEntityUseItemEvent.Finish e) {
        if(!(e.getEntity() instanceof ServerPlayer p)) return;
        int id=index(e.getItem().getItem());
        if(id>=32 && id<=37) itemUsed(p,id);
    }

    private static void festive(Player p,String key,int n) {
        if(p instanceof ServerPlayer sp && !p.isSpectator()) {
            var state=PassData.state(sp);
            if(!state.data().root.getBoolean("paused")) PassData.advance(state.tag(),key,n);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof Enemy)) return;
        count(p, MONSTER, 1);
        int weapon=index(p.getMainHandItem().getItem());
        if(Festival.weapon(weapon)) itemUsed(p,weapon);
        for(var armor:p.getArmorSlots()) {
            int id=index(armor.getItem());
            if(Festival.armor(id)) itemUsed(p,id);
        }
        if(e.getEntity() instanceof Witch) festive(p,"hWitch",1);
        if(e.getEntity() instanceof Stray) festive(p,"xStray",1);
        if(e.getEntity() instanceof Zombie && p.level().isNight()) festive(p,"hZombie",1);
        if(e.getEntity() instanceof AbstractSkeleton) festive(p,"hSkeleton",1);
        if(e.getEntity() instanceof Spider && p.level().isNight()) festive(p,"hSpider",1);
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
        if(!(p instanceof ServerPlayer)) return;
        int tool=index(p.getMainHandItem().getItem());
        if(tool>=18 && tool<=21) itemUsed(p,tool);
        if (b.is(net.minecraft.world.level.block.Blocks.SPAWNER) && p instanceof ServerPlayer sp)
            Elite.progress(PassData.state(sp).tag(),Elite.GENERATOR,1);
        if(!(b.getBlock() instanceof CropBlock c) || c.isMaxAge(b)) festive(p,"break_"+net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()),1);
        if(b.is(Blocks.PUMPKIN)) festive(p,"hPumpkin",1);
        if(b.is(Blocks.COBWEB)) festive(p,"hWeb",1);
        if(b.is(Blocks.SOUL_SAND)) festive(p,"hSoul",1);
        if(b.is(Blocks.SNOW)) festive(p,"xSnow",1);
        if(b.is(Blocks.SNOW_BLOCK)) festive(p,"xBlock",1);
        if(b.is(Blocks.ICE) || b.is(Blocks.PACKED_ICE) || b.is(Blocks.BLUE_ICE)) festive(p,"xIce",1);
        if(b.is(Blocks.SPRUCE_LOG)) festive(p,"xSpruce",1);
        if (b.is(Tags.Blocks.ORES)) count(p, ORE, 1);
        if (b.is(BlockTags.COAL_ORES)) count(p, COAL, 1);
        if (b.is(BlockTags.IRON_ORES)) count(p, IRON, 1);
        if (b.is(BlockTags.LOGS)) count(p, LOG, 1);
        if (b.getBlock() instanceof CropBlock crop && crop.isMaxAge(b)) count(p, CROP, 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fish(ItemFishedEvent e) {
        if(e.getEntity() instanceof ServerPlayer p && !e.getDrops().isEmpty()
                && (index(p.getMainHandItem().getItem())==22 || index(p.getOffhandItem().getItem())==22))
            itemUsed(p,22);
        for (var item : e.getDrops()) if (item.is(ItemTags.FISHES)) count(e.getEntity(), FISH, item.getCount());
    }
    @SubscribeEvent public static void craft(PlayerEvent.ItemCraftedEvent e) {
        var stack=e.getCrafting();
        count(e.getEntity(), CRAFT, stack.getCount());
        festive(e.getEntity(),"craft_"+net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()),stack.getCount());
        if(stack.is(Items.JACK_O_LANTERN)) festive(e.getEntity(),"hLantern",stack.getCount());
        if(stack.is(Items.COOKIE)) festive(e.getEntity(),"xCookie",stack.getCount());
        if(stack.is(Items.CAKE)) festive(e.getEntity(),"xCake",stack.getCount());
        if(stack.is(Items.LANTERN)) festive(e.getEntity(),"xLight",stack.getCount());
    }
    @SubscribeEvent public static void cook(PlayerEvent.ItemSmeltedEvent e) {
        count(e.getEntity(), COOK, e.getSmelting().getCount());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void breed(BabyEntitySpawnEvent e) {
        count(e.getCausedByPlayer(), BREED, 1);
    }
    // Resolve the collection only after Forge has populated the item registry.
    private static final class CollectionIndex {
        static final Map<Item,Integer> IDS=new IdentityHashMap<>();
        static {
            for(int i=0;i<CollectionItems.TYPES.size();i++) IDS.put(CollectionItems.TYPES.get(i).get(),i);
        }
    }

    private static void inventory(ServerPlayer p,int distance) {
        var state=PassData.state(p);
        if(state.data().root.getBoolean("paused")) return;
        var bag=p.getInventory();
        for(int i=0;i<bag.getContainerSize();i++) {
            var stack=bag.getItem(i);
            if(stack.isEmpty()) continue;
            Integer id=CollectionIndex.IDS.get(stack.getItem());
            if(id!=null) PassData.advance(state.tag(),"found"+id,1);
        }
        var main=p.getMainHandItem().getItem();
        var off=p.getOffhandItem().getItem();
        int a=index(main),b=index(off);
        if(Festival.transport(a)) Festival.itemProgress(state.tag(),a,distance);
        if(Festival.transport(b) && main!=off) Festival.itemProgress(state.tag(),b,distance);
    }

    @SubscribeEvent public static void walk(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        int meters = (p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM))
                + p.getStats().getValue(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))) / 100;
        var cache = p.getPersistentData();
        int distance=cache.contains("starling_walk")?Math.max(0,meters-cache.getInt("starling_walk")):0;
        count(p,WALK,distance);
        if(!p.isSpectator()) inventory(p,distance);
        cache.putInt("starling_walk", meters);
    }
}
