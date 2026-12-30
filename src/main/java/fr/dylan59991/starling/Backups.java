package fr.dylan59991.starling;

import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

/** Restorable copies of Starling's SavedData, stored separately from the live ledger. */
@Mod.EventBusSubscriber(modid="starling")
public final class Backups {
    @SubscribeEvent public static void onSave(LevelEvent.Save e) {
        if(!(e.getLevel() instanceof ServerLevel level) || level!=level.getServer().overworld())return;
        var data=level.getDataStorage().get(PassData::new,"starling_pass");
        if(data==null || !data.root.contains("players"))return;
        var folder=level.getServer().getWorldPath(LevelResource.ROOT).resolve("starling-backups");
        try { write(folder,data.root,System.currentTimeMillis()); }
        catch(IOException ex){com.mojang.logging.LogUtils.getLogger().error("Sauvegarde Starling impossible",ex);}
    }
    static void write(Path folder,CompoundTag root,long now) throws IOException {
        Files.createDirectories(folder);
        var wrapper=new CompoundTag();
        wrapper.put("data",root);
        NbtUtils.addCurrentDataVersion(wrapper);
        var temp=Files.createTempFile(folder,"starling-", ".tmp");
        try {
            NbtIo.writeCompressed(wrapper,temp.toFile());
            Files.move(temp,folder.resolve("starling_pass-"+now+".dat"),StandardCopyOption.REPLACE_EXISTING);
        } finally {Files.deleteIfExists(temp);}
        try(var stream=Files.list(folder)){
            var older=stream.filter(p->p.getFileName().toString().matches("starling_pass-[0-9]{13}\\.dat"))
                    .sorted(Comparator.reverseOrder()).skip(10).toList();
            for(var p:older)Files.deleteIfExists(p);
        }
    }
}
