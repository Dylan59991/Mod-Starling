package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;
import static fr.dylan59991.starling.Pets.*;
import static fr.dylan59991.starling.Bestiary.*;

final class PetLab {
    static final String[] PATHS={"Offensive","Polyvalente","Défensive"};
    static final String[] MAP={"Forêt enchantée","Monts glacés","Ruines oubliées","Désert mystique","Volcan d’ébène"};
    static final int[] MIN={1,20,40,20,60};
    static final String[] ATTR={"xp","stage","mode","fusion","asc","skin","fx","pose","bonus","copy","branch0_","branch1_","branch2_","spent"};
    static boolean busy(CompoundTag t,int id){
        return t.getInt("away")==id || Arrays.stream(t.getIntArray("team")).anyMatch(n->n==id);
    }
    static int stat(CompoundTag t,int id,int slot,int value){
        int tree=slot==1?0:slot==0 || slot==2?2:1;
        return value*(100+2*t.getInt("branch"+tree+"_"+id)+10*t.getInt("asc"+id)+25*t.getInt("fusion"+id))/100;
    }
    static void clear(CompoundTag t,int id){
        for(String k:ATTR)t.remove(k+id);
    }
    static int points(CompoundTag t,int id){return level(t,id)+t.getInt("bonus"+id)-t.getInt("spent"+id);}
    static String act(CompoundTag wallet,CompoundTag t,String action,int id,int opt,long now,boolean track){
        if(action.equals("labBuy")){
            if(owned(t,id))return "Déjà obtenu";
            if(ownedCount(t)>=t.getInt("capacity"))return "Collection pleine";
            if(!pay(wallet,"gems",price(id)))return "Cristaux insuffisants";
            award(t,id);return name(id)+" obtenu";
        }
        if(action.equals("labEgg")){
            if(opt<8 || opt>9 || !pay(wallet,"coins",eggPrice(opt)))return "Il faut 900 pièces";
            add(t,"egg"+opt,1);return "Œuf obtenu";
        }
        if(action.equals("labPack")){
            if(!pay(wallet,"coins",1800))return "Il faut 1 800 pièces";
            add(t,"egg8",1);add(t,"egg9",1);add(t,"dust",15);return "Pack obtenu";
        }
        if(!owned(t,id))return "Familier indisponible";
        if(action.equals("labCollect")){
            int[] team=t.getIntArray("team");
            if(team.length==0 || now<t.getLong("endTeam"))return "Expédition indisponible";
            int reward=(1+t.getInt("map"))*team.length;
            for(int pet:team)train(t,pet,100*reward);
            t.remove("team");add(wallet,"coins",250*reward);add(t,"dust",reward);
            if(track)PassData.advance(wallet,"petTrip",1);
            return "+"+250*reward+" pièces • +"+reward+" poudres";
        }
        if(busy(t,id))return "En expédition";
        switch(action){
            case "labTree" -> {
                if(opt>=3 || t.getInt("branch"+opt+"_"+id)>=15 || points(t,id)<1)return "Point indisponible";
                add(t,"branch"+opt+"_"+id,1);add(t,"spent"+id,1);
                if(track)PassData.advance(wallet,"petSkill",1);
                return PATHS[opt]+" +2 %";
            }
            case "labFuse" -> {
                if(t.getInt("fusion"+id)>=4 || t.getInt("copy"+id)<1 || !pay(t,"dust",10))return "Un doublon et 10 poudres requis • max. 4";
                add(t,"copy"+id,-1);add(t,"fusion"+id,1);return "Fusion réussie • +25 %";
            }
            case "labAsc" -> {
                if(stage(t,id)<4 || t.getInt("asc"+id)>=5 || !pay(t,"dust",40))return "Stade IV et 40 poudres requis • max. 5";
                add(t,"asc"+id,1);return "Ascension • +10 %";
            }
            case "labBreed" -> {
                if(!owned(t,opt) || id==opt || busy(t,opt) || t.contains("birth") || !pay(t,"dust",5))return "Deux parents libres et 5 poudres requis";
                int elem=element(java.util.concurrent.ThreadLocalRandom.current().nextBoolean()?id:opt);
                t.putInt("child",elem);t.putLong("birth",now+43200);return "Naissance dans 12 h";
            }
            case "labBirth" -> {
                if(!t.contains("birth") || now<t.getLong("birth") || ownedCount(t)>=t.getInt("capacity") && ownedCount(t)<COUNT)return "Vérifie le délai et la capacité";
                int child=draw(4+t.getInt("child"),java.util.concurrent.ThreadLocalRandom.current());
                award(t,child);t.remove("birth");
                if(track)PassData.advance(wallet,"petHatch",1);
                return name(child)+" est né";
            }
            case "labTrip" -> {
                if(t.contains("team") || t.getInt("away")>=0 || opt>=5)return "Expédition indisponible";
                int[] team=team(t,id);
                for(int member:team)if(level(t,member)<MIN[opt])return "Niveau requis pour chaque membre • "+MIN[opt];
                t.putIntArray("team",team);t.putLong("endTeam",now+7200L*(1+opt));t.putInt("map",opt);
                if(busy(t,t.getInt("active")))t.putInt("active",-1);
                return "Expédition lancée";
            }
            case "labJoin" -> {
                var team=team(t,id);
                if(!owned(t,opt) || busy(t,opt) || id==opt)return "Sélection invalide";
                if(Arrays.stream(team).anyMatch(x->x==opt))t.putIntArray("crew"+id,Arrays.stream(team).filter(x->x!=opt).toArray());
                else if(team.length<3)t.putIntArray("crew"+id,java.util.stream.IntStream.concat(Arrays.stream(team),java.util.stream.IntStream.of(opt)).toArray());
                return "Équipe • "+team(t,id).length+"/3";
            }
            case "labSkin","labFx","labPose" -> {
                if(opt>2)return "Style inconnu";
                String k=action.equals("labSkin")?"skin":action.equals("labFx")?"fx":"pose";
                t.putInt(k+id,opt);return "Personnalisation enregistrée";
            }
        }
        return "Action inconnue";
    }
    static int price(int id){return (rarity(id)+1)*250;}
    static int[] team(CompoundTag t,int id){
        return java.util.stream.IntStream.concat(java.util.stream.IntStream.of(id),Arrays.stream(t.getIntArray("crew"+id))).distinct().filter(i->owned(t,i)).limit(3).toArray();
    }
    static void describe(ServerPlayer p,CompoundTag out){
        out.putBoolean("op",p.hasPermissions(2) && p.isCreative());
        out.putIntArray("players",p.server.getPlayerList().getPlayers().stream().mapToInt(ServerPlayer::getId).toArray());
        for(var other:p.server.getPlayerList().getPlayers()){
            String k="p"+other.getId();
            out.putString(k,other.getScoreboardName());
            var pets=PassData.state(other).tag().getCompound("pets");
            if(validOffer(pets)){
                out.putInt(k+"give",pets.getInt("offer"));
                out.putInt(k+"want",pets.getInt("want"));
                out.putInt(k+"level",level(pets,pets.getInt("offer")-1));
                out.putInt(k+"token",pets.getInt("token"));
            }
        }
    }
    static boolean validOffer(CompoundTag t){
        int id=t.getInt("offer")-1;
        return owned(t,id) && !busy(t,id) && id!=t.getInt("active") && t.getInt("rev")==t.getInt("token");
    }
    static void move(CompoundTag from,CompoundTag to,int id){
        for(int i=0;i<5;i++)PetGear.takeOff(from,id,i);
        for(String k:ATTR)to.putInt(k+id,from.getInt(k+id));
        for(int i=0;i<4;i++){String key="skill"+id+"_"+i;to.putInt(key,from.getInt(key));from.remove(key);}
        to.putBoolean("seen"+id,true);
        clear(from,id);
        from.remove("offer");
    }
    static String online(ServerPlayer p,String action,int id,int option){
        var t=data(PassData.state(p).tag());
        if(action.equals("tradeCancel")){t.remove("offer");return "Offre annulée";}
        if(action.equals("tradeOffer")){
            if(!owned(t,id) || option<0 || option>=COUNT || owned(t,option) || busy(t,id) || t.getInt("active")==id)return "Propose un familier libre contre une espèce manquante";
            t.putInt("offer",id+1);t.putInt("want",option+1);t.putInt("token",t.getInt("rev")+1);
            return "Offre publiée • toute modification annule l’offre";
        }
        var target=p.server.getPlayerList().getPlayers().stream().filter(other->other.getId()==id).findFirst().orElse(null);
        if(target==null)return "Joueur hors ligne";
        var u=data(PassData.state(target).tag());
        if(action.equals("tradeAccept")){
            int a=u.getInt("offer")-1,b=u.getInt("want")-1;
            if(p==target || !validOffer(u) || option!=u.getInt("token") || !owned(t,b) || owned(t,a) || owned(u,b) || busy(t,b) || t.getInt("active")==b)return "Offre expirée ou incompatible";
            move(u,t,a);move(t,u,b);add(u,"rev",1);
            String line=name(a)+" ⇄ "+name(b);
            t.putString("deal",line);u.putString("deal",line);
            target.sendSystemMessage(net.minecraft.network.chat.Component.literal(line));
            return line;
        }
        if(!p.hasPermissions(2) || !p.isCreative() || option<0 || option>=COUNT)return "Accès refusé";
        switch(action){
            case "opGive" -> award(u,option);
            case "opTrain" -> train(u,option,100);
            case "opDust" -> add(u,"dust",10);
            case "opPoint" -> add(u,"bonus"+option,1);
            case "opEnd" -> {u.putLong("arrival",0);u.putLong("endTeam",0);}
            case "opEgg" -> add(u,"egg"+element(option),1);
            default -> {return "Action inconnue";}
        }
        add(u,"rev",1);return "Mise à jour • "+target.getScoreboardName();
    }
}
