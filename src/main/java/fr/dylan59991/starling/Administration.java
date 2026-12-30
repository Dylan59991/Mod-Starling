package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.time.Instant;
import java.util.stream.Collectors;

/** Administrative requests use a fixed vocabulary, never raw server commands. */
final class Administration {
    static boolean operator(ServerPlayer p) {
        return p.hasPermissions(2) || p.server.isSingleplayerOwner(p.getGameProfile());
    }

    static boolean allowed(ServerPlayer p,CompoundTag root) {
        return p.isCreative() && (operator(p) || root.getBoolean("delegate"+p.getStringUUID()));
    }

    static void describe(ServerPlayer p,CompoundTag root,CompoundTag out) {
        out.putBoolean("creative",p.isCreative());
        out.putBoolean("admin",allowed(p,root));
        out.putBoolean("paused",root.getBoolean("paused"));
        out.put("studio",root.getCompound("studio").copy());
        out.putBoolean("off",Studio.closed(root,Instant.now().getEpochSecond()));
        out.putInt("eventType",root.getInt("eventType"));
        if(!allowed(p,root)) return;
        out.putBoolean("operator",operator(p));
        out.putString("logs",root.getString("logs"));
        out.putInt("total",root.getCompound("players").size());
        var players=p.server.getPlayerList().getPlayers();
        out.putInt("online",players.size());
        out.putString("players",players.stream().map(ServerPlayer::getScoreboardName).sorted().collect(Collectors.joining("\n")));
        for(var online:players) {
            var profile=root.getCompound("players").getCompound(online.getStringUUID());
            out.putInt("balance:"+online.getScoreboardName(),profile.getInt("gems"));
            out.putBoolean("delegate:"+online.getScoreboardName(),root.getBoolean("delegate"+online.getStringUUID()));
        }
    }

    static String act(ServerPlayer sender, CompoundTag root,String targetName,int action) {
        if(!allowed(sender,root)) return "Accès refusé";
        ServerPlayer target=sender.server.getPlayerList().getPlayerByName(targetName);
        if(target==null) return "Joueur hors ligne";
        if(action>=4 && !operator(sender)) return "Opérateur requis";
        var profile=PassData.state(target);
        String log;
        switch(action) {
            case 0 -> { Rewards.deliver(target,profile,new Catalog.Prize(0,1)); log="Coffre offert"; }
            case 1 -> { profile.earn(250,0); log="+250 XP"; }
            case 2 -> { profile.earn(1000,0); log="+1 niveau (plafonné)"; }
            case 3 -> { profile.earn(0,100); log="+100 cristaux"; }
            case 4 -> {
                root.putBoolean("off",!Studio.closed(root,Instant.now().getEpochSecond()));
                root.getCompound("studio").remove("until");
                log=root.getBoolean("off")?"Événement désactivé":"Événement activé";
            }
            case 5 -> {
                root.putInt("eventType",1-root.getInt("eventType"));
                log="Événement modifié";
            }
            case 6 -> {
                root.putBoolean("paused",!root.getBoolean("paused"));
                log=root.getBoolean("paused")?"Maintenance du pass":"Pass disponible";
            }
            case 7 -> {
                String key="delegate"+target.getStringUUID();
                root.putBoolean(key,!root.getBoolean(key));
                log=root.getBoolean(key)?"Gestion des cadeaux accordée":"Gestion des cadeaux retirée";
            }
            case 8 -> {
                sender.server.getPlayerList().broadcastSystemMessage(Component.literal("§6Starling Pass §f• Découvrez vos récompenses avec /pass !"),false);
                log="Annonce du pass envoyée";
            }
            case 9 -> {
                root.putInt("initialSeason",root.getInt("season")+1);
                root.putLong("start",Instant.now().getEpochSecond()/Catalog.DAY);
                log="Nouvelle saison";
            }
            case 10 -> {
                int duration=root.getInt("duration");
                root.putInt("duration",duration==0?45:duration+7);
                log="Saison prolongée de 7 jours";
            }
            default -> { return "Action inconnue"; }
        }
        String line=sender.getScoreboardName()+" • "+log+(action<4 || action==7?" → "+targetName:"");
        root.putString("logs",(line+"\n"+root.getString("logs")).lines().limit(30).collect(Collectors.joining("\n")));
        return log;
    }
}
