package fr.starling;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Five independent decks, one contract from each deck on the board. Stable IDs 0..1499. */
final class MillerLedger {
  static final int SIZE = 300;
  static final String[] TITLES = {
    "Les greniers", "La charpente", "L’atelier", "La carrière", "Les meules"
  };
  static final String[] VERBS = {"Livrer", "Livrer", "Fabriquer", "Extraire", "Produire ici"};
  static final List<Item> FOOD =
      List.of(
          Items.WHEAT,
          Items.CARROT,
          Items.POTATO,
          Items.BEETROOT,
          Items.BREAD,
          Items.APPLE,
          Items.MELON_SLICE,
          Items.PUMPKIN,
          Items.SWEET_BERRIES,
          Items.COCOA_BEANS,
          Items.SUGAR_CANE,
          Items.EGG,
          Items.BAKED_POTATO,
          Items.COOKIE,
          Items.DRIED_KELP);
  static final List<Item> BUILD =
      List.of(
          Items.OAK_LOG,
          Items.SPRUCE_LOG,
          Items.BIRCH_LOG,
          Items.DARK_OAK_LOG,
          Items.COBBLESTONE,
          Items.ANDESITE,
          Items.GRANITE,
          Items.DIORITE,
          Items.STONE_BRICKS,
          Items.MUD_BRICKS,
          Items.COBBLED_DEEPSLATE,
          Items.GLASS,
          Items.TUFF,
          Items.SMOOTH_STONE,
          Items.BRICKS);
  static final List<Item> WORK =
      List.of(
          Items.BARREL,
          Items.CHEST,
          Items.LADDER,
          Items.OAK_FENCE,
          Items.OAK_SLAB,
          Items.STONE_SLAB,
          Items.LANTERN,
          Items.CRAFTING_TABLE,
          Items.FURNACE,
          Items.LEVER,
          Items.OAK_DOOR,
          Items.COMPOSTER,
          Items.OAK_TRAPDOOR,
          Items.TORCH,
          Items.OAK_STAIRS);
  static final List<Block> MINE =
      List.of(
          Blocks.STONE,
          Blocks.ANDESITE,
          Blocks.GRANITE,
          Blocks.DIORITE,
          Blocks.DEEPSLATE,
          Blocks.COAL_ORE,
          Blocks.IRON_ORE,
          Blocks.COPPER_ORE,
          Blocks.GRAVEL,
          Blocks.CLAY,
          Blocks.SAND,
          Blocks.SANDSTONE,
          Blocks.CALCITE,
          Blocks.TUFF,
          Blocks.NETHERRACK);
  static final List<Item> SUPPLIES =
      List.of(
          Items.WHEAT_SEEDS,
          Items.PUMPKIN_SEEDS,
          Items.MELON_SEEDS,
          Items.BEETROOT_SEEDS,
          Items.BONE_MEAL,
          Items.SUGAR,
          Items.STRING,
          Items.LEATHER,
          Items.WHITE_WOOL,
          Items.STICK,
          Items.FLINT,
          Items.PAPER,
          Items.COPPER_INGOT,
          Items.IRON_NUGGET,
          Items.GOLD_NUGGET,
          Items.CHARCOAL,
          Items.REDSTONE,
          Items.BRICK,
          Items.GLASS_BOTTLE,
          Items.FEATHER,
          Items.HAY_BLOCK,
          Items.HONEYCOMB,
          Items.OAK_SAPLING,
          Items.SPRUCE_SAPLING,
          Items.BIRCH_SAPLING,
          Items.BAMBOO,
          Items.KELP,
          Items.COAL,
          Items.CLAY_BALL,
          Items.INK_SAC);
  static final List<String> PRODUCTS =
      List.of(
          "wheat_flour",
          "corn_flour",
          "barley_flour",
          "rice_flour",
          "cocoa_powder",
          "coal_powder",
          "fine_salt");

  record Quest(int id, int lane, ItemStack target, ItemStack delivery, int reward) {
    int counter(ServerPlayer p) {
      return switch (lane) {
        case 2 -> p.getStats().getValue(Stats.ITEM_CRAFTED.get(target.getItem()));
        case 3 -> p.getStats().getValue(Stats.BLOCK_MINED.get(Block.byItem(target.getItem())));
        default -> 0;
      };
    }
  }

  record Deal(ItemStack item, int price) {}

  static Quest quest(int id) {
    int lane = id / SIZE,
        column = lane == 4 ? 30 : 20,
        row = id % SIZE / column,
        extra = id % column;
    Item item =
        switch (lane) {
          case 0 -> FOOD.get(row);
          case 1 -> BUILD.get(row);
          case 2 -> WORK.get(row);
          case 3 -> MINE.get(row).asItem();
          case 4 ->
              switch (row) {
                case 7 -> Items.BONE_MEAL;
                case 8 -> Items.SUGAR;
                case 9 -> Mill.item("millstone");
                default -> Mill.item(PRODUCTS.get(row));
              };
          default -> throw new IllegalArgumentException();
        };
    int size = 1 + (row * 7 + extra * 3) % 5;
    int amount =
        switch (lane) {
          case 0, 1 -> size * 4;
          case 2 -> size;
          case 3 -> row >= 5 && row <= 7 ? size : size * 4;
          default -> size * 2;
        };
    return new Quest(
        id,
        lane,
        new ItemStack(item, amount),
        new ItemStack(
            SUPPLIES.get(extra) == item ? Items.WHEAT : SUPPLIES.get(extra), 1 + (row + extra) % 4),
        3 + lane + size);
  }

  final int[] completed = new int[5];
  int craftedBase, minedBase, output;
  boolean active;
  int station; // 0 until first spawn, then the same numbered spot for the lifetime of the mill.
  private long seed;
  private final int[][] order = new int[5][SIZE];
  private List<Deal> shop;

  void prepare(long site) {
    if (shop == null || site != seed) {
      seed = site;
      var random = new Random(site);
      for (int lane = 0; lane < 5; lane++) {
        var deck = order[lane];
        for (int i = 0; i < SIZE; i++) {
          int j = random.nextInt(i + 1);
          deck[i] = deck[j];
          deck[j] = lane * SIZE + i;
        }
      }
      shop = deals(random);
    }
  }

  void start(long site, ServerPlayer p) {
    prepare(site);
    if (!active) {
      active = true;
      craftedBase = current(2).counter(p);
      minedBase = current(3).counter(p);
    }
  }

  static List<Deal> deals(Random r) {
    var stock = new ArrayList<>(MillLoot.ITEMS.subList(0, 12));
    stock.addAll(
        List.of(
            "stellar_shard",
            "luck_fragment",
            "luck_elixir",
            "sea_shell",
            "luck_charm",
            "craft_scroll",
            "xmas_essence"));
    Collections.shuffle(stock, r);
    var result = new ArrayList<Deal>();
    for (int i = 0; i < 3; i++) {
      var id = stock.get(i);
      boolean common = MillLoot.ITEMS.subList(0, 18).contains(id);
      result.add(
          new Deal(
              new ItemStack(Mill.item(id), common ? 2 + r.nextInt(5) : 1),
              (common ? 2 : 8) + r.nextInt(6)));
    }
    result.add(new Deal(LuckyContent.block(r.nextInt(20)), 10 + r.nextInt(12)));
    result.add(new Deal(new ItemStack(Mill.item(MillTreasure.CRATE)), 15 + r.nextInt(13)));
    result.add(new Deal(new ItemStack(Mill.item("mill_plan")), 4 + r.nextInt(4)));
    var parts = new ArrayList<>(MillLoot.ITEMS.subList(12, 17));
    Collections.shuffle(parts, r);
    for (int i = 0; i < 4; i++)
      result.add(new Deal(new ItemStack(Mill.item(parts.get(i))), 5 + r.nextInt(10)));
    return List.copyOf(result);
  }

  List<Deal> shop() {
    return shop;
  }

  Quest current(int lane) {
    return quest(order[lane][completed[lane] % SIZE]);
  }

  int reputation() {
    return Math.min(1000, Arrays.stream(completed).sum() * 10);
  }

  // A millstone denotes output of any recipe, including automated grinding.
  void produced(ItemStack result, long site) {
    if (!active) return;
    prepare(site);
    var q = current(4);
    if (q.target.is(Mill.item("millstone")) || result.is(q.target.getItem()))
      output = Math.min(q.target.getCount(), output + result.getCount());
  }

  static int count(ServerPlayer p, ItemStack sample) {
    return p.getInventory().items.stream()
        .filter(s -> ItemStack.isSameItemSameTags(s, sample))
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  int progress(ServerPlayer p, Quest q) {
    return Math.max(
        0,
        switch (q.lane) {
          case 2 -> q.counter(p) - craftedBase;
          case 3 -> q.counter(p) - minedBase;
          case 4 -> output;
          default -> count(p, q.target);
        });
  }

  static ItemStack coin(int amount) {
    return new ItemStack(Mill.item("exchange_coin"), amount);
  }

  static final String FULL = "Libère une place dans ton sac.";

  String claim(ServerPlayer p, int lane) {
    var q = current(lane);
    var bag = new Economy(p, "market").new Bag();
    if (progress(p, q) < q.target.getCount()) return "Objectif à terminer.";
    if (lane < 2 && !bag.move(q.target, -q.target.getCount())
        || !bag.move(q.delivery, -q.delivery.getCount())) return "Livraison incomplète.";
    if (!bag.move(coin(1), q.reward)) return FULL;
    bag.commit();
    completed[lane]++;
    if (lane == 2) craftedBase = current(lane).counter(p);
    if (lane == 3) minedBase = current(lane).counter(p);
    if (lane == 4) output = 0;
    return "Contrat rempli • +" + q.reward + " pièces";
  }

  String buy(ServerPlayer p, int index) {
    var d = shop.get(index);
    var bag = new Economy(p, "market").new Bag();
    if (!bag.move(coin(1), -d.price)) return "Pas assez de pièces.";
    if (!bag.move(d.item, d.item.getCount())) return FULL;
    bag.commit();
    return "Échange réussi !";
  }

  CompoundTag save() {
    var n = new CompoundTag();
    n.putInt("Corner", station);
    n.putBoolean("Active", active);
    n.putIntArray("Completed", completed.clone());
    n.putInt("Craft", craftedBase);
    n.putInt("Mine", minedBase);
    n.putInt("Output", output);
    return n;
  }

  void load(CompoundTag n) {
    // The old Station index described spots beside the controller. Pick a free corner once.
    station = n.getInt("Corner");
    active = n.getBoolean("Active");
    int[] counts = n.getIntArray("Completed");
    if (counts.length == 5) System.arraycopy(counts, 0, completed, 0, 5);
    craftedBase = n.getInt("Craft");
    minedBase = n.getInt("Mine");
    output = n.getInt("Output");
  }
}
