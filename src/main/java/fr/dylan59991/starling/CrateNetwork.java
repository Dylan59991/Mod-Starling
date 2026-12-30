package fr.dylan59991.starling;

import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.nio.file.*;
import java.util.*;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import static fr.dylan59991.starling.Loot.*;
import static fr.dylan59991.starling.Pets.add;

@Mod.EventBusSubscriber(modid="starling")
public final class CrateNetwork {
    static int pity=10;
    static int[] rates=DEFAULT;
    static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation("starling","crates"),()->"3","3"::equals,"3"::equals);
    record Click(String action,int id,int amount,int rev,int edition){}
    record View(CompoundTag data,int page,String msg){}
    static void register(){
        NET.messageBuilder(Click.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((r,b)->{b.writeUtf(r.action,16);b.writeInt(r.id);b.writeInt(r.amount);b.writeInt(r.rev);b.writeInt(r.edition);})
            .decoder(b->new Click(b.readUtf(16),b.readInt(),b.readInt(),b.readInt(),b.readInt()))
            .consumerMainThread((r,c)->handle(c.get().getSender(),r)).add();
        NET.messageBuilder(View.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((r,b)->{b.writeNbt(r.data);b.writeInt(r.page);b.writeUtf(r.msg);})
            .decoder(b->new View(b.readNbt(),b.readInt(),b.readUtf()))
            .consumerMainThread((r,c)->CrateScreen.receive(r)).add();
    }
    static String reload(){
        try{
            var file=FMLPaths.CONFIGDIR.get().resolve("starling-crates.properties");
            if(Files.notExists(file)) Files.writeString(file,"pity=10\nweights=400,250,150,100,60,30,9,1\n");
            Properties props=new Properties();
            try(var in=Files.newBufferedReader(file)){props.load(in);}
            int n=Integer.parseInt(props.getProperty("pity"));
            int[] w=Arrays.stream(props.getProperty("weights").split(",")).mapToInt(s->Integer.parseInt(s.trim())).toArray();
            if(n<1 || n>10000 || w.length!=8 || Arrays.stream(w).anyMatch(v->v<=0 || v>100000)) throw new IllegalArgumentException();
            pity=n; rates=w;
            return "Configuration chargée • seuil "+n;
        }catch(Exception e){return "Configuration invalide ou inaccessible • paramètres conservés";}
    }
    @SubscribeEvent public static void start(ServerStartingEvent e){
        rates=DEFAULT;pity=10;
        com.mojang.logging.LogUtils.getLogger().info(reload());
    }
    // Creative mode normally restores an item count after Item.use. Intercept
    // these keys at the Forge hook, before the game saves the old stack size.
    @SubscribeEvent
    public static void redeem(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e) {
        if(!(e.getEntity() instanceof ServerPlayer p) || !p.isCreative())return;
        var stack=e.getItemStack();
        for(var key:CrateItems.KEYS) if(stack.is(key.get())){
            e.setCancellationResult(key.get().use(p.level(),p,e.getHand()).getResult());
            e.setCanceled(true);
            p.containerMenu.broadcastChanges();
            return;
        }
    }

    static int change(ServerPlayer p,int c,int n,boolean physical){
        var t=account(PassData.state(p).tag());
        if(physical){
            var inv=p.getInventory();
            var key=CrateItems.KEYS.get(c).get();
            if(n<0){
                if(inv.countItem(key)<-n)return 0;
                for(int i=0;i<inv.getContainerSize() && n<0;i++){
                    var stack=inv.getItem(i);
                    if(stack.is(key)){int k=Math.min(-n,stack.getCount());stack.shrink(k);n+=k;}
                }
            }else while(n>0){int k=Math.min(n,64);Rewards.give(p,new ItemStack(key,k));n-=k;}
        }else{
            long total=(long)t.getInt("key"+c)+n;
            if(total<0 || total>Integer.MAX_VALUE-1000)return 0;
            t.putInt("key"+c,(int)total);
        }
        add(t,"rev",1);
        return 1;
    }
    private static String simulate(int id,int n){
        var local=new CompoundTag();
        var w=weights(id,rates);
        for(int i=0;i<n;i++)roll(local,id,w,pity,ThreadLocalRandom.current());
        StringBuilder text=new StringBuilder(n+" tirages • "+TYPES[id]);
        for(int i=0;i<8;i++)text.append("\n").append(TYPES[i]).append(" • ").append(local.getInt("count"+i));
        return text.toString();
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        var root=Commands.literal("crates").executes(c->show(c.getSource().getPlayerOrException(),0,""));
        String[] pages={"keys","preview","history","stats","admin"};
        for(int i=0;i<pages.length;i++){
            int page=new int[]{1,8,4,9,7}[i];
            root.then(Commands.literal(pages[i]).requires(s->page!=7 || s.hasPermission(2))
                .executes(c->show(c.getSource().getPlayerOrException(),page,"")));
        }
        root.then(Commands.literal("reload").requires(s->s.hasPermission(2)).executes(c->{
            var msg=Component.literal(reload());c.getSource().sendSuccess(()->msg,true);return 1;}));
        var sim=Commands.literal("simulate").executes(c->{c.getSource().sendSystemMessage(Component.literal(simulate(4,1000)));return 1;});
        for(int i=0;i<TYPES.length;i++){
            int id=i;
            sim.then(Commands.literal(IDS[i]).then(Commands.argument("nombre",IntegerArgumentType.integer(1,10000)).executes(c->{
                c.getSource().sendSystemMessage(Component.literal(simulate(id,IntegerArgumentType.getInteger(c,"nombre"))));return 1;})));
        }
        root.then(sim);
        for(String verb:new String[]{"give","remove"}){
            var target=Commands.argument("joueur",EntityArgument.player());
            for(int i=0;i<TYPES.length;i++){
                int id=i;
                var count=Commands.argument("quantite",IntegerArgumentType.integer(1,1024));
                for(String mode:new String[]{"virtual","physical"}){
                    com.mojang.brigadier.Command<net.minecraft.commands.CommandSourceStack> action=c->{
                        var player=EntityArgument.getPlayer(c,"joueur");
                        int n=IntegerArgumentType.getInteger(c,"quantite")*(verb.equals("give")?1:-1);
                        int ok=change(player,id,n,mode.equals("physical"));
                        c.getSource().sendSuccess(()->Component.literal(ok==1?player.getScoreboardName()+" • "+n+" "+TYPES[id]+" ("+mode+")":"Solde insuffisant ou plafond atteint"),true);
                        return ok;
                    };
                    if(mode.equals("virtual"))count.executes(action);
                    count.then(Commands.literal(mode).executes(action));
                }
                target.then(Commands.literal(IDS[i]).then(count));
            }
            root.then(Commands.literal(verb).requires(s->s.hasPermission(2)).then(target));
        }
        e.getDispatcher().register(root);
    }
    static int show(ServerPlayer p,int page,String msg){
        var state=PassData.state(p);
        var t=account(state.tag()).copy();
        t.putInt("coins",state.tag().getInt("coins"));t.putInt("gems",state.tag().getInt("gems"));
        t.putBoolean("admin",p.hasPermissions(2));t.putInt("pity",pity);t.putIntArray("rates",rates);
        for(int i=0;i<TYPES.length;i++){
            t.putInt("physical"+i,p.getInventory().countItem(CrateItems.KEYS.get(i).get()));
            t.putBoolean("off"+i,state.data().root.getBoolean("crateOff"+i));
        }
        t.put("studio",state.data().root.getCompound("studio").copy());
        t.putBoolean("event",state.data().root.getBoolean("crateEvent"));
        if(p.hasPermissions(2))t.putString("log",state.data().root.getString("crateLog"));
        NET.send(PacketDistributor.PLAYER.with(()->p),new View(t,page,msg));
        return 1;
    }
    private static final Map<ServerPlayer,Integer> LAST=new WeakHashMap<>();
    private static final Map<ServerPlayer,Integer> SYNC=new WeakHashMap<>();
    static void handle(ServerPlayer p,Click r){
        var limiter=r.action.equals("sync")?SYNC:LAST;
        if(p==null || !p.isAlive() || p.isSpectator() || r.id<0 || r.id>=TYPES.length || limiter.getOrDefault(p,-1)==p.tickCount)return;
        limiter.put(p,p.tickCount);
        var state=PassData.state(p);
        var t=account(state.tag());
        String msg="";
        if(!r.action.equals("sync")){
            if(r.rev!=t.getInt("rev") || r.edition!=state.data().root.getCompound("studio").getInt("rev"))msg="Solde actualisé";
            else {add(t,"rev",1); msg=act(p,state,t,r);}
        }
        show(p,-1,msg);
    }
    static boolean batch(int n){return n==1 || n==5 || n==10 || n==50;}

    static String act(ServerPlayer p,PassData.State state,CompoundTag t,Click r){
        int c=r.id,n=r.amount;
        var root=state.data().root;
        var rng=ThreadLocalRandom.current();
        var rules=root.getCompound("studio");
        boolean custom=r.action.equals("custom") || r.action.equals("customBuy");
        int slot=c;
        if(custom) {
            if(slot<0 || slot>=rules.getInt("count") || rules.getBoolean("disabled"+slot))return "Crate indisponible";
            c=rules.getInt("base"+slot);
        }
        String key=custom?"customKey"+slot:"key"+c;
        switch(r.action){
            case "open","custom","customBuy" -> {
                if(root.getBoolean("crateOff"+c))return "Crate désactivée";
                if(!batch(n))return "Quantité invalide";
                if(r.action.equals("customBuy")){
                    if(t.getInt(key)>Integer.MAX_VALUE-n || !Pets.pay(state.tag(),"coins",n*rules.getInt("cost"+slot)))return "Solde insuffisant ou plafond atteint";
                    add(t,key,n);
                    return "+"+n+" clé(s) • "+rules.getString("name"+slot);
                }
                if(!Pets.pay(t,key,n))return "Clés insuffisantes";
                add(t,"used",n);
                int[] results=new int[n];
                int bonus=custom?rules.getInt("bonus"+slot):-1;
                t.putInt("lastBonus",bonus);
                String label=custom?rules.getString("name"+slot):TYPES[c];
                for(int i=0;i<n;i++){
                    int rank=roll(t,custom?TYPES.length+slot:c,weights(c,rates),pity,rng);
                    var prize=select(c,rank,rng);
                    Rewards.deliver(p,state,prize);
                    if(custom)Rewards.deliver(p,state,new Catalog.Prize(bonus,1));
                    int id=results[i]=prize.item();
                    if(!t.getBoolean("seen"+id)){t.putBoolean("seen"+id,true);add(t,"unique",1);}
                    add(t,"fragments",root.getBoolean("crateEvent")?2:1);
                    String line=Instant.now().toString().substring(0,16).replace('T',' ')+" • "+label+" • "+TYPES[rank]+" • "+prize.title()+(custom?" + "+name(bonus):"");
                    t.putString("history",line+"\n"+t.getString("history").lines().limit(49).collect(java.util.stream.Collectors.joining("\n")));
                }
                t.putIntArray("last",results);
                return n+" ouverture(s) • "+name(results[n-1]);
            }
            case "buy" -> {
                if(!Pets.pay(state.tag(),"coins",price(c)))return "Pièces insuffisantes";
                add(t,key,1);return "Clé ajoutée";
            }
            case "fuse" -> {
                if(c>=7 || !Pets.pay(t,key,3))return "Trois clés de rang inférieur requises";
                add(t,"key"+(c+1),1);return "+1 clé "+TYPES[c+1];
            }
            case "fragment" -> {
                if(!Pets.pay(t,"fragments",5+c))return "Fragments insuffisants";
                add(t,key,1);return "+1 clé "+TYPES[c];
            }
            case "claim" -> {
                if(c>=GOALS.length || t.getBoolean("paid"+c) || progress(t,c)<GOALS[c])return "Objectif incomplet ou déjà reçu";
                t.putBoolean("paid"+c,true);add(t,key,1);return "Clé obtenue • "+TYPES[c];
            }
            case "toggle","event","reload","all" -> {
                if(!p.hasPermissions(2))return "Accès refusé";
                if(r.action.equals("toggle"))root.putBoolean("crateOff"+c,!root.getBoolean("crateOff"+c));
                if(r.action.equals("event"))root.putBoolean("crateEvent",!root.getBoolean("crateEvent"));
                if(r.action.equals("all"))for(int i=0;i<TYPES.length;i++)root.putBoolean("crateOff"+i,n==0);
                root.putString("crateLog",p.getScoreboardName()+" • "+r.action+" • "+TYPES[c]+"\n"+root.getString("crateLog").lines().limit(19).collect(java.util.stream.Collectors.joining("\n")));
                return r.action.equals("reload")?reload():"Paramètres enregistrés";
            }
        }
        return "Action inconnue";
    }
    static int price(int c){return 300+150*c;}
}
