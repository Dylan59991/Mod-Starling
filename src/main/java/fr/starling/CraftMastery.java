package fr.starling;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "starling")
public final class CraftMastery {
  static String key(Item item) {
    return ForgeRegistries.ITEMS.getKey(item).toString();
  }

  static String special(ResourceLocation id) {
    return "craft_special:" + id.getNamespace() + "/" + id.getPath();
  }

  static Item item(String id) {
    if (id.startsWith("craft_special:")) {
      String k = id.substring(id.indexOf('/') + 1);
      return switch (k) {
        case "armor_dye" -> Items.LEATHER_CHESTPLATE;
        case "repair_item" -> Items.ANVIL;
        case "banner_duplicate" -> Items.WHITE_BANNER;
        case "shulker_box_coloring" -> Items.PURPLE_SHULKER_BOX;
        default -> k.endsWith("_smithing_trim") ? Items.SMITHING_TABLE : Items.KNOWLEDGE_BOOK;
      };
    }
    return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
  }

  static final String[] categories = {
    "Tous les crafts",
    "Outils",
    "Armes",
    "Armures",
    "Construction",
    "Machines",
    "Redstone",
    "Alchimie",
    "Magie",
    "Moddés",
    "Divers"
  };
  static final String[] tiers = {"Facile", "Normal", "Difficile"};
  static final int[] payouts = {50000, 100000, 200000, 500000};
  static final String[] roots = {
    "oak_planks",
    "crafting_table",
    "stick",
    "wooden_pickaxe",
    "stone_pickaxe",
    "furnace",
    "iron_ingot",
    "iron_pickaxe",
    "diamond_pickaxe",
    "enchanting_table"
  };
  static final Map<String, Node> nodes = new LinkedHashMap<>();
  private static MinecraftServer owner;
  static final Map<ServerPlayer, Long> notices = new WeakHashMap<>();

  static String mc(String name) {
    return "minecraft:" + name;
  }

  static final class Node {
    final String id;
    final List<ResourceLocation> recipes = new ArrayList<>();
    int tier, cat, price, level;
    String parent = "";
    final Map<String, Integer> costs = new LinkedHashMap<>();

    Node(String id) {
      this.id = id;
    }

    void rule(int t, int l, int p, String pre, Object... pairs) {
      tier = t;
      level = l;
      price = p;
      parent = pre.isEmpty() ? "" : mc(pre);
      costs.clear();
      for (int i = 0; i < pairs.length; i += 2)
        costs.put(mc((String) pairs[i]), (Integer) pairs[i + 1]);
    }

    void setup() {
      Item it = item(id);
      String path = new ResourceLocation(id).getPath();
      boolean mod = !id.startsWith("minecraft:");
      cat =
          it instanceof SwordItem
                  || it instanceof ProjectileWeaponItem
                  || it instanceof ShieldItem
                  || it instanceof TridentItem
              ? 2
              : it instanceof ArmorItem
                  ? 3
                  : it instanceof DiggerItem
                          || it instanceof FishingRodItem
                          || it instanceof ShearsItem
                          || path.matches(".*(compass|clock|brush|flint_and_steel|bucket)")
                      ? 1
                      : path.matches(
                              ".*(redstone.*|piston|repeater|comparator|lever|button|pressure_plate|tripwire_hook|daylight_detector|observer|target|tnt)")
                          ? 6
                          : path.matches(
                                  ".*(table|anvil|hopper|furnace|smoker|stonecutter|dispenser|dropper|grindstone|rail|minecart|loom|barrel|composter|chest|crafter)")
                              ? 5
                              : path.matches(
                                      ".*(brewing_stand|potion|bottle|cauldron|blaze_powder|fermented_spider_eye|magma_cream|glistering_melon_slice)")
                                  ? 7
                                  : path.matches(
                                          ".*(ender.*|enchant.*|beacon|golden_apple|conduit|firework.*|end_crystal|experience.*)")
                                      ? 8
                                      : it instanceof BlockItem ? 4 : 10;
      if (path.equals("enchanting_table")) cat = 8;
      boolean hard =
          mod
              || cat == 8
              || path.contains("netherite")
              || path.endsWith("_smithing_template")
              || path.contains("shulker_box")
              || path.contains("ender_")
              || path.startsWith("end_");
      boolean medium =
          cat == 6
              || cat == 7
              || path.startsWith("diamond")
              || path.startsWith("iron_")
              || path.startsWith("gold")
              || path.contains("copper")
              || path.contains("quartz")
              || path.contains("prismarine")
              || path.matches(
                  ".*(rail|minecart|anvil|hopper|blast_furnace|smoker|stonecutter|dispenser|dropper|grindstone|spyglass|bucket|compass|clock|shears|shield|crossbow|chain|flint_and_steel|lantern|cauldron)");
      if (path.matches(".*(button|pressure_plate)|lever|redstone_torch")) medium = false;
      int weight = Math.floorMod(id.hashCode(), 17);
      if (hard) rule(2, 20, 100000 + weight * 5000, "diamond_pickaxe");
      else if (medium) rule(1, 7, 50000 + weight * 2500, "iron_ingot");
      else rule(0, 0, 1000 + weight * 500, "crafting_table");
      if (path.matches(
          "(wooden|stone|iron|golden|diamond|netherite)_(sword|pickaxe|axe|hoe|shovel)")) {
        String material = path.split("_")[0], tool = path.substring(material.length() + 1);
        parent =
            mc(
                switch (material) {
                  case "wooden" -> "stick";
                  case "stone" -> "wooden_" + tool;
                  case "iron" -> "stone_" + tool;
                  case "golden", "diamond" -> "iron_" + tool;
                  default -> "diamond_" + tool;
                });
        if (material.equals("diamond")) {
          price = 90000;
          level = 15;
        }
        if (material.equals("netherite")) price = 200000;
      }
      if (path.matches(
          "(leather|iron|golden|diamond|netherite)_(helmet|chestplate|leggings|boots)")) {
        String part = path.substring(path.indexOf('_') + 1);
        if (path.startsWith("diamond") || path.startsWith("golden")) parent = mc("iron_" + part);
        if (path.startsWith("netherite")) parent = mc("diamond_" + part);
      }
      if (path.endsWith("_planks")) rule(0, 0, 1000, "");
      if (cat == 6 && medium && !path.equals("redstone")) parent = mc("redstone");
      if (cat == 7
          && !path.equals("brewing_stand")
          && !path.equals("glass_bottle")
          && !path.equals("blaze_powder")
          && !path.equals("cauldron")) parent = mc("brewing_stand");
      for (String suffix :
          new String[] {
            "_stairs",
            "_slab",
            "_fence",
            "_fence_gate",
            "_button",
            "_door",
            "_pressure_plate",
            "_trapdoor",
            "_sign",
            "_boat"
          }) {
        if (!path.endsWith(suffix)) continue;
        String base = mc(path.substring(0, path.length() - suffix.length()) + "_planks");
        if (nodes.containsKey(base)) parent = base;
      }
      switch (id) {
        case "minecraft:crafting_table" -> rule(0, 0, 1000, "");
        case "minecraft:raw_iron" -> rule(0, 0, 2000, "stone_pickaxe", "raw_iron", 1);
        case "minecraft:raw_gold" -> rule(1, 5, 50000, "iron_pickaxe", "raw_gold", 1);
        case "minecraft:raw_copper" -> rule(0, 0, 2000, "stone_pickaxe", "raw_copper", 1);
        case "minecraft:wheat" -> rule(0, 0, 1500, "crafting_table", "wheat", 2);
        case "minecraft:bone_meal" -> rule(0, 0, 1500, "crafting_table", "bone", 1);
        case "minecraft:slime_ball" -> rule(0, 0, 4000, "crafting_table", "slime_ball", 1);
        case "minecraft:quartz" -> rule(1, 7, 50000, "iron_pickaxe", "quartz", 2);
        case "minecraft:honeycomb" -> rule(0, 0, 4000, "crafting_table", "honeycomb", 1);
        case "minecraft:netherite_ingot" ->
            rule(2, 20, 170000, "diamond_pickaxe", "netherite_scrap", 4, "gold_ingot", 4);
        case "minecraft:iron_nugget" -> rule(1, 0, 50000, "iron_ingot", "iron_ingot", 1);
        case "minecraft:gold_nugget" -> rule(1, 0, 50000, "gold_ingot", "gold_ingot", 1);
        case "minecraft:shulker_box" ->
            rule(2, 20, 145000, "diamond_pickaxe", "shulker_shell", 2, "chest", 1);
        case "minecraft:torch" -> rule(0, 0, 1500, "stick", "stick", 1, "coal", 1);
        case "minecraft:stick" -> {
          rule(0, 0, 1000, "crafting_table", "oak_planks", 2);
          variants.put(
              mc("oak_planks"),
              java.util.stream.StreamSupport.stream(ForgeRegistries.ITEMS.spliterator(), false)
                  .filter(i -> i.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.PLANKS))
                  .map(CraftMastery::key)
                  .toList());
        }

        case "minecraft:wooden_pickaxe" -> rule(0, 0, 1500, "stick");
        case "minecraft:stone_pickaxe" -> rule(0, 0, 2000, "wooden_pickaxe");
        case "minecraft:furnace" -> rule(0, 0, 3000, "stone_pickaxe");
        case "minecraft:iron_ingot" -> rule(1, 0, 50000, "furnace", "raw_iron", 2);
        case "minecraft:iron_pickaxe" ->
            rule(1, 10, 65000, "stone_pickaxe", "iron_ingot", 16, "stick", 2);
        case "minecraft:diamond_pickaxe" ->
            rule(1, 15, 95000, "iron_pickaxe", "diamond", 8, "stick", 2);
        case "minecraft:diamond_sword" ->
            rule(1, 15, 100000, "iron_sword", "diamond", 8, "stick", 1);
        case "minecraft:enchanting_table" ->
            rule(2, 25, 150000, "diamond_pickaxe", "diamond", 4, "obsidian", 4, "book", 1);
        case "minecraft:glass_bottle" -> rule(0, 0, 5000, "glass", "glass", 3);
        case "minecraft:glass",
                "minecraft:charcoal",
                "minecraft:stone",
                "minecraft:smooth_stone",
                "minecraft:brick" ->
            parent = mc("furnace");
        case "minecraft:paper" -> rule(0, 0, 2000, "crafting_table", "sugar_cane", 3);
        case "minecraft:book" -> parent = mc("paper");
        case "minecraft:bookshelf" -> parent = mc("book");
        case "minecraft:redstone" -> rule(1, 5, 50000, "iron_pickaxe", "redstone", 4);
        case "minecraft:diamond" -> rule(1, 10, 55000, "iron_pickaxe", "diamond", 2);
        case "minecraft:gold_ingot" -> rule(1, 5, 50000, "iron_ingot", "raw_gold", 2);
        case "minecraft:copper_ingot" -> rule(0, 0, 6000, "furnace", "raw_copper", 2);
        case "minecraft:coal" -> rule(0, 0, 1000, "wooden_pickaxe", "coal", 1);
        case "minecraft:emerald" -> rule(1, 7, 60000, "iron_pickaxe", "emerald", 1);
        case "minecraft:lapis_lazuli" -> rule(0, 0, 5000, "stone_pickaxe", "lapis_lazuli", 2);
        case "minecraft:firework_rocket" -> rule(1, 7, 60000, "paper", "paper", 1, "gunpowder", 1);
        case "minecraft:firework_star" -> rule(1, 7, 55000, "paper", "gunpowder", 1, "red_dye", 1);
        case "minecraft:tipped_arrow" -> rule(1, 10, 85000, "arrow", "arrow", 8);
        case "minecraft:written_book" -> rule(0, 0, 9500, "book", "book", 1, "feather", 1);
        case "minecraft:filled_map" -> rule(1, 7, 60000, "map", "paper", 8);
        case "minecraft:suspicious_stew" ->
            rule(0, 0, 4500, "bowl", "red_mushroom", 1, "brown_mushroom", 1);
        case "minecraft:decorated_pot" -> rule(0, 0, 6500, "brick", "brick", 4);
      }
      if (special()) {
        cat = 5;
        switch (recipes.get(0).toString()) {
          case "minecraft:armor_dye" ->
              rule(0, 0, 6000, "crafting_table", "leather", 2, "red_dye", 1);
          case "minecraft:repair_item" -> rule(0, 0, 7000, "crafting_table", "iron_nugget", 1);
          case "minecraft:banner_duplicate" ->
              rule(0, 0, 8000, "crafting_table", "white_wool", 2, "stick", 1);
          case "minecraft:shulker_box_coloring" ->
              rule(2, 20, 125000, "shulker_box", "purple_dye", 1);
          default -> {
            if (id.endsWith("_smithing_trim"))
              rule(2, 22, 145000, "smithing_table", "gold_ingot", 1, "iron_ingot", 1);
          }
        }
      }
      if (id.matches(
          "minecraft:netherite_(pickaxe|sword|hoe|axe|shovel|helmet|chestplate|leggings|boots)")) {
        costs.put(mc("netherite_ingot"), 1);
        costs.put(mc("diamond"), 2);
      }
      // Choose the starting material instead of a reversible transformation.
      switch (id) {
        case "minecraft:white_wool" -> rule(0, 0, 1800, "crafting_table", "string", 4);
        case "minecraft:honey_bottle" -> rule(0, 0, 5000, "glass_bottle", "glass_bottle", 1);
        case "minecraft:sandstone_slab" -> rule(0, 0, 4000, "sandstone", "sandstone", 3);
        case "minecraft:red_sandstone_slab" ->
            rule(0, 0, 4000, "red_sandstone", "red_sandstone", 3);
      }
      if (id.startsWith("minecraft:") && path.endsWith("_wool") && !path.equals("white_wool")) {
        parent = mc("white_wool");
        costs.put(parent, 1);
        costs.put(mc(path.replace("_wool", "_dye")), 1);
      }
      if (mod
          && recipes.stream()
              .anyMatch(
                  r -> r.getNamespace().equals("starling") && r.getPath().startsWith("mill/")))
        rule(0, 0, 2500, "crafting_table");
      if (costs.isEmpty()) materialCost();
      if (mod && !special()) {
        for (String material : costs.keySet())
          if (material.startsWith("starling:")
              && material.endsWith("_ingot")
              && nodes.containsKey(material)
              && !id.equals(material)) {
            parent = material;
            break;
          }
      }
      if (!nodes.containsKey(parent) || parent.equals(id)) parent = "";
      if (mod && cat == 10) cat = 9;
      if (id.equals(mc("iron_ingot")) && nodes.containsKey(mc("raw_iron"))) parent = mc("raw_iron");
      if (id.equals(mc("raw_iron")) && nodes.containsKey(mc("furnace"))) parent = mc("furnace");
      if (id.equals(mc("torch"))) variants.put(mc("coal"), List.of(mc("coal"), mc("charcoal")));
    }

    final Map<String, List<String>> variants = new LinkedHashMap<>();

    boolean special() {
      return id.startsWith("craft_special:");
    }

    void materialCost() {
      Map<String, Integer> best = null;
      int bestScore = Integer.MIN_VALUE;
      for (var rid : recipes) {
        Recipe<?> recipe = owner.getRecipeManager().byKey(rid).orElse(null);
        if (recipe == null) continue;
        try {
          var costsForRecipe = new LinkedHashMap<String, Integer>();
          var alts = new LinkedHashMap<String, List<String>>();
          int score = 0;
          for (var ingredient : recipe.getIngredients()) {
            var options =
                Arrays.stream(ingredient.getItems())
                    .filter(
                        s -> !s.isEmpty() && !key(s.getItem()).equals(id) && !s.isDamageableItem())
                    .map(s -> key(s.getItem()))
                    .distinct()
                    .sorted(
                        Comparator.comparingInt(
                                (String k) ->
                                    k.startsWith("minecraft:oak_") || k.equals(mc("cobblestone"))
                                        ? 0
                                        : k.startsWith("minecraft:") ? 1 : 2)
                            .thenComparing(k -> k))
                    .toList();
            if (options.isEmpty()) continue;
            String k = options.get(0);
            costsForRecipe.merge(k, 1, Integer::sum);
            if (options.size() > 1 && options.size() <= 128) alts.put(k, options);
            score +=
                k.endsWith("_block") || k.contains("_smithing_template")
                    ? -20
                    : nodes.containsKey(k) ? 1 : 4;
          }
          if (!costsForRecipe.isEmpty() && score > bestScore) {
            best = costsForRecipe;
            bestScore = score;
            variants.clear();
            variants.putAll(alts);
          }
        } catch (RuntimeException ex) {
          com.mojang.logging.LogUtils.getLogger().warn("Ingrédients personnalisés {}", rid);
        }
      }
      if (best != null)
        for (var cost : best.entrySet()) {
          if (costs.size() == 3) break;
          costs.put(cost.getKey(), Math.min(16, cost.getValue()));
        }
      if (costs.isEmpty()) costs.put(mc("paper"), 1);
    }

    List<String> options(String k) {
      return variants.getOrDefault(k, List.of(k));
    }

    // A raw drop may also be the output of a decompression recipe.
    // In that case it can pay for its own study.
    boolean usable(String material, Map<String, Node> catalog, Set<String> ready) {
      return material.equals(id) || !catalog.containsKey(material) || ready.contains(material);
    }

    boolean prerequisites(Map<String, Node> catalog, Set<String> ready) {
      if (!parent.isEmpty() && !ready.contains(parent)) return false;
      for (String k : costs.keySet()) {
        boolean available = false;
        for (String choice : options(k))
          if (usable(choice, catalog, ready)) {
            available = true;
            break;
          }
        if (!available) return false;
      }
      return true;
    }

    String missing(Map<String, Node> catalog, Set<String> ready, CompoundTag inv) {
      if (!parent.isEmpty() && !ready.contains(parent)) return parent;
      for (String k : costs.keySet()) {
        if (amount(inv, k, catalog, ready) >= costs.get(k)) continue;
        String candidate = null;
        boolean anyReady = false;
        for (String option : options(k)) {
          if (usable(option, catalog, ready)) {
            anyReady = true;
            continue;
          }
          if (inv.getInt(option) > 0) return option;
          if (candidate == null) candidate = option;
        }
        if (!anyReady) return candidate;
      }
      return "";
    }

    int amount(CompoundTag inv, String k, Map<String, Node> catalog, Set<String> ready) {
      int amount = 0;
      for (String option : options(k))
        if (usable(option, catalog, ready)) amount += inv.getInt(option);
      return amount;
    }

    boolean collect(Economy.Bag bag, Set<String> ready) {
      for (var c : costs.entrySet()) {
        int n = c.getValue();
        var options = options(c.getKey());
        for (var s : bag.slots) {
          if (s.isEmpty()
              || s.hasTag()
              || !options.contains(key(s.getItem()))
              || !usable(key(s.getItem()), nodes, ready)) continue;
          int take = Math.min(n, s.getCount());
          s.shrink(take);
          n -= take;
          if (n == 0) break;
        }
        if (n > 0) return false;
      }
      return true;
    }

    CompoundTag tag() {
      CompoundTag a = new CompoundTag();
      a.putString("id", id);
      a.putString("parent", parent);
      a.putInt("tier", tier);
      a.putInt("cat", cat);
      a.putInt("level", level);
      a.putInt("price", price);
      CompoundTag c = new CompoundTag();
      costs.forEach(c::putInt);
      a.put("costs", c);
      var alts = new CompoundTag();
      variants.forEach((k, v) -> alts.putString(k, String.join(",", v)));
      a.put("alts", alts);
      ListTag rs = new ListTag();
      for (var r : recipes) rs.add(StringTag.valueOf(r.toString()));
      a.put("r", rs);
      return a;
    }

    static Node read(CompoundTag n) {
      var a = new Node(n.getString("id"));
      a.parent = n.getString("parent");
      a.tier = n.getInt("tier");
      a.cat = n.getInt("cat");
      a.level = n.getInt("level");
      a.price = n.getInt("price");
      var c = n.getCompound("costs");
      for (String k : new TreeSet<>(c.getAllKeys())) a.costs.put(k, c.getInt(k));
      var alts = n.getCompound("alts");
      for (String k : alts.getAllKeys()) a.variants.put(k, List.of(alts.getString(k).split(",")));
      var rs = n.getList("r", 8);
      for (int i = 0; i < rs.size(); i++) a.recipes.add(new ResourceLocation(rs.getString(i)));
      return a;
    }
  }

  @SubscribeEvent
  public static void reload(OnDatapackSyncEvent e) {
    if (e.getPlayer() == null) {
      owner = null;
      for (var p : e.getPlayerList().getPlayers()) {
        var s = Network.sessions.get(p);
        if (s != null && s.theme().equals("mastery")) open(p);
        else syncTracker(p);
      }
    }
  }

  @SubscribeEvent
  public static void stop(ServerStoppedEvent e) {
    owner = null;
    nodes.clear();
    notices.clear();
  }

  static void catalog(ServerPlayer p) {
    catalog(p.serverLevel());
  }

  static void catalog(ServerLevel p) {
    if (owner == p.getServer()) return;
    owner = p.getServer();
    nodes.clear();
    var recipes = new ArrayList<>(p.getServer().getRecipeManager().getRecipes());
    recipes.sort(Comparator.comparing(r -> r.getId().toString()));
    for (Recipe<?> r : recipes) {
      try {
        var stack =
            r instanceof SmithingTrimRecipe ? ItemStack.EMPTY : r.getResultItem(p.registryAccess());
        if (stack.isEmpty()) {
          stack =
              switch (r.getId().toString()) {
                case "minecraft:firework_rocket" -> new ItemStack(Items.FIREWORK_ROCKET);
                case "minecraft:firework_star", "minecraft:firework_star_fade" ->
                    new ItemStack(Items.FIREWORK_STAR);
                case "minecraft:tipped_arrow" -> new ItemStack(Items.TIPPED_ARROW);
                case "minecraft:map_cloning", "minecraft:map_extending" ->
                    new ItemStack(Items.FILLED_MAP);
                case "minecraft:book_cloning" -> new ItemStack(Items.WRITTEN_BOOK);
                case "minecraft:suspicious_stew" -> new ItemStack(Items.SUSPICIOUS_STEW);
                case "minecraft:decorated_pot" -> new ItemStack(Items.DECORATED_POT);
                case "minecraft:shield_decoration" -> new ItemStack(Items.SHIELD);
                default -> ItemStack.EMPTY;
              };
        }
        nodes
            .computeIfAbsent(stack.isEmpty() ? special(r.getId()) : key(stack.getItem()), Node::new)
            .recipes
            .add(r.getId());
      } catch (RuntimeException ex) {
        com.mojang.logging.LogUtils.getLogger().warn("Recette sans aperçu {}", r.getId(), ex);
        nodes.computeIfAbsent(special(r.getId()), Node::new).recipes.add(r.getId());
      }
    }
    nodes.values().forEach(Node::setup);
    // No group may require a higher tier or recursively depend on itself.
    for (var a : nodes.values()) {
      var route = new HashSet<String>();
      Node n = a;
      while (n != null && !n.parent.isEmpty()) {
        if (!route.add(n.id)) {
          a.parent = "";
          break;
        }
        n = nodes.get(n.parent);
      }
    }
    for (var a : nodes.values()) {
      var pre = nodes.get(a.parent);
      if (pre != null && pre.tier > a.tier)
        a.parent = nodes.containsKey(mc("crafting_table")) ? mc("crafting_table") : "";
    }
    owner = p.getServer();
  }

  // Older saves can have a paid child without its ancestors. Never grant a missing
  // craft implicitly. Only complete chains qualify for subsequent unlocks.
  static Set<String> learned(Map<String, Node> catalog, CompoundTag known) {
    Set<String> ready = new HashSet<>();
    boolean changed;
    do {
      changed = false;
      for (String id : known.getAllKeys()) {
        Node node = catalog.get(id);
        if (node != null
            && known.getBoolean(id)
            && !ready.contains(id)
            && (known.getBoolean("scroll/" + id) || node.prerequisites(catalog, ready))) {
          ready.add(id);
          changed = true;
        }
      }
    } while (changed);
    return ready;
  }

  static CompoundTag data(ServerPlayer p) {
    var d = p.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
    return d == null
        ? new CompoundTag()
        : d.root.getCompound("players").getCompound(p.getStringUUID()).getCompound("mastery");
  }

  static boolean locked(ServerPlayer p, ItemStack s) {
    if (s.isEmpty() || p.isCreative() || p.isSpectator() || p.getServer() == null) return false;
    catalog(p);
    String id = key(s.getItem());
    return nodes.containsKey(id) && !data(p).getCompound("known").getBoolean(id);
  }

  static boolean warn(ServerPlayer p, ItemStack s) {
    if (!locked(p, s)) return false;
    long time = p.level().getGameTime();
    if (time >= notices.getOrDefault(p, 0L)) {
      notices.put(p, time + 28);
      p.displayClientMessage(
          Component.literal("§cVerrouillé • §f" + s.getHoverName().getString() + " §7— §e/craft"),
          true);
    }
    return true;
  }

  private static final String OPERATOR = "starling.crafter";
  private static final ThreadLocal<ArrayDeque<BlockEntity>> running =
      ThreadLocal.withInitial(ArrayDeque::new);

  public static void enterMachine(BlockEntity be) {
    running.get().push(be);
  }

  public static void leaveMachine() {
    running.get().pop();
  }

  static void assign(BlockEntity machine, ServerPlayer p) {
    if (machine == null
        || machine instanceof Relics.Vault
        || machine instanceof ChestBlockEntity
        || machine instanceof BarrelBlockEntity
        || machine instanceof ShulkerBoxBlockEntity) return;
    var tag = machine.getPersistentData();
    if (!p.getStringUUID().equals(tag.getString(OPERATOR))) {
      tag.putString(OPERATOR, p.getStringUUID());
      machine.setChanged();
    }
  }

  static boolean missing(BlockEntity be, String id) {
    if (!(be.getLevel() instanceof ServerLevel level)) return false;
    catalog(level);
    if (!nodes.containsKey(id)) return false;
    var data =
        level.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
    String player = be.getPersistentData().getString(OPERATOR);
    if (player.isEmpty() || data == null) return true;
    return !data.root
        .getCompound("players")
        .getCompound(player)
        .getCompound("mastery")
        .getCompound("known")
        .getBoolean(id);
  }

  public static boolean denyMachine(BlockEntity be, ItemStack s) {
    return missing(be, key(be.getBlockState().getBlock().asItem()))
        || !s.isEmpty() && missing(be, key(s.getItem()));
  }

  public static boolean denyAuto(Recipe<?> recipe, Container in) {
    var be = running.get().peek();
    if (be == null || !(be.getLevel() instanceof ServerLevel level)) return false;
    if (missing(be, special(recipe.getId()))) return true;
    if (denyMachine(be, recipe.getResultItem(level.registryAccess()))) return true;
    for (int i = 0; i < in.getContainerSize(); i++)
      if (!in.getItem(i).isEmpty() && missing(be, key(in.getItem(i).getItem()))) return true;
    return false;
  }

  static boolean denySpecial(ServerPlayer p, ResultContainer result) {
    var recipe = result.getRecipeUsed();
    if (recipe == null || p.isCreative() || p.isSpectator()) return false;
    catalog(p);
    String id = special(recipe.getId());
    if (!nodes.containsKey(id) || data(p).getCompound("known").getBoolean(id)) return false;
    p.displayClientMessage(Component.literal("§cRecette spéciale verrouillée • §e/craft"), true);
    return true;
  }

  public static boolean denyRecipe(ServerPlayer p, Container in, ResultContainer out) {
    if (out.getItem(0).isEmpty()) return false;
    if (warn(p, out.getItem(0)) || denySpecial(p, out)) return true;
    for (int i = 0; i < in.getContainerSize(); i++) if (warn(p, in.getItem(i))) return true;
    return false;
  }

  public static boolean denyClick(
      AbstractContainerMenu menu, int index, int button, ClickType type, ServerPlayer p) {
    if (p.isCreative() || p.isSpectator() || index < 0 || index >= menu.slots.size()) return false;
    Slot slot = menu.getSlot(index);
    boolean fromPlayer = slot.container == p.getInventory();
    boolean machine =
        menu instanceof DispenserMenu
            || menu instanceof AbstractFurnaceMenu
            || menu instanceof BrewingStandMenu
            || menu instanceof ItemCombinerMenu
            || menu instanceof StonecutterMenu
            || menu instanceof GrindstoneMenu
            || menu instanceof LoomMenu
            || menu instanceof CartographyTableMenu
            || menu instanceof EnchantmentMenu
            || !menu.getClass().getName().startsWith("net.minecraft.");
    boolean output =
        slot instanceof ResultSlot
            || slot instanceof FurnaceResultSlot
            || slot.container instanceof ResultContainer
            || menu instanceof StonecutterMenu && index == 1
            || machine && !fromPlayer && slot.hasItem() && !slot.mayPlace(slot.getItem());
    if (output
        && (warn(p, slot.getItem())
            || slot.container instanceof ResultContainer r && denySpecial(p, r))) return true;
    if (output && !(slot instanceof FurnaceResultSlot)) {
      for (Slot s : menu.slots)
        if (s != slot && s.container != p.getInventory() && warn(p, s.getItem())) return true;
    }
    if (menu instanceof InventoryMenu && index >= 5 && index <= 8 && warn(p, menu.getCarried()))
      return true;
    if (machine) {
      if (fromPlayer && type == ClickType.QUICK_MOVE && warn(p, slot.getItem())) return true;
      if (!fromPlayer && warn(p, menu.getCarried())) return true;
      if (!fromPlayer
          && type == ClickType.SWAP
          && button >= 0
          && button < 41
          && warn(p, p.getInventory().getItem(button))) return true;
    }
    return false;
  }

  @SubscribeEvent
  public static void use(PlayerInteractEvent e) {
    if (!e.isCancelable() || !(e.getEntity() instanceof ServerPlayer p)) return;
    if (e instanceof PlayerInteractEvent.RightClickBlock click
        && (p.level().getBlockEntity(click.getPos()) instanceof MillEngine
            || p.level().getBlockEntity(click.getPos()) instanceof Syl.Post
            || p.level().getBlockEntity(click.getPos()) instanceof SylGarden.Field)) return;
    if ((e instanceof PlayerInteractEvent.RightClickItem
            || e instanceof PlayerInteractEvent.RightClickBlock)
        && Physical.transfer(e.getItemStack())
        && !p.isShiftKeyDown()) return;
    if (e instanceof PlayerInteractEvent.RightClickItem
        && (e.getItemStack().getItem() instanceof Syl.Tool
            || key(e.getItemStack().getItem()).matches("starling:(craft_scroll|scroll_.*)")))
      return;
    boolean denied = warn(p, e.getItemStack());
    if (!denied
        && e instanceof PlayerInteractEvent.RightClickBlock click
        && (!p.isShiftKeyDown() || e.getItemStack().isEmpty())) {
      var be = p.level().getBlockEntity(click.getPos());
      var block = p.level().getBlockState(click.getPos()).getBlock();
      boolean storage =
          be instanceof Relics.Vault
              || be instanceof ChestBlockEntity
              || be instanceof BarrelBlockEntity
              || be instanceof ShulkerBoxBlockEntity
              || be instanceof EnderChestBlockEntity;
      if (!storage
          && (be != null
              || block instanceof CraftingTableBlock
              || block instanceof AnvilBlock
              || block instanceof StonecutterBlock
              || block instanceof GrindstoneBlock
              || block instanceof LoomBlock
              || block instanceof CartographyTableBlock
              || !key(block.asItem()).startsWith("minecraft:"))) {
        denied = warn(p, new ItemStack(block));
        if (!denied && !(be instanceof MillEngine)) assign(be, p);
      }
    }
    if (denied) {
      e.setCanceled(true);
      p.inventoryMenu.broadcastFullState();
    }
  }

  @SubscribeEvent
  public static void speed(PlayerEvent.BreakSpeed e) {
    if (e.getEntity() instanceof ServerPlayer p && warn(p, p.getMainHandItem()))
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void place(BlockEvent.EntityPlaceEvent e) {
    if (e.getEntity() instanceof ServerPlayer p) {
      if (warn(p, new ItemStack(e.getPlacedBlock().getBlock()))) e.setCanceled(true);
      else assign(p.level().getBlockEntity(e.getPos()), p);
    }
  }

  @SubscribeEvent
  public static void attack(AttackEntityEvent e) {
    if (e.getEntity() instanceof ServerPlayer p && warn(p, p.getMainHandItem()))
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void breakBlock(BlockEvent.BreakEvent e) {
    if (e.getPlayer() instanceof ServerPlayer p && warn(p, p.getMainHandItem()))
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void eat(LivingEntityUseItemEvent.Start e) {
    if (e.getEntity() instanceof ServerPlayer p && warn(p, e.getItem())) e.setCanceled(true);
  }

  @SubscribeEvent
  public static void armor(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.isCreative()
        || p.isSpectator()) return;
    for (var slot : EquipmentSlot.values())
      if (slot.getType() == EquipmentSlot.Type.ARMOR) {
        var s = p.getItemBySlot(slot);
        if (!warn(p, s)) continue;
        p.setItemSlot(slot, ItemStack.EMPTY);
        p.getInventory().placeItemBackInInventory(s);
      }
  }

  // Only the pinned recipe crosses the network. The HUD uses the local inventory between updates.
  static void syncTracker(ServerPlayer p) {
    var v = new CompoundTag();
    v.putBoolean("tracker", true);
    var book = data(p);
    String id = book.getString("track");
    if (!id.isEmpty()) {
      catalog(p);
      var a = nodes.get(id);
      if (a != null && !a.recipes.isEmpty()) {
        var known = book.getCompound("known");
        boolean paid = known.getBoolean(id);
        v.put("target", a.tag());
        v.putBoolean("paid", paid);
        String rid = book.getString("trackRecipe");
        v.putString(
            "recipe",
            a.recipes.stream()
                .map(Object::toString)
                .filter(rid::equals)
                .findFirst()
                .orElse(a.recipes.get(0).toString()));
        ListTag blocked = new ListTag();
        if (paid) {
          for (String k : nodes.keySet())
            if (!known.getBoolean(k)) blocked.add(StringTag.valueOf(k));
        } else {
          var ready = learned(nodes, known);
          for (String k : a.costs.keySet())
            for (String opt : a.options(k))
              if (!a.usable(opt, nodes, ready)) blocked.add(StringTag.valueOf(opt));
          if (!a.parent.isEmpty() && !ready.contains(a.parent)) v.putString("requires", a.parent);
        }
        v.put("blocked", blocked);
      }
    }
    Network.view(p, v);
  }

  static int untrack(ServerPlayer p) {
    var book = Economy.child(new Economy(p, "market").user, "mastery");
    book.remove("track");
    book.remove("trackRecipe");
    syncTracker(p);
    p.sendSystemMessage(Component.literal("Suivi de recette arrêté"));
    return 1;
  }

  static int open(ServerPlayer p) {
    if (p.isSpectator()) return 0;
    Network.sessions.put(
        p, new Network.Session("mastery", UUID.randomUUID().getLeastSignificantBits()));
    catalog(p);
    sync(new Economy(p, "market"), true, "");
    return 1;
  }

  static void sync(Economy e, boolean open, String msg) {
    var p = e.p;
    var v = new CompoundTag();
    v.putBoolean("mastery", true);
    v.putBoolean("open", open);
    v.putLong("session", Network.sessions.get(p).token());
    v.putString("msg", msg);
    v.putLong("money", e.user.getLong("money"));
    v.putInt("xp", p.experienceLevel);
    v.put("book", Economy.child(e.user, "mastery").copy());
    var inv = new CompoundTag();
    for (var s : p.getInventory().items)
      if (!s.isEmpty() && !s.hasTag()) {
        String k = key(s.getItem());
        inv.putInt(k, inv.getInt(k) + s.getCount());
      }
    v.put("inv", inv);
    if (open) {
      ListTag list = new ListTag();
      nodes.values().forEach(a -> list.add(a.tag()));
      v.put("nodes", list);
    }
    Network.view(p, v);
  }

  static void handle(ServerPlayer p, Network.Request r) {
    catalog(p);
    var e = new Economy(p, "market");
    sync(e, false, apply(e, r));
    if (r.op().equals("track") || r.op().equals("learn")) syncTracker(p);
  }

  static String apply(Economy e, Network.Request r) {
    var d = Economy.child(e.user, "mastery");
    var known = Economy.child(d, "known");
    if (r.op().equals("refresh")) return "";
    if (r.op().equals("reward")) {
      int i = r.id();
      if (i < 0 || i > 3 || d.getBoolean("paid" + i)) return "Palier indisponible";
      long count = nodes.keySet().stream().filter(known::getBoolean).count();
      if (nodes.isEmpty() || count * 4 < nodes.size() * (i + 1)) return "Progression insuffisante";
      d.putBoolean("paid" + i, true);
      e.money(e.user, payouts[i]);
      d.putInt("stars", d.getInt("stars") + 5 * (i + 1));
      Crates.key(e, 3, i + 1);
      Crates.egg(e.p, 0, 3 * (i + 1));
      return "Récompenses reçues • " + (i + 1) * 25 + " %";
    }
    Node a = nodes.get(r.text());
    if (a == null) return "Recette inconnue";
    if (r.op().equals("track")) {
      if (r.id() < 0 || r.id() >= a.recipes.size()) return "Variante inconnue";
      String recipe = a.recipes.get(r.id()).toString();
      if (a.id.equals(d.getString("track")) && recipe.equals(d.getString("trackRecipe"))) {
        d.remove("track");
        d.remove("trackRecipe");
        return "Suivi arrêté";
      }
      d.putString("track", a.id);
      d.putString("trackRecipe", recipe);
      return "Recette suivie • ferme le menu pour voir les matériaux";
    }
    if (r.op().equals("fav")) {
      Economy.toggle(Economy.child(d, "fav"), a.id);
      return "";
    }
    if (!r.op().equals("learn") || known.getBoolean(a.id)) return "Déjà étudié";
    Set<String> ready = learned(nodes, known);
    if (!a.prerequisites(nodes, ready)) return "Débloque d’abord les crafts requis";
    if (e.p.experienceLevel < a.level) return "Niveau insuffisant";
    if (e.user.getLong("money") < a.price) return "Solde insuffisant";
    var bag = e.new Bag();
    if (!a.collect(bag, ready)) return "Matériaux insuffisants";
    bag.commit();
    e.money(e.user, -a.price);
    known.putBoolean(a.id, true);
    d.putLong("spent", d.getLong("spent") + a.price);
    d.putInt("materials", d.getInt("materials") + a.costs.values().stream().mapToInt(i -> i).sum());
    return a.special()
        ? "Technique spéciale débloquée"
        : "Craft débloqué • " + new ItemStack(item(a.id)).getHoverName().getString();
  }
}
