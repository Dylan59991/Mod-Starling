package fr.starling;
import static fr.starling.Pets.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="starling")
public class Adventures {
 static final String[] titles={"Sans titre","Éclaireur","Gardien","Astronome","Séraphin","Souverain"};
 static final String[] gear={"Collier • vitesse","Armure • protection","Talisman • chance"};
 static final int[] skills={2,6,8},petsByRank={0,33,46,48,49};
 static final SimpleParticleType[] trails={ParticleTypes.CLOUD,ParticleTypes.FLAME,ParticleTypes.HAPPY_VILLAGER,ParticleTypes.END_ROD,ParticleTypes.CHERRY_LEAVES};
 static void register(){
  for(int k=1;k<=5;k++){
   final int rank=k;String id="prestige_egg_"+k;
   Starling.items.put(id,Starling.ITEMS.register(id,()->new Item(new Item.Properties().rarity(Rarity.EPIC)){
    public boolean isFoil(ItemStack s){return true;}
    public InteractionResultHolder<ItemStack> use(Level l,Player pl,InteractionHand hand){
     ItemStack stack=pl.getItemInHand(hand);
     if(pl instanceof ServerPlayer p&&!p.isSpectator()){
      var s=state(p);
      if(pets(s.d).size()>=1200)return InteractionResultHolder.fail(stack);
      var a=obtain(s.d,petsByRank[rank-1],4,"Prestige "+rank);
      a.putString("name",titles[rank]+" "+pet(a).name());a.putBoolean("lock",true);
      s.refresh();stack.shrink(1);open(p,0,-1);
     }
     return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);
    }
   }));
  }
 }
 static void award(ServerPlayer p,int n){
   var s=state(p);s.d.putInt("styles",Math.max(n,s.d.getInt("styles")));style(p,n);
   var egg=new ItemStack(Starling.items.get("prestige_egg_"+n).get());if(!p.addItem(egg))p.drop(egg,false);
 }
 static String style(ServerPlayer p,int n){
   var s=state(p);if(n<0||n>5||n>s.d.getInt("styles"))return "Titre verrouillé";
   s.d.putInt("style",n);s.store.setDirty();p.refreshDisplayName();return titles[n];
 }
 @SubscribeEvent public static void title(PlayerEvent.NameFormat e){
  if(e.getEntity() instanceof ServerPlayer p&&p.getServer()!=null&&p.getServer().overworld()!=null){
   int n=state(p).d.getInt("style");if(n>0)e.setDisplayname(Component.literal("§d["+titles[n]+"] §r").append(e.getDisplayname()));
  }
 }
 static void tick(ServerPlayer p, Pets.State s){
   int n=s.d.getInt("style");
   if(n>0&&!p.isInvisible()&&!p.isSpectator())p.serverLevel().sendParticles(trails[n-1],p.getX(),p.getY()+.25,p.getZ(),2,.22,.1,.22,.01);
   long now=System.currentTimeMillis();var d=s.d;
   Wardrobe.tick(p,s,now);
 }
 static String action(ServerPlayer p,Network.Request r){
   var s=state(p);var d=s.d;int i=r.id(),q=r.qty();
   if(r.op().equals("incubate"))return Wardrobe.start(p,r);
   var a=lookup(d,i);if(a==null)return "Sélectionne un familier";
   long t=a.getLong("trip"),now=System.currentTimeMillis();
   if(t>now)return "Expédition en cours";
   if(t==0){
    if(a.getBoolean("on"))return "Déséquipe ce compagnon avant le départ";
    a.putLong("trip",now+300000);return "Départ pour 5 minutes";
   }
   a.remove("trip");int qty=3+power(a)/3;
   ItemStack stack=new ItemStack(p.getRandom().nextBoolean()?Items.IRON_INGOT:Items.GOLD_INGOT,qty);
   if(!p.addItem(stack)&&!stack.isEmpty())p.drop(stack,false);
   a.putInt("xp",Math.min(49500,a.getInt("xp")+200));return "Retour • "+qty+" lingots et 200 XP";
 }
}
