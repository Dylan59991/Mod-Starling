package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** World-wide pricing, stock and showcase slots. All instants are UTC epoch seconds. */
final class MarketOffice {
    static final long HOUR=3600,DAY=24*HOUR,WEEK=7*DAY;
    static final int ADMIN=26,DETAIL=27,AGENDA=28;
    static final String KEY="marketOffice";
    static boolean allowed(ServerPlayer player){
        return player.isCreative() && Administration.operator(player);
    }
    static int stock(CompoundTag office,int id){
        return office.contains("qty"+id)?office.getInt("qty"+id):-1;
    }
    static int override(CompoundTag office,int id,long time){
        long[] intervals=office.getLongArray("rates"+id);
        for(int i=intervals.length-3;i>=0;i-=3){
            if(time>=intervals[i] && time<intervals[i+1])return (int)intervals[i+2];
        }
        return -1;
    }
    static int rate(CompoundTag office,int id,long time){
        int custom=override(office,id,time);
        return custom<0?FlashSales.discount(id,time):custom;
    }
    static long until(CompoundTag office,int id,long time){
        long[] intervals=office.getLongArray("rates"+id);
        for(int i=intervals.length-3;i>=0;i-=3)
            if(time>=intervals[i] && time<intervals[i+1])return intervals[i+1];
        long period=id>=10 && id<15?DAY:HOUR;
        return (time/period+1)*period;
    }
    static long revision(CompoundTag office,long now){
        // A timed discount can expire in the middle of a server hour.
        long revision=office.getLong("revision")*10000;
        for(var k:office.getAllKeys())if(k.startsWith("rates")){
            var all=office.getLongArray(k);
            if(all.length>=3 && all[all.length-2]>now)revision++;
        }
        return revision;
    }
    record Slot(int id,long from,long end){}
    static List<Slot> slots(CompoundTag office,long now){
        var result=new ArrayList<Slot>();
        var entries=office.getLongArray("slots");
        for(int i=0;i<entries.length;i+=3)if(entries[i+2]>now)
            result.add(new Slot((int)entries[i],entries[i+1],entries[i+2]));
        return result;
    }
    static int featured(CompoundTag office,long now){
        for(var slot:slots(office,now))if(slot.from<=now)return slot.id;
        return -1;
    }
    static List<Market.Product> popular(Market market,CompoundTag sales){
        return market.all().stream().filter(p->sales.getLong(""+p.id())>0)
                .sorted(Comparator.<Market.Product>comparingLong(p->sales.getLong(""+p.id())).reversed()
                        .thenComparingInt(Market.Product::id)).toList();
    }
    private static String writeRate(CompoundTag office,int id,int percent,long minutes,long now){
        if(percent< -1 || percent>95 || minutes<0 || minutes>10080)return "Remise ou durée invalide";
        var key="rates"+id;
        var old=office.getLongArray(key);
        var next=new long[old.length+3];
        int n=0;
        for(int i=0;i<old.length;i+=3){
            long end=Math.min(old[i+1],now);
            if(end<=now-WEEK || end<=old[i])continue;
            next[n++]=old[i];next[n++]=end;next[n++]=old[i+2];
        }
        if(percent>=0){
            next[n++]=now;next[n++]=minutes==0?Long.MAX_VALUE:now+60*minutes;next[n++]=percent;
        }
        if(n==0)office.remove(key);else office.putLongArray(key,java.util.Arrays.copyOf(next,n));
        return "OK • "+(percent<0?"Tarif automatique":"Remise de "+percent+" %");
    }
    static String edit(CompoundTag root,Market market,String action,int id,String input,long now){
        if(market.get(id)==null)return "Offre inconnue";
        var office=root.getCompound(KEY);
        String result;
        try{
            String[] fields=input.split(",",-1);
            switch(action){
                case "stock" -> {
                    int count=Integer.parseInt(input);
                    if(count< -1 || count>1000000)return "Stock invalide";
                    if(count==-1)office.remove("qty"+id);else office.putInt("qty"+id,count);
                    result="OK • Stock "+(count==-1?"illimité":count);
                }
                case "rate" -> {
                    if(fields.length!=2)return "Durée requise";
                    result=writeRate(office,id,Integer.parseInt(fields[0]),Long.parseLong(fields[1]),now);
                    if(!result.startsWith("OK"))return result;
                }
                case "plan","cancel" -> {
                    var slots=slots(office,now);
                    long start=Long.parseLong(fields[0]);
                    if(action.equals("cancel")){
                        long target=start;
                        if(!slots.removeIf(s->s.id==id && s.from==target))return "Créneau introuvable";
                        result="OK • Vitrine annulée";
                    }else{
                        if(fields.length!=2)return "Durée requise";
                        if(start==0)start=now;
                        int hours=Integer.parseInt(fields[1]);
                        if(start<now || start>now+WEEK || hours<1 || hours>168 || slots.size()>=48)return "Créneau invalide";
                        long end=start+hours*HOUR;
                        for(var s:slots)if(start<s.end && end>s.from)return "Créneau déjà occupé";
                        slots.add(new Slot(id,start,end));
                        slots.sort(Comparator.comparingLong(Slot::from));
                        result="OK • Vitrine programmée";
                    }
                    long[] values=new long[slots.size()*3];
                    int k=0;
                    for(var s:slots){values[k++]=s.id;values[k++]=s.from;values[k++]=s.end;}
                    office.putLongArray("slots",values);
                }
                default -> {return "Action inconnue";}
            }
        }catch(NumberFormatException e){return "Saisis un nombre valide";}
        bump(office);
        root.put(KEY,office);
        return result;
    }
    static void bump(CompoundTag office){office.putLong("revision",office.getLong("revision")+1);}
    static void take(CompoundTag office,int[] counts){
        boolean changed=false;
        for(int i=0;i<counts.length;i++)if(counts[i]>0 && stock(office,i)>=0){
            office.putInt("qty"+i,stock(office,i)-counts[i]);
            changed=true;
        }
        if(changed)bump(office);
    }
}
