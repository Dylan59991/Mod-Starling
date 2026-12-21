package fr.starling;

import static fr.starling.Economy.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid = "starling")
public class Pets {
  static final String[] ids = {
    "mystery_egg",
    "christmas_egg",
    "haunted_egg",
    "spring_egg",
    "mythic_egg",
    "boss_egg",
    "divine_egg",
    "berry_bite",
    "prism_egg",
    "prestige_egg_1",
    "prestige_egg_2",
    "prestige_egg_3",
    "prestige_egg_4",
    "prestige_egg_5"
  };
  static final String[] titles = {
    "Mystère",
    "Noël",
    "Halloween",
    "Pâques",
    "Mythique",
    "Boss",
    "Divin",
    "Bouchée de baies",
    "Prisme",
    "Prestige I",
    "Prestige II",
    "Prestige III",
    "Prestige IV",
    "Prestige V"
  };
  static final String[] eggs =
      Arrays.stream(titles).map(x -> "Œuf de familier • " + x).toArray(String[]::new);
  static final int[] prices = {
    900, 1650, 1650, 1650, 12500, 30000, 75000, 120, 3500, 40000, 60000, 80000, 100000, 120000
  };
  static final String[] rarity = {
    "Commun", "Peu commun", "Rare", "Épique", "Légendaire", "Mythique", "Divin"
  };
  static final int[] weights = {400, 250, 180, 100, 50, 19, 10};
  static final String[] grades = {"Normal", "Amélioré", "Shiny", "Rainbow", "Céleste"};
  static final String[] skills = {
    "Fortune",
    "Régénération",
    "Vitesse",
    "Collecteur",
    "Agriculture",
    "Combat",
    "Protection",
    "Mineur",
    "Chance",
    "Expérience"
  };
  static final String[] tasks = {
    "Miner des minerais",
    "Vaincre des monstres",
    "Explorer des zones",
    "Nourrir les familiers",
    "Terminer une quête"
  };
  static final String[] keys = {"ores", "mobs", "travel", "feed", "quests"};
  static final int[] targets = {12, 6, 5, 3, 1};
  static final String[] zones = {"Classique", "Noël", "Halloween", "Pâques"};

  record Pet(String name, String type, int rank, int skill) {
    int second() {
      return skill == 5 ? 1 : (skill + 3) % 10;
    }
  }

  static final Pet[] roster;

  static {
    try (var read =
        new BufferedReader(
            new InputStreamReader(
                Pets.class.getResourceAsStream("/companions.txt"), StandardCharsets.UTF_8))) {
      roster =
          read.lines()
              .filter(line -> !line.isBlank())
              .map(
                  line -> {
                    var row = line.split("[|]");
                    return new Pet(
                        row[0], row[1], Integer.parseInt(row[2]), Integer.parseInt(row[3]));
                  })
              .toArray(Pet[]::new);
    } catch (IOException ex) {
      throw new ExceptionInInitializerError(ex);
    }
  }

  static final DeferredRegister<EntityType<?>> entities =
      DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "starling");
  static final RegistryObject<EntityType<Companion>> type =
      entities.register(
          "companion",
          () ->
              EntityType.Builder.<Companion>of(Companion::new, MobCategory.MISC)
                  .sized(.65f, .85f)
                  .noSave()
                  .noSummon()
                  .clientTrackingRange(7)
                  .updateInterval(2)
                  .build("starling:companion"));

  static void register(IEventBus bus) {
    entities.register(bus);
    for (int i = 0; i < 9; i++) {
      final int k = i;
      Starling.items.put(
          ids[i],
          Starling.ITEMS.register(
              ids[i],
              () ->
                  k == 7
                      ? new Item(new Item.Properties())
                      : new Item(new Item.Properties()) {
                        @Override
                        public InteractionResultHolder<ItemStack> use(
                            Level l, Player p, InteractionHand hand) {
                          if (p instanceof ServerPlayer sp) {
                            if (k == 8) {
                              int v = sp.getRandom().nextInt(100),
                                  kind =
                                      v < 50
                                          ? 0
                                          : v < 62
                                              ? 1
                                              : v < 74
                                                  ? 2
                                                  : v < 86 ? 3 : v < 96 ? 4 : v < 99 ? 5 : 6;
                              p.getItemInHand(hand).shrink(1);
                              give(sp, kind, 1);
                              sp.sendSystemMessage(
                                  net.minecraft.network.chat.Component.literal(
                                      "§dPrisme • " + eggs[kind]));
                              sp.getCooldowns().addCooldown(this, 10);
                            } else open(sp, 1, k);
                          }
                          return InteractionResultHolder.sidedSuccess(
                              p.getItemInHand(hand), l.isClientSide);
                        }
                      }));
    }
  }

  static ItemStack egg(int i, int q) {
    return new ItemStack(Starling.items.get(ids[i]).get(), q);
  }

  static int zone(int n) {
    return n >= 80 || n < 50 ? 0 : 1 + (n - 50) / 10;
  }

  static int level(CompoundTag a) {
    return Math.min(100, 1 + a.getInt("xp") / 500);
  }

  static int count(CompoundTag d) {
    return d.getCompound("seen").size();
  }

  static int slots(CompoundTag d) {
    int c = count(d);
    return c >= 40 ? 4 : c >= 20 ? 3 : c >= 5 ? 2 : 1;
  }

  static int grade(CompoundTag a) {
    return a.getInt("grade");
  }

  static Pet pet(CompoundTag a) {
    return roster[a.getInt("n")];
  }

  static String name(CompoundTag a) {
    return a.getString("name").isEmpty() ? pet(a).name : a.getString("name");
  }

  static int power(CompoundTag a) {
    return 3 + pet(a).rank + level(a) / 10 + grade(a) * 3 + a.getInt("love") / 25;
  }

  static int effect(CompoundTag a, int skill) {
    return Wardrobe.bonus(Wardrobe.worn(a), skill)
        + (pet(a).skill == skill ? power(a) : pet(a).second() == skill ? (power(a) + 1) / 2 : 0);
  }

  static boolean free(CompoundTag a) {
    return !a.contains("trip")
        && !a.getBoolean("lock")
        && !a.getBoolean("on")
        && !a.getBoolean("fav");
  }

  static boolean matches(CompoundTag a, CompoundTag b) {
    return a.getInt("n") == b.getInt("n") && grade(a) == grade(b);
  }

  static ListTag pets(CompoundTag d) {
    return list(d, "bag");
  }

  static CompoundTag lookup(CompoundTag d, int id) {
    ListTag l = pets(d);
    int k = find(l, id);
    return k < 0 ? null : l.getCompound(k);
  }

  static int equipped(CompoundTag d) {
    int c = 0;
    for (Tag tag : pets(d)) if (((CompoundTag) tag).getBoolean("on")) c++;
    return c;
  }

  static String history(CompoundTag a) {
    return grades[grade(a)] + " • " + pet(a).name;
  }

  static int food(CompoundTag a) {
    return a.getInt("love");
  }

  static int roll(int k, net.minecraft.util.RandomSource rnd) {
    int zone = k >= 1 && k <= 3 ? k : 0, min = k == 6 ? 6 : k == 5 ? 3 : k == 4 ? 4 : 0;
    int total = 0;
    for (int j = min; j < 7; j++) total += weights[j];
    int value = rnd.nextInt(total), rank = min;
    while (value >= weights[rank]) value -= weights[rank++];
    int result = -1, count = 0;
    for (int i = 0; i < roster.length; i++)
      if (i != 118 && zone(i) == zone && roster[i].rank == rank && rnd.nextInt(++count) == 0)
        result = i;
    if (result < 0) throw new IllegalStateException("Rareté introuvable");
    return result;
  }

  static final Map<ServerPlayer, State> active = new WeakHashMap<>();

  static class State {
    final Data store;
    final CompoundTag d;
    final ArrayList<Companion> followers = new ArrayList<>();
    final ArrayList<CompoundTag> team = new ArrayList<>();
    final int[] bonus = new int[10];

    State(ServerPlayer p) {
      store =
          p.getServer()
              .overworld()
              .getDataStorage()
              .computeIfAbsent(Data::new, Data::new, "starling_pets");
      d = child(store.root, p.getStringUUID());
      refresh();
    }

    void refresh() {
      store.setDirty();
      team.clear();
      Arrays.fill(bonus, 0);
      for (Tag tg : pets(d)) {
        var a = (CompoundTag) tg;
        if (a.getBoolean("on") && team.size() < slots(d)) {
          team.add(a);
          for (int k = 0; k < 10; k++) bonus[k] = Math.min(50, bonus[k] + effect(a, k));
        }
      }
    }

    void clear() {
      for (var c : followers) c.discard();
      followers.clear();
    }

    void day() {
      long today = System.currentTimeMillis() / DAY;
      if (today != d.getLong("day")) {
        d.putLong("day", today);
        d.remove("daily");
        store.setDirty();
      }
    }
  }

  static State state(ServerPlayer p) {
    return active.computeIfAbsent(p, State::new);
  }

  static void add(CompoundTag d, String k, int q) {
    d.putInt(k, d.getInt(k) + q);
  }

  static void progress(ServerPlayer p, String key, int xp) {
    var s = state(p);
    if (s.team.isEmpty() && !key.equals("feed")) return;
    s.day();
    var daily = child(s.d, "daily");
    add(daily, key, 1);
    int boost = s.bonus[9];
    for (var a : s.team) {
      int old = level(a);
      a.putInt("xp", Math.min(49500, a.getInt("xp") + xp * (100 + boost) / 100));
      if (level(a) > old) {
        p.displayClientMessage(
            Component.literal("§d" + name(a) + "  §f• Niveau " + level(a)), true);
        for (int k = 0; k < 10; k++) s.bonus[k] = Math.min(50, total(s.team, k));
      }
    }
    s.store.setDirty();
  }

  static int total(List<CompoundTag> team, int k) {
    int sum = 0;
    for (var a : team) sum += effect(a, k);
    return sum;
  }

  static int amount(ServerPlayer p, int k) {
    Item it = egg(k, 1).getItem();
    int count = state(p).d.getInt("vault" + k);
    for (var l : List.of(p.getInventory().items, p.getInventory().offhand))
      for (var a : l) if (a.is(it)) count += a.getCount();
    return count;
  }

  static boolean spend(ServerPlayer p, int k, int q) {
    if (q < 1 || amount(p, k) < q) return false;
    int virt = Math.min(q, state(p).d.getInt("vault" + k));
    if (virt > 0) {
      Crates.egg(p, k, -virt);
      q -= virt;
    }
    Item it = egg(k, 1).getItem();
    for (var l : List.of(p.getInventory().items, p.getInventory().offhand))
      for (var a : l)
        if (a.is(it) && q > 0) {
          int take = Math.min(q, a.getCount());
          a.shrink(take);
          q -= take;
        }
    p.getInventory().setChanged();
    return true;
  }

  static void give(ServerPlayer p, int k, int n) {
    var a = egg(k, n);
    if (!p.addItem(a) && !a.isEmpty()) p.drop(a, false);
  }

  static int open(ServerPlayer p, int page, int egg) {
    if (p.isSpectator() || !p.isAlive()) return 0;
    Network.sessions.put(
        p, new Network.Session("companions", UUID.randomUUID().getLeastSignificantBits()));
    send(p, true, page, egg, "", new int[0]);
    return 1;
  }

  static void send(ServerPlayer p, boolean open, int page, int egg, String msg, int[] wins) {
    State s = state(p);
    s.day();
    var v = new CompoundTag();
    v.putLong("server", System.currentTimeMillis());
    v.putBoolean("pets", true);
    v.putBoolean("open", open);
    v.putInt("page", page);
    v.putInt("egg", egg);
    v.putLong("session", Network.sessions.get(p).token());
    v.putString("msg", msg);
    v.put("book", s.d.copy());
    v.putIntArray("wins", wins);
    int[] stock = new int[ids.length];
    for (int i = 0; i < ids.length; i++) stock[i] = amount(p, i);
    v.putIntArray("stock", stock);
    v.putLong("money", new Economy(p, "market").user.getLong("money"));
    Network.view(p, v);
  }

  static CompoundTag obtain(CompoundTag d, int n, int grade, String source) {
    var a = new CompoundTag();
    add(d, "next", 1);
    a.putInt("id", d.getInt("next"));
    a.putInt("n", n);
    a.putInt("grade", grade);
    pets(d).add(0, a);
    var seen = child(d, "seen");
    add(d, "dust", seen.contains("" + n) ? 2 : 5);
    seen.putBoolean("" + n, true);
    var log = list(d, "log");
    var l = a.copy();
    l.putString("source", source);
    l.putLong("time", System.currentTimeMillis());
    log.add(0, l);
    if (log.size() > 200) log.remove(200);
    return a;
  }

  static void handle(ServerPlayer p, Network.Request r) {
    var s = state(p);

    int i = r.id(), q = r.qty();
    var d = s.d;
    s.day();
    if (r.op().equals("hatch")
        && i >= 8
        && i < ids.length
        && (q == 1 || q == 3 || q == 10)
        && (i == 8 || pets(d).size() + Wardrobe.queued(d) + q <= 1200)
        && spend(p, i, q)) {
      int[] wins = new int[q];
      for (int h = 0; h < q; h++) {
        if (i == 8) {
          int v = p.getRandom().nextInt(100);
          int type =
              v < 50 ? 0 : v < 62 ? 1 : v < 74 ? 2 : v < 86 ? 3 : v < 96 ? 4 : v < 99 ? 5 : 6;
          Crates.egg(p, type, 1);
          // Pet IDs start at 1. Negative values encode the egg awarded by a Prism.
          wins[h] = -1 - type;
        } else {
          var a = obtain(d, Adventures.petsByRank[i - 9], 4, titles[i]);
          a.putBoolean("lock", true);
          a.putString("name", Adventures.titles[i - 8] + " " + pet(a).name());
          wins[h] = a.getInt("id");
        }
      }
      s.refresh();
      send(p, false, 0, i, i == 8 ? q + " œuf(s) ajouté(s) au portefeuille" : "", wins);
      return;
    }
    if (r.op().equals("instant")
        && i >= 0
        && i < 4
        && d.getInt("queue" + i) > 0
        && pets(d).size() < 1200) {
      int id = Wardrobe.finish(p, s, i);
      d.putLong("due" + i, System.currentTimeMillis() + Wardrobe.delay(d, i));
      send(p, false, 0, d.getInt("kind" + i), "", new int[] {id});
      return;
    }
    if (r.op().equals("hatch")
        && i >= 0
        && i < 7
        && (q == 1 || q == 3 || q == 10)
        && pets(d).size() + Wardrobe.queued(d) + q <= 1200
        && spend(p, i, q)) {
      int[] wins = new int[q];
      for (int k = 0; k < q; k++)
        wins[k] = obtain(d, roll(i, p.getRandom()), 0, titles[i]).getInt("id");
      s.store.setDirty();
      send(p, false, 0, i, "", wins);
      return;
    }
    String msg = action(p, r);
    s.refresh();
    send(p, false, 0, 0, msg, new int[0]);
  }

  static String action(ServerPlayer p, Network.Request r) {
    var s = state(p);
    var d = s.d;
    int i = r.id();
    String op = r.op();
    if (op.equals("buyEgg") && i >= 0 && i < ids.length) {
      var e = new Economy(p, "market");
      if (e.user.getBoolean("noBuy") || e.user.getLong("money") < prices[i]) return "Achat refusé";
      e.money(e.user, -prices[i]);
      Crates.egg(p, i, 1);
      return titles[i] + " • achat reçu";
    }
    if (Set.of("unlock", "apply", "look0", "look1", "look2", "starAcc", "faster", "notifyEgg")
        .contains(op)) return Wardrobe.change(p, r);
    if (Set.of("incubate", "trip").contains(op)) return Adventures.action(p, r);
    if (op.equals("hatch"))
      return pets(d).size() + r.qty() > 1200
          ? "Collection pleine • libère un emplacement"
          : "Pas assez d’œufs dans ton inventaire";
    if (op.equals("sync")) return "";
    if (op.equals("hide")) {
      toggle(d, "hide");
      return d.getBoolean("hide") ? "Familiers masqués • bonus conservés" : "Familiers visibles";
    }
    if (op.equals("mission") && i >= 0 && i < 5) {
      var daily = child(d, "daily");
      if (daily.getInt(keys[i]) < targets[i] || daily.getBoolean("got" + i))
        return "Mission indisponible";
      daily.putBoolean("got" + i, true);
      add(d, "dust", 5);
      give(p, i == 4 ? 0 : 7, i == 4 ? 1 : 3);
      progress(p, "reward", 150);
      return "+150 XP d’équipe • +5 cristaux • " + (i == 4 ? "1 œuf Mystère" : "3 bouchées");
    }
    if (op.equals("set") && i >= 0 && i <= 4) {
      int goal = i == 4 ? roster.length : i == 0 ? roster.length - 31 : 10;
      if (d.getBoolean("set" + i) || collected(d, i) < goal)
        return "Collection incomplète ou déjà récompensée";
      d.putBoolean("set" + i, true);
      add(d, "dust", goal);
      give(p, 6, i == 4 ? 3 : 1);
      return "Collection complète • œuf divin et cristaux remis";
    }
    var a = lookup(d, i);
    if (a == null) return "Familier indisponible";
    switch (op) {
      case "lock":
      case "fav":
        toggle(a, op);
        return "";
      case "rename":
        String name = net.minecraft.SharedConstants.filterText(r.text()).strip();
        if (name.length() > 24) return "24 caractères maximum";
        a.putString("name", name);
        return "Nom enregistré";
      case "equip":
        if (a.contains("trip")) return "En expédition";
        if (!a.getBoolean("on") && equipped(d) >= slots(d))
          return "Déséquipe un compagnon ou débloque un emplacement";
        toggle(a, "on");
        return a.getBoolean("on") ? "Compagnon équipé" : "Compagnon retiré";
      case "feed":
        return feed(p, a);
      case "delete":
        if (!free(a) || !r.text().equals("confirm")) return "Favori, équipé ou verrouillé";
        pets(d).remove(find(pets(d), i));
        return "Compagnon libéré";
      default:
        return "";
    }
  }

  static int collected(CompoundTag d, int i) {
    int n = 0;
    var seen = d.getCompound("seen");
    for (int k = 0; k < roster.length; k++)
      if ((i == 4 || k != 118 && zone(k) == i) && seen.contains("" + k)) n++;
    return n;
  }

  static String feed(ServerPlayer p, CompoundTag a) {
    if (food(a) >= 100) return "Affection maximale";
    if (!spend(p, 7, 1)) return "Il te faut une bouchée de baies";
    a.putInt("love", Math.min(100, food(a) + 10));
    progress(p, "feed", 0);
    a.putInt("xp", Math.min(49500, a.getInt("xp") + 75));
    state(p).refresh();
    return "+10 affection • +75 XP";
  }

  static void ore(ServerPlayer p, BlockEvent.BreakEvent e) {
    progress(p, "ores", 20);
    if (chance(p, 0)) extraDrop(p, e);
  }

  static void extraDrop(ServerPlayer p, BlockEvent.BreakEvent e) {
    if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, p.getMainHandItem()) > 0
        || e.getLevel().getBlockEntity(e.getPos()) != null) return;
    for (var drop :
        Block.getDrops(e.getState(), p.serverLevel(), e.getPos(), null, p, p.getMainHandItem()))
      if (!drop.isEmpty() && drop.getItem() != e.getState().getBlock().asItem()) {
        Block.popResource(p.serverLevel(), e.getPos(), new ItemStack(drop.getItem()));
        break;
      }
  }

  static boolean chance(ServerPlayer p, int skill) {
    return p.getRandom().nextInt(100) < state(p).bonus[skill];
  }

  static void kill(ServerPlayer p, boolean boss) {
    progress(p, "mobs", boss ? 600 : 35);
    if (boss) give(p, 5, chance(p, 8) ? 2 : 1);
    else if (chance(p, 8) && p.getRandom().nextInt(10) == 0) give(p, 0, 1);
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void harvest(BlockEvent.BreakEvent e) {
    if (!(e.getPlayer() instanceof ServerPlayer p) || !Pass.valid(p)) return;
    var b = e.getState();
    if (b.getBlock() instanceof CropBlock c && c.isMaxAge(b) && chance(p, 4)) extraDrop(p, e);
    if (!b.is(Tags.Blocks.ORES)
        && b.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
        && p.hasCorrectToolForDrops(b)
        && p.tickCount % 3 == 0) progress(p, "stone", 3);
  }

  @SubscribeEvent
  public static void strike(LivingHurtEvent e) {
    if (e.getSource().getEntity() instanceof ServerPlayer p && Pass.valid(p))
      e.setAmount(e.getAmount() * (1 + state(p).bonus[5] * .01f));
    if (e.getEntity() instanceof ServerPlayer p
        && Pass.valid(p)
        && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
      e.setAmount(e.getAmount() * (1 - state(p).bonus[6] * .01f));
  }

  @SubscribeEvent
  public static void speed(PlayerEvent.BreakSpeed e) {
    if (e.getEntity() instanceof ServerPlayer p)
      e.setNewSpeed(e.getNewSpeed() * (1 + state(p).bonus[7] * .01f));
  }

  @SubscribeEvent
  public static void experience(LivingExperienceDropEvent e) {
    if (e.getAttackingPlayer() instanceof ServerPlayer p && Pass.valid(p)) {
      float q = e.getDroppedExperience() * state(p).bonus[9] / 100f;
      e.setDroppedExperience(
          e.getDroppedExperience() + (int) q + (p.getRandom().nextFloat() < q - (int) q ? 1 : 0));
    }
  }

  static final UUID SPEED = UUID.fromString("64f9f837-55f0-4593-b504-e1379026290c");

  static void clear(Player player) {
    if (player instanceof ServerPlayer p) {
      State s = active.remove(p);
      if (s != null) s.clear();
      var attr = p.getAttribute(Attributes.MOVEMENT_SPEED);
      if (attr != null) attr.removeModifier(SPEED);
    }
  }

  @SubscribeEvent
  public static void leave(PlayerEvent.PlayerLoggedOutEvent e) {
    clear(e.getEntity());
  }

  @SubscribeEvent
  public static void respawn(PlayerEvent.Clone e) {
    clear(e.getOriginal());
  }

  @SubscribeEvent
  public static void world(PlayerEvent.PlayerChangedDimensionEvent e) {
    clear(e.getEntity());
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount % 10 != 0) return;
    State s = state(p);
    Adventures.tick(p, s);
    FieldPets.tick(p, s);
    int size = p.isSpectator() || !p.isAlive() || s.d.getBoolean("hide") ? 0 : s.team.size();
    if (s.followers.size() != size
        || s.followers.stream().anyMatch(c -> c.isRemoved() || c.level() != p.level())) s.clear();
    for (int i = 0; i < size; i++) {
      var a = s.team.get(i);
      if (i >= s.followers.size()) {
        Companion c = new Companion(type.get(), p.level());
        c.owner = p;
        c.slot = i;
        c.moveTo(p.getX(), p.getY(), p.getZ());
        c.bind(a);
        p.serverLevel().addFreshEntity(c);
        s.followers.add(c);
      } else s.followers.get(i).bind(a);
    }
    var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed != null) {
      var old = speed.getModifier(SPEED);
      double value = p.isSpectator() ? 0 : s.bonus[2] / 100d;
      if (old != null && value != old.getAmount()) speed.removeModifier(SPEED);
      if (value > 0 && speed.getModifier(SPEED) == null)
        speed.addTransientModifier(
            new AttributeModifier(
                SPEED, "Starling companions", value, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
    if (!Pass.valid(p) || s.team.isEmpty()) return;
    if (s.bonus[1] > 0 && p.tickCount % 100 == 0 && p.getHealth() < p.getMaxHealth())
      p.heal(s.bonus[1] / 10f);
    if (s.bonus[3] > 0)
      for (ItemEntity it :
          p.level()
              .getEntitiesOfClass(
                  ItemEntity.class, p.getBoundingBox().inflate(2 + s.bonus[3] * .1)))
        if (!it.hasPickUpDelay() && p.hasLineOfSight(it)) it.playerTouch(p);
    if (p.tickCount % 40 == 0) {
      s.day();
      var daily = child(s.d, "daily");
      var known = child(daily, "regions");
      String pos =
          p.level().dimension().location()
              + "_"
              + (p.getBlockX() >> 6)
              + "_"
              + (p.getBlockZ() >> 6);
      if (known.size() < 256 && !known.contains(pos)) {
        known.putBoolean(pos, true);
        progress(p, "travel", 30);
      }
    }
  }
}
