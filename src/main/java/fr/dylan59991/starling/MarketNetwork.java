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

@Mod.EventBusSubscriber(modid="starling")
public final class MarketNetwork {
    static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation("starling","market"),
            ()->"3","3"::equals,"3"::equals);
    record Action(String action,int id,String quote,String text){}
    record View(CompoundTag data,int page,String message){}
    private static final WeakHashMap<ServerPlayer,Integer> LAST=new WeakHashMap<>(),REFRESH=new WeakHashMap<>();
    static void register(){
        NET.messageBuilder(Action.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((r,b)->{b.writeUtf(r.action,16);b.writeInt(r.id);b.writeUtf(r.quote,128);b.writeUtf(r.text,40);})
                .decoder(b->new Action(b.readUtf(16),b.readInt(),b.readUtf(128),b.readUtf(40)))
                .consumerMainThread((r,c)->handle(c.get().getSender(),r)).add();
        NET.messageBuilder(View.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((r,b)->{b.writeNbt(r.data);b.writeInt(r.page);b.writeUtf(r.message);})
                .decoder(b->new View(b.readNbt(),b.readInt(),b.readUtf()))
                .consumerMainThread((r,c)->MarketScreen.receive(r)).add();
    }
    @SubscribeEvent public static void registerCommands(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("boutique")
                .then(Commands.literal("admin").requires(source->source.getEntity() instanceof ServerPlayer p && MarketOffice.allowed(p))
                .executes(c->{show(c.getSource().getPlayerOrException(),MarketOffice.ADMIN,"");return 1;}))
                .executes(c->{
            ServerPlayer p=c.getSource().getPlayerOrException();
            if(p.isSpectator())return 0;
            show(p,0,"");
            return 1;
        }));
    }
    static void open(int page){NET.sendToServer(new Action("open",page,"",""));}
    static CompoundTag rules(CompoundTag root){
        var rules=root.getCompound("studio").copy();
        for(int i=0;i<Loot.TYPES.length;i++)rules.putBoolean("off"+i,root.getBoolean("crateOff"+i));
        rules.put(MarketOffice.KEY,root.getCompound(MarketOffice.KEY).copy());
        return rules;
    }
    static void show(ServerPlayer p,int page,String message){
        var state=PassData.state(p);
        var copy=state.tag().copy();
        copy.remove("crates");copy.remove("pets");copy.remove("warned");
        var pets=Pets.data(state.tag());
        var held=new CompoundTag();
        for(int i=0;i<Bestiary.COUNT;i++)if(Pets.owned(pets,i))held.putBoolean("pet"+i,true);
        for(int i=0;i<PetGear.SIZE;i++)if(PetGear.power(pets,i)>0)held.putBoolean("gear"+i,true);
        PremiumGoods.describe(p,state.tag(),held);
        copy.putBoolean("marketAdmin",MarketOffice.allowed(p));
        copy.put("held",held);
        copy.putInt("capacity",pets.getInt("capacity"));
        copy.putInt("room",pets.getInt("capacity")-Pets.ownedCount(pets));
        copy.put("sales",state.data().root.getCompound("marketSales").copy());
        copy.put("studio",rules(state.data().root));
        copy.putLong("now",Instant.now().getEpochSecond());
        NET.send(PacketDistributor.PLAYER.with(()->p),new View(copy,page,message));
    }
    static void handle(ServerPlayer p,Action r){
        if(p==null || !p.isAlive() || p.isSpectator())return;
        var limiter=r.action.equals("sync")?REFRESH:LAST;
        if(limiter.getOrDefault(p,-1)==p.tickCount)return;
        limiter.put(p,p.tickCount);
        if(r.action.equals("open")){
            if(r.id>=0 && r.id<=Market.FLASH && r.id!=Market.COMPARE)show(p,r.id,"");
            return;
        }
        var state=PassData.state(p);
        var t=state.tag();
        var root=state.data().root;
        var rules=rules(root);
        long now=Instant.now().getEpochSecond();
        String message="";
        if(!r.action.equals("sync")){
            boolean admin=java.util.Set.of("stock","rate","plan","cancel","export").contains(r.action);
            if(admin && !MarketOffice.allowed(p))message="Opérateur en créatif requis";
            else if(root.getBoolean("paused") && !Administration.allowed(p,root))message="Maintenance en cours";
            else if(!r.quote.equals(Market.quote(t,rules,now)))message="Prix ou panier modifié • Réessaie";
            else if(admin){
                if(r.action.equals("export")){
                    if(now-root.getLong("lastExport")<10)message="Patiente dix secondes entre les exports";
                    else{
                        root.putLong("lastExport",now);
                        message=MarketJournal.export(p);
                        p.sendSystemMessage(net.minecraft.network.chat.Component.literal(message));
                    }
                }else message=MarketOffice.edit(root,new Market(rules,now),r.action,r.id,r.text,now);
            }else{
                int coins=t.getInt("coins"),gems=t.getInt("gems");
                String details=r.action+" #"+r.id;
                message=switch(r.action){
                case "remind" -> {
                    boolean enabled=!t.getBoolean("remind");
                    t.putBoolean("remind",enabled);
                    yield enabled?"Rappel à cinq minutes activé":"Rappel désactivé";
                }
                case "favorite","addCart","addTen","subCart" -> new Market(rules,now).update(t,r.action,r.id);
                case "emptyCart" -> Shop.clear(t);
                case "coupon" -> Club.coupon(t,r.text);
                case "subscribe" -> Club.subscribe(t,r.id,now);
                case "alerts" -> state.act(p,"alerts",0);
                case "exchange" -> {
                    String result=Shop.exchange(t,r.id);
                    if(result.startsWith("+")){
                        Pets.add(t,"basketRev",1);
                        Market.receipt(t,"Échange "+result,r.id<6?Shop.COST[r.id]:0,r.id>=6?Shop.COST[r.id]:0,now);
                    }
                    yield result;
                }
                case "checkout" -> {
                    var market=new Market(rules,now);
                    int[] counts=Market.basket(t);
                    var lines=new java.util.StringJoiner(" | ");
                    for(var item:market.all())if(counts[item.id()]>0)
                        lines.add("#"+item.id()+" "+item.name()+" x"+counts[item.id()]+" @"+item.price()+item.unit());
                    details=lines.toString();
                    yield market.checkout(state,rules,r.quote,now,
                            reward->Rewards.deliver(p,state,reward),id->Market.special(p,id));
                }
                default -> "Action inconnue";
                };
                if(t.getInt("coins")<coins || t.getInt("gems")<gems)
                    message=MarketJournal.record(p,r.action,details,now,coins,gems,message);
            }
        }
        show(p,-1,message);
    }
}
