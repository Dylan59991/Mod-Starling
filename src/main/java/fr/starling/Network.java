package fr.starling;

import com.mojang.brigadier.arguments.LongArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

class Network {
  static final SimpleChannel NET =
      NetworkRegistry.newSimpleChannel(
          new ResourceLocation("starling", "shop"), () -> "0230", "0230"::equals, "0230"::equals);

  record Request(long session, String op, int id, int qty, String text) {}

  record View(CompoundTag data) {}

  record Session(String theme, long token) {}

  static final Map<ServerPlayer, Session> sessions = new WeakHashMap<>();

  static void init() {
    NET.messageBuilder(Request.class, 0, NetworkDirection.PLAY_TO_SERVER)
        .encoder(
            (r, b) -> {
              b.writeLong(r.session);
              b.writeUtf(r.op, 30);
              b.writeInt(r.id);
              b.writeInt(r.qty);
              b.writeUtf(r.text, 150);
            })
        .decoder(
            b -> new Request(b.readLong(), b.readUtf(30), b.readInt(), b.readInt(), b.readUtf(150)))
        .consumerMainThread(
            (r, c) -> {
              var p = c.get().getSender();
              var s = sessions.get(p);
              if (s != null && s.token == r.session && p.isAlive() && !p.isSpectator()) {
                if (r.op.equals("close")) sessions.remove(p);
                else if (s.theme.equals("lucky")) Lucky.handle(p, r);
                else if (r.op.equals("lucky")) Lucky.open(p, 0, 7);
                else if (s.theme.equals("mastery")) CraftMastery.handle(p, r);
                else if (s.theme.equals("crates")) Crates.handle(p, r);
                else if (r.op.equals("crates")) Crates.open(p, "shop");
                else if (s.theme.equals("companions")) Pets.handle(p, r);
                else if (r.op.equals("companions")) Pets.open(p, 0, -1);
                else new Economy(p, s.theme).handle(r);
              }
            })
        .add();
    NET.messageBuilder(View.class, 1, NetworkDirection.PLAY_TO_CLIENT)
        .encoder((v, b) -> b.writeNbt(v.data))
        .decoder(b -> new View(b.readNbt(new net.minecraft.nbt.NbtAccounter(16777216L))))
        .consumerMainThread(
            (v, c) ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ShopScreen.receive(v.data)))
        .add();
    MinecraftForge.EVENT_BUS.addListener(Network::commands);
    MinecraftForge.EVENT_BUS.addListener(
        (PlayerEvent.PlayerLoggedInEvent e) -> {
          if (e.getEntity() instanceof ServerPlayer p) {
            new Economy(p, "market");
            CraftMastery.syncTracker(p);
          }
        });
    MinecraftForge.EVENT_BUS.addListener(
        (PlayerEvent.PlayerLoggedOutEvent e) -> sessions.remove(e.getEntity()));
  }

  static void commands(RegisterCommandsEvent e) {
    for (String name : List.of("craft", "crafts"))
      e.getDispatcher()
          .register(
              Commands.literal(name)
                  .then(
                      Commands.literal("stop")
                          .executes(
                              c -> CraftMastery.untrack(c.getSource().getPlayerOrException())))
                  .executes(c -> CraftMastery.open(c.getSource().getPlayerOrException())));
    for (String name : List.of("crates", "crate", "quetes"))
      e.getDispatcher()
          .register(
              Commands.literal(name)
                  .executes(
                      c ->
                          Crates.open(
                              c.getSource().getPlayerOrException(),
                              name.equals("quetes") ? "jobs" : "home")));
    for (String name : List.of("familiers", "familier", "pets"))
      e.getDispatcher()
          .register(
              Commands.literal(name)
                  .executes(c -> Pets.open(c.getSource().getPlayerOrException(), 0, -1)));
    extra(e);
    Lucky.commands(e);
    e.getDispatcher()
        .register(
            Commands.literal("money")
                .executes(
                    c -> {
                      var p = c.getSource().getPlayerOrException();
                      p.sendSystemMessage(
                          Component.literal(
                              "§6Solde • "
                                  + new Economy(p, "market").user.getLong("money")
                                  + " $"));
                      return 1;
                    }));
    e.getDispatcher()
        .register(
            Commands.literal("eco")
                .requires(src -> src.hasPermission(2))
                .then(
                    Commands.literal("give")
                        .then(
                            Commands.argument(
                                    "montant", LongArgumentType.longArg(1, 1000000000000L))
                                .executes(
                                    c ->
                                        give(
                                            c.getSource().getPlayerOrException(),
                                            LongArgumentType.getLong(c, "montant"))))
                        .then(
                            Commands.argument("joueur", EntityArgument.player())
                                .then(
                                    Commands.argument(
                                            "somme", LongArgumentType.longArg(1, 1000000000000L))
                                        .executes(
                                            c ->
                                                give(
                                                    EntityArgument.getPlayer(c, "joueur"),
                                                    LongArgumentType.getLong(c, "somme")))))));
    for (String name : List.of("boutique"))
      e.getDispatcher()
          .register(
              Commands.literal(name)
                  .executes(
                      c -> {
                        var p = c.getSource().getPlayerOrException();
                        if (p.isSpectator()) return 0;
                        var s =
                            new Session(
                                name.equals("boutique") ? "market" : name,
                                UUID.randomUUID().getLeastSignificantBits());
                        sessions.put(p, s);
                        new Economy(p, s.theme).send("", true);
                        return 1;
                      }));
    e.getDispatcher()
        .register(
            Commands.literal("pay")
                .then(
                    Commands.argument("joueur", EntityArgument.player())
                        .then(
                            Commands.argument(
                                    "montant", LongArgumentType.longArg(1, 1000000000000L))
                                .executes(
                                    c -> {
                                      var p = c.getSource().getPlayerOrException();
                                      String msg =
                                          new Economy(p, "market")
                                              .pay(
                                                  EntityArgument.getPlayer(c, "joueur"),
                                                  LongArgumentType.getLong(c, "montant"));
                                      p.sendSystemMessage(Component.literal(msg));
                                      return msg.startsWith("Paiement envoyé") ? 1 : 0;
                                    }))));
  }

  static void view(ServerPlayer p, CompoundTag data) {
    NET.send(PacketDistributor.PLAYER.with(() -> p), new View(data));
  }

  static int give(ServerPlayer p, long value) {
    var e = new Economy(p, "market");
    e.money(e.user, value);
    e.log(e.user, "Crédit administratif • +" + value + " $", 1);
    p.sendSystemMessage(Component.literal("Solde • " + e.user.getLong("money") + " $"));
    return 1;
  }

  static int open(ServerPlayer p, String page) {
    if (page.equals("passadmin") && !p.isCreative()) return 0;
    if (p.isSpectator()) return 0;
    sessions.put(p, new Session("market", UUID.randomUUID().getLeastSignificantBits()));
    var e = new Economy(p, "market");
    e.initialPage = page;
    e.send("", true);
    return 1;
  }

  static int feedback(net.minecraft.commands.CommandSourceStack c, String msg) {
    c.sendSuccess(() -> Component.literal(msg), false);
    return 1;
  }

  static void extra(RegisterCommandsEvent event) {
    var d = event.getDispatcher();
    var root =
        Commands.literal("pass").executes(c -> open(c.getSource().getPlayerOrException(), "pass"));
    for (String k :
        List.of(
            "quests",
            "history",
            "communautaire",
            "mineur",
            "evolutif",
            "batisseur",
            "restaurateur",
            "cuisinier",
            "cartographe"))
      root.then(
          Commands.literal(k)
              .executes(c -> open(c.getSource().getPlayerOrException(), "pass" + k)));
    var admin =
        Commands.literal("admin")
            .requires(s -> s.hasPermission(2))
            .executes(c -> open(c.getSource().getPlayerOrException(), "passadmin"));
    for (String k : List.of("start", "stop", "reload"))
      admin.then(
          Commands.literal(k)
              .executes(
                  c -> {
                    try {
                      var pass = Pass.player(c.getSource().getPlayerOrException());
                      return feedback(c.getSource(), pass.admin(k));
                    } catch (IllegalArgumentException ex) {
                      return feedback(c.getSource(), ex.getMessage());
                    }
                  }));
    for (String op : List.of("premium", "addxp", "setlevel")) {
      var arg = Commands.argument("joueur", EntityArgument.player());
      if (op.equals("premium"))
        arg.executes(
            c -> {
              Pass.player(EntityArgument.getPlayer(c, "joueur")).state.putBoolean("own1", true);
              return feedback(c.getSource(), "Premium activé");
            });
      else
        arg.then(
            Commands.argument(
                    "valeur",
                    com.mojang.brigadier.arguments.IntegerArgumentType.integer(
                        0, op.equals("setlevel") ? 350 : 10000000))
                .executes(
                    c -> {
                      var a = Pass.player(EntityArgument.getPlayer(c, "joueur"));
                      int n =
                          com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(
                              c, "valeur");
                      if (op.equals("setlevel"))
                        a.state.putInt("prestige", Math.max(0, (n - 51) / 50));
                      a.set(op.equals("setlevel") ? (n == 0 ? 0 : Pass.goal(n)) : a.xp() + n);
                      return feedback(c.getSource(), "XP du pass • " + a.xp());
                    }));
      admin.then(Commands.literal(op).then(arg));
    }
    d.register(root.then(admin));
    var sell = Commands.literal("sell");
    for (String k : List.of("hand", "all"))
      sell.then(
          Commands.literal(k)
              .executes(
                  c -> {
                    var e = new Economy(c.getSource().getPlayerOrException(), "market");
                    e.update();
                    return feedback(c.getSource(), e.sellAll(k.equals("hand")));
                  }));
    d.register(sell);
    for (String k : List.of("set", "remove")) {
      var amount =
          Commands.argument("montant", LongArgumentType.longArg(0, 1000000000000L))
              .executes(
                  c -> {
                    var e = new Economy(EntityArgument.getPlayer(c, "joueur"), "market");
                    long v = LongArgumentType.getLong(c, "montant");
                    long balance = k.equals("set") ? v : Math.max(0, e.user.getLong("money") - v);
                    e.user.putLong("money", balance);
                    e.log(e.user, "Solde modifié • " + balance + " $", 1);
                    return feedback(c.getSource(), "Solde • " + balance + " $");
                  });
      d.register(
          Commands.literal("eco")
              .requires(s -> s.hasPermission(2))
              .then(
                  Commands.literal(k)
                      .then(Commands.argument("joueur", EntityArgument.player()).then(amount))));
    }
  }
}
