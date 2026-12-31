package fr.dylan59991.starling;

import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

import java.time.Instant;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid=Starling.MOD_ID)
public final class PetNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(
            new ResourceLocation("starling","pets"),()->"5","5"::equals,"5"::equals);
    record Request(String action,int id,int option,int revision) {}
    record Response(CompoundTag state,String message,boolean open) {}
    private static final WeakHashMap<ServerPlayer,Integer> LAST=new WeakHashMap<>();

    static void register() {
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((r,b)->{b.writeUtf(r.action,16);b.writeInt(r.id);b.writeInt(r.option);b.writeInt(r.revision);})
                .decoder(b->new Request(b.readUtf(16),b.readInt(),b.readInt(),b.readInt()))
                .consumerMainThread((r,c)->handle(c.get().getSender(),r)).add();
        CHANNEL.messageBuilder(Response.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((r,b)->{b.writeNbt(r.state);b.writeUtf(r.message);b.writeBoolean(r.open);})
                .decoder(b->new Response(b.readNbt(),b.readUtf(),b.readBoolean()))
                .consumerMainThread((r,c)->PetScreen.receive(r)).add();
    }

    static void send(Request r) { CHANNEL.sendToServer(r); }

    private static void handle(ServerPlayer p,Request r) {
        if(p==null || !p.isAlive() || p.isSpectator() || LAST.getOrDefault(p,-1)==p.tickCount) return;
        LAST.put(p,p.tickCount);
        var state=PassData.state(p);
        var wallet=state.tag();
        var pets=Pets.data(wallet);
        String msg="";
        if(java.util.Set.of("shop","purchase","holidayEgg","holidayGear","labBuy","labEgg","labPack").contains(r.action)){MarketNetwork.show(p,7,"");return;}
        if(!r.action.equals("sync")) {
            if(pets.getInt("rev")!=r.revision) msg="Données mises à jour";
            else {
                if(r.action.startsWith("trade") || r.action.matches("op[A-Z].*")) msg=PetLab.online(p,r.action,r.id,r.option);
                else msg=Pets.act(wallet,r.action,r.id,r.option,Instant.now().getEpochSecond(),ThreadLocalRandom.current(),!state.data().root.getBoolean("paused"));
                Pets.add(pets,"rev",1);
                Companion.sync(p,pets);
            }
        }
        show(p,wallet,msg,false);
    }

    private static void show(ServerPlayer p,CompoundTag wallet,String msg,boolean open) {
        var snapshot=Pets.data(wallet).copy();
        PetLab.describe(p,snapshot);
        snapshot.putInt("coins",wallet.getInt("coins"));
        snapshot.putInt("gems",wallet.getInt("gems"));
        snapshot.putLong("now",Instant.now().getEpochSecond());
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Response(snapshot,msg,open));
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        for(String command:new String[]{"familier","familiers"}) {
            e.getDispatcher().register(Commands.literal(command).executes(c->{
                var p=c.getSource().getPlayerOrException();
                if(p.isSpectator()) return 0;
                show(p,PassData.state(p).tag(),"",true);
                return 1;
            }));
        }
    }
}
