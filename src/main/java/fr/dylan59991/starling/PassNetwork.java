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
import java.util.*;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID)
public final class PassNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("starling", "pass"), () -> "6", "6"::equals, "6"::equals);
    record Request(String action, int id, int season,String target) {}
    record Response(CompoundTag state, String message, boolean open) {}
    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> REFRESH = new WeakHashMap<>();

    static void register() {
        CHANNEL.messageBuilder(Request.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((r,b) -> { b.writeUtf(r.action,16); b.writeInt(r.id); b.writeInt(r.season); b.writeUtf(r.target,64); })
                .decoder(b -> new Request(b.readUtf(16), b.readInt(), b.readInt(),b.readUtf(64)))
                .consumerMainThread((r,c) -> {
                    ServerPlayer player = c.get().getSender();
                    if (player == null || !player.isAlive() || player.isSpectator()) return;
                    // A passive refresh and a purchase can arrive during the same server tick.
                    var limiter=r.action.equals("refresh")?REFRESH:LAST;
                    if (limiter.getOrDefault(player, -1) == player.tickCount) return;
                    limiter.put(player, player.tickCount);
                    var state = PassData.state(player);
                    String message = state.tag().getInt("season") != r.season ? "Nouvelle saison"
                             : r.action.equals("studio") ? Studio.manage(player,state.data().root,r.id,r.target)
                             : r.action.equals("admin") ? Administration.act(player,state.data().root,r.target,r.id)
                            : state.data().root.getBoolean("paused") && !Administration.allowed(player,state.data().root)
                                ? "Pass en maintenance"
                                : (r.action.equals("reward") || r.action.equals("all") || r.action.equals("event"))
                                    && !r.target.equals(""+state.data().root.getCompound("studio").getInt("rev")) ? "Offre modifiée • Vérifie les détails"
                                : !Set.of("refresh","read","reward","all","mission","bonus","event","challenge","chest","elite").contains(r.action) ? "Utilise /boutique"
                                : state.act(player, r.action, r.id);
                    state=PassData.state(player);
                    send(player, state, message, false);
                }).add();
        CHANNEL.messageBuilder(Response.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((r,b) -> { b.writeNbt(r.state); b.writeUtf(r.message); b.writeBoolean(r.open); })
                .decoder(b -> new Response(b.readNbt(), b.readUtf(), b.readBoolean()))
                .consumerMainThread((r,c) -> PassScreen.receive(r)).add();
    }

    static void request(String action, int id, int season,String value) {
        CHANNEL.sendToServer(new Request(action,id,season,value));
    }

    static void admin(int id,int season,String target) {
        CHANNEL.sendToServer(new Request("admin",id,season,target));
    }

    private static void send(ServerPlayer p, PassData.State state, String message, boolean open) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Response(state.snapshot(p), message, open));
    }

    @SubscribeEvent public static void promotions(net.minecraftforge.event.TickEvent.PlayerTickEvent e) {
        if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END || !(e.player instanceof ServerPlayer player)
                || player.tickCount%600!=40)return;
        var state=PassData.state(player);
        long now=java.time.Instant.now().getEpochSecond();
        String alert=Club.alert(state.tag(),now,state.data().root.getCompound(MarketOffice.KEY));
        if(state.tag().getBoolean("remind")){
            String reminder=FlashSales.reminder(state.tag(),MarketNetwork.rules(state.data().root),now);
            if(!reminder.isEmpty())player.sendSystemMessage(net.minecraft.network.chat.Component.literal(reminder));
        }
        if(!alert.isEmpty())player.sendSystemMessage(net.minecraft.network.chat.Component.literal(alert));
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("pass").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            send(p, PassData.state(p), "", true);
            return 1;
        }));
    }
}
