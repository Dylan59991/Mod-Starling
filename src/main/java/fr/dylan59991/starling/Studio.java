package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.time.Instant;
import java.util.*;
import static fr.dylan59991.starling.Catalog.*;

/** Per-world edits. Never mutate the shared catalogue or reuse claimed tier IDs. */
final class Studio {
    static final int MAX_CRATES=12;
    static final List<Integer> ITEMS=java.util.stream.IntStream.range(0,820+VANILLA.length)
        .filter(i->i<13 || i>=32 && i<82 || i>=98 && i<400 || i==810 || i==811 ||
                   i==Loot.BIRTHDAY_KEY || i==Loot.BIRTHDAY_TOKEN || i>=820).boxed().toList();
    static int limit(int item) {
        if(item==1 || item==4) return 10000;
        if(item>=32 && item<50 || item>=64 && item<70 || item==0 || item==3 || item==5 || item==12) return 64;
        if(item>=820) return switch(VANILLA[item-820]){
            case "ender_pearl","honey_bottle" -> 16;
            case "spyglass","trident","iron_sword","iron_helmet","crossbow","golden_horse_armor","elytra",
                 "cherry_boat","turtle_helmet","cake","iron_axe","golden_axe","goat_horn","golden_chestplate",
                 "netherite_helmet","netherite_sword" -> 1;
            default -> 64;
        };
        if(item>=Holiday.EGG_PRIZE && item<Holiday.GEAR_PRIZE || item==810 || item==811 ||
           item>=226 && item<250 || item==817 || item==818) return 64;
        return 1;
    }
    static int price(CompoundTag rules,int row) {
        return rules.contains("price"+row)?rules.getInt("price"+row):PRICES[row];
    }
    static List<Prize> rewards(CompoundTag rules,int id) {
        var base=bundle(id);
        if(!rules.contains("r"+id))return base;
        var list=new ArrayList<>(base);
        var pairs=rules.getIntArray("r"+id);
        for(int i=0;i<base.size();i++) if(pairs[2*i+1]>0)
            list.set(i,new Prize(pairs[2*i],pairs[2*i+1]));
        return list;
    }
    static boolean closed(CompoundTag root,long now) {
        long end=root.getCompound("studio").getLong("until");
        return root.getBoolean("off") || end>0 && now>=end;
    }
    static int goal(CompoundTag root) {
        return 20*(1+root.getInt("eventType"));
    }
    static int xp(CompoundTag rules){return rules.contains("xp")?rules.getInt("xp"):500;}
    static int gems(CompoundTag rules){return rules.contains("gems")?rules.getInt("gems"):25;}

    static String manage(ServerPlayer sender,CompoundTag root,int action,String value) {
        if(!sender.isCreative() || !Administration.operator(sender))return "Opérateur en créatif requis";
        String result=edit(root,action,value,Instant.now().getEpochSecond());
        if(result.startsWith("OK")) {
            String entry=sender.getScoreboardName()+" • "+result;
            root.putString("logs",(entry+"\n"+root.getString("logs")).lines().limit(30)
                    .collect(java.util.stream.Collectors.joining("\n")));
        }
        return result;
    }
    // Revision is checked before any writes so two operators cannot silently overwrite one another.
    static String edit(CompoundTag root,int action,String request,long now) {
        var rules=root.getCompound("studio");
        String message;
        try {
            var a=request.split(":",-1);
            if(Integer.parseInt(a[0])!=rules.getInt("rev"))return "Modification concurrente • Réouvrir l’éditeur";
            int id=Integer.parseInt(a[1]);
            int n=Integer.parseInt(a[2]);
            int value=Integer.parseInt(a[3]);
            switch(action) {
                case 0 -> {
                    if(id<=0 || id>=TRACKS.length || n<1 || n>100000 || value<0 || value>1)return "Pass ou prix invalide";
                    rules.putInt("price"+id,n);
                    rules.putBoolean("stop"+id,value==1);
                    message=TRACKS[id]+" • "+n+" cristaux"+(value==1?" • Vente suspendue":"");
                }
                case 1 -> {
                    int amount=Integer.parseInt(a[4]);
                    if(id<0 || id>=REWARD_COUNT || n<0 || n>=bundle(id).size())return "Palier invalide";
                    if(value!=-1 && (!ITEMS.contains(value) || amount<1 || amount>limit(value)))return "Lot invalide";
                    int[] pairs=Arrays.copyOf(rules.getIntArray("r"+id),6);
                    pairs[2*n]=value==-1?0:value;
                    pairs[2*n+1]=value==-1?0:amount;
                    if(pairs[1]+pairs[3]+pairs[5]==0)rules.remove("r"+id);
                    else rules.putIntArray("r"+id,pairs);
                    message="Lot "+(id+1)+" • "+rewards(rules,id).get(n).title();
                }
                case 2 -> {
                    int base=Integer.parseInt(a[4]);
                    String name=a[5].strip();
                    int count=rules.getInt("count");
                    if(id<0 || id>count || id>=MAX_CRATES || n<1 || n>100000 || base<0 || base>=Loot.TYPES.length ||
                        !ITEMS.contains(value) || !name.matches("[\\p{L}0-9 _'-]{1,22}"))return "Nom, prix ou lot invalide";
                    for(int i=0;i<count;i++) if(i!=id && rules.getString("name"+i).equalsIgnoreCase(name))return "Nom déjà utilisé";
                    rules.putInt("count",Math.max(id+1,count));
                    rules.putString("name"+id,name);
                    rules.putInt("base"+id,base);
                    rules.putInt("cost"+id,n);
                    rules.putInt("bonus"+id,value);
                    message="Crate "+name+" • "+n+" pièces";
                }
                case 3 -> {
                    int duration=Integer.parseInt(a[4]);
                    if(id<0 || id>1 || n<1 || n>10000 || value<0 || value>1000 || duration<1 || duration>720)return "Paramètres invalides";
                    root.putInt("eventType",id);
                    root.putBoolean("off",false);
                    rules.putLong("until",now+duration*3600L);
                    rules.putInt("xp",n);
                    rules.putInt("gems",value);
                    message="Événement • "+duration+" h";
                }
                case 4 -> {
                    if(id<0 || id>=rules.getInt("count"))return "Crate inconnue";
                    rules.putBoolean("disabled"+id,!rules.getBoolean("disabled"+id));
                    message=rules.getString("name"+id)+(rules.getBoolean("disabled"+id)?" • Fermée":" • Ouverte");
                }
                default -> {return "Action invalide";}
            }
        } catch(NumberFormatException | IndexOutOfBoundsException error) {return "Valeurs invalides";}
        rules.putInt("rev",rules.getInt("rev")+1);
        root.put("studio",rules);
        return "OK • "+message;
    }
}
