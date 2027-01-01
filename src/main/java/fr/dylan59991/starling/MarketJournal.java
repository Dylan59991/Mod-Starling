package fr.dylan59991.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;

final class MarketJournal {
    private static final String HEADER="date_utc;joueur_uuid;operation;articles;pieces_debitees;cristaux_debites;solde_pieces;solde_cristaux\r\n";
    private static Path directory(ServerPlayer p){
        return p.server.getWorldPath(LevelResource.ROOT).resolve("starling-market");
    }
    static void append(Path folder,long now,String uuid,String action,String details,int beforeCoins,int beforeGems,int coins,int gems) throws IOException {
        Files.createDirectories(folder);
        var file=folder.resolve("journal.csv");
        String text=details.replace('\r',' ').replace('\n',' ').replace("\"","\"\"");
        String row=Instant.ofEpochSecond(now)+";"+uuid+";"+action+";\""+text+"\";"+
                Math.max(0,beforeCoins-coins)+";"+Math.max(0,beforeGems-gems)+";"+coins+";"+gems+"\r\n";
        Files.writeString(file,(Files.exists(file)?"":HEADER)+row,StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }
    static String record(ServerPlayer p,String action,String details,long now,int coins,int gems,String result){
        var t=PassData.state(p).tag();
        try{
            append(directory(p),now,p.getStringUUID(),action,details,coins,gems,t.getInt("coins"),t.getInt("gems"));
        }catch(IOException e){
            com.mojang.logging.LogUtils.getLogger().error("Écriture du journal du marché impossible",e);
            return result+"\nJournal indisponible";
        }
        return result;
    }
    static Path export(Path folder,long now) throws IOException {
        Files.createDirectories(folder);
        var journal=folder.resolve("journal.csv");
        var target=folder.resolve("transactions-"+now+".csv");
        if(Files.exists(journal))Files.copy(journal,target,StandardCopyOption.REPLACE_EXISTING);
        else Files.writeString(target,HEADER,StandardCharsets.UTF_8);
        return target;
    }
    static String export(ServerPlayer p){
        try{
            return "Export CSV • starling-market/"+export(directory(p),System.currentTimeMillis()).getFileName();
        }catch(IOException e){
            com.mojang.logging.LogUtils.getLogger().error("Export du marché impossible",e);
            return "Export impossible • Consulte le journal serveur";
        }
    }
}
