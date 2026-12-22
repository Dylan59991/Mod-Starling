package fr.starling;

import static net.minecraft.world.level.block.Blocks.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A plot is seven blocks wide, separated by three blocks of roadway. */
final class VillagePlan {
  final Town town;
  final int id, rank;
  final Map<BlockPos, BlockState> cells = new LinkedHashMap<>();
  final BlockPos origin;
  static final Block[] BENCH = {
    LECTERN,
    RED_WOOL,
    HAY_BLOCK,
    BRICKS,
    HAY_BLOCK,
    OAK_LOG,
    STONECUTTER,
    IRON_ORE,
    ANVIL,
    CRAFTING_TABLE,
    CAULDRON,
    RED_CARPET,
    EMERALD_ORE,
    CUT_COPPER,
    GRINDSTONE,
    LODESTONE,
    HAY_BLOCK,
    CAULDRON,
    AMETHYST_BLOCK,
    BOOKSHELF,
    SEA_LANTERN,
    CRYING_OBSIDIAN,
    CARTOGRAPHY_TABLE,
    WHITE_WOOL,
    SMITHING_TABLE,
    OBSIDIAN,
    IRON_BARS,
    FLOWERING_AZALEA,
    CHISELED_QUARTZ_BLOCK,
    AMETHYST_BLOCK
  };

  VillagePlan(Town t, int id, int rank) {
    this.town = t;
    this.id = id;
    this.rank = rank;
    origin = t.plot(id);
    if (rank == 0) {
      ruins();
      return;
    }
    if (id == 10) {
      well();
      return;
    }
    if (id == 4 || id == 27) {
      garden();
      return;
    }
    if (id == 25) {
      portal();
      return;
    }
    if (id == 15) wall();
    house();
  }

  void put(int x, int y, int z, Block block) {
    cells.put(town.offset(origin, x, y, z), block.defaultBlockState());
  }

  void ruins() {
    if (id == 10) {
      for (int x = -1; x <= 1; x++)
        for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) put(x, 0, z, MOSSY_COBBLESTONE);
    } else if (Set.of(0, 1, 3, 5, 7, 9, 12, 16, 19, 21, 24, 28).contains(id)) {
      for (int x = -3; x <= 3; x++)
        for (int z = -3; z <= 3; z++) {
          if (Math.max(Math.abs(x), Math.abs(z)) != 3 || x == 0 && z == 3) continue;
          int h = Math.abs(x) == 3 && Math.abs(z) == 3 ? 4 : Math.floorMod(x + 2 * z + id, 4);
          for (int y = 0; y < h; y++)
            put(x, y, z, h == 4 ? SPRUCE_LOG : y == 0 ? MOSSY_COBBLESTONE : SPRUCE_PLANKS);
        }
      if (id != 5 && id != 12)
        for (int a = -3; a <= 3; a++) {
          put(a, 4, -3, DARK_OAK_LOG);
          if (a < 0) put(a, 4, -2, SPRUCE_SLAB);
        }
      put(2, 0, -2, COBWEB);
      put(2, 1, -3, COBWEB);
    }
  }

  Block stone() {
    return switch (rank) {
      case 1 -> COBBLESTONE;
      case 2 -> STONE_BRICKS;
      case 3 -> POLISHED_ANDESITE;
      case 4 -> POLISHED_BLACKSTONE_BRICKS;
      default -> QUARTZ_BRICKS;
    };
  }

  Block light() {
    return rank > 3 ? OCHRE_FROGLIGHT : SHROOMLIGHT;
  }

  void well() {
    for (int x = -1; x <= 1; x++)
      for (int z = -1; z <= 1; z++) put(x, 0, z, x == 0 && z == 0 ? WATER : stone());
    for (int s : new int[] {-1, 1}) for (int y = 1; y <= 2; y++) put(s, y, 0, SPRUCE_FENCE);
    for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) put(x, 3, z, stone());
    put(0, 4, 0, light());
  }

  void garden() {
    for (int x = -3; x <= 3; x++)
      for (int z = -3; z <= 3; z++) {
        if (Math.abs(x) == 3 || Math.abs(z) == 3) {
          if (x != 0 || z != 3) put(x, 0, z, stone());
          continue;
        }
        if (x == 0) {
          put(x, -1, z, id == 4 && z == 0 ? WATER : stone());
          continue;
        }
        put(x, -1, z, id == 4 ? FARMLAND : GRASS_BLOCK);
        if (id == 4) {
          cells.put(
              town.offset(origin, x, -1, z),
              FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
          cells.put(town.offset(origin, x, 0, z), ((CropBlock) WHEAT).getStateForAge(7));
        } else put(x, 0, z, (x + z) % 2 == 0 ? ALLIUM : FLOWERING_AZALEA);
      }
    for (int s : new int[] {-1, 1}) {
      put(s * 3, 1, -3, light());
      put(s * 3, 1, 3, light());
    }
  }

  void portal() {
    for (int x = -2; x <= 2; x++)
      for (int y = 0; y <= 5; y++)
        if (Math.abs(x) == 2 || y == 5) put(x, y, 0, y % 2 == 0 ? CRYING_OBSIDIAN : stone());
    for (int x = -2; x <= 2; x++) put(x, -1, 0, light());
  }

  void wall() {
    for (int x = -25; x <= 35; x++)
      for (int z = -25; z <= 25; z++) {
        if (x != -25 && x != 35 && Math.abs(z) != 25) continue;
        if ((x == -25 || x == 35) ? Math.abs(z) < 3 : Math.abs(x) < 3) continue;
        for (int y = 0; y < 3 + (rank / 2); y++)
          cells.put(town.offset(town.getBlockPos(), x, y, z), stone().defaultBlockState());
        if ((x + z) % 2 == 0)
          cells.put(
              town.offset(town.getBlockPos(), x, 3 + rank / 2, z),
              ((x + z) % 10 == 0 ? light() : stone()).defaultBlockState());
      }
  }

  void house() {
    boolean tower = id == 2 || id == 15 || id == 18 || id == 28 || id == 29;
    int h = (tower ? 7 : id == 0 || id == 11 || id == 13 || id == 22 ? 5 : 3) + (rank >= 3 ? 1 : 0);
    Block roof =
        switch (rank) {
          case 1 -> SPRUCE_PLANKS;
          case 2 -> DARK_OAK_PLANKS;
          case 3 -> DEEPSLATE_TILES;
          case 4 -> PURPUR_BLOCK;
          default -> BLUE_TERRACOTTA;
        };
    if (rank >= 2)
      roof =
          switch (id) {
            case 1, 3, 11, 22 -> BRICKS;
            case 5, 9, 16 -> SPRUCE_PLANKS;
            case 2, 13, 20, 23 -> OXIDIZED_CUT_COPPER;
            case 6, 7, 8, 14, 26 -> DEEPSLATE_TILES;
            case 17, 18, 21, 24, 29 -> PURPUR_BLOCK;
            default -> roof;
          };
    for (int x = -3; x <= 3; x++)
      for (int z = -3; z <= 3; z++) {
        int a = Math.abs(x), b = Math.abs(z);
        put(x, -1, z, a == 3 || b == 3 ? stone() : OAK_PLANKS);
        if ((a == 3 || b == 3) && !(x == 0 && z == 3)) {
          for (int y = 0; y < h; y++) {
            Block w =
                a == 3 && b == 3
                    ? DARK_OAK_LOG
                    : y == 0 || y == h - 1
                        ? stone()
                        : a == 1 || b == 1
                            ? (id == 26 ? IRON_BARS : rank > 3 ? PURPLE_STAINED_GLASS : GLASS)
                            : tower ? stone() : STRIPPED_BIRCH_WOOD;
            if (id == 12 && a + b < 6 && y > 0) w = AIR;
            put(x, y, z, w);
          }
        }
        boolean hip = tower || id == 11 || id == 17 || id == 20 || id == 21 || id == 23;
        int rise = hip ? 3 - Math.max(a, b) : 3 - a;
        if (id == 15 || id == 28) {
          put(x, h, z, stone());
          if (Math.max(a, b) == 3 && (x + z) % 2 == 0) put(x, h + 1, z, stone());
        } else {
          put(
              x,
              h + rise,
              z,
              id == 12
                  ? (x % 2 == 0 ? RED_WOOL : WHITE_WOOL)
                  : rank == 5 && rise == 3 ? CUT_COPPER : roof);
          if (!hip && b == 3) for (int y = h; y < h + rise; y++) put(x, y, z, stone());
        }
      }
    put(0, h - 1, 3, light());
    put(0, h - 1, 0, light());
    put(-2, 0, -2, BENCH[id]);
    put(2, 0, -2, rank > 2 ? BOOKSHELF : SPRUCE_PLANKS);
    for (int i = 0; i < rank; i++)
      put(i - 2, h, 3, i == 2 ? light() : rank > 3 ? AMETHYST_BLOCK : CUT_COPPER);
    if (id == 2) {
      for (int i = -3; i <= 3; i++) {
        put(i, h - 1, 4, DARK_OAK_LOG);
        put(0, h - 1 + i, 4, DARK_OAK_LOG);
        if (Math.abs(i) > 1) {
          put(i, h - 1 + Integer.signum(i), 4, WHITE_WOOL);
          put(-Integer.signum(i), h - 1 + i, 4, WHITE_WOOL);
        }
      }
      put(0, h - 1, 4, CUT_COPPER);
    }
    if (id == 18 || id == 29) {
      put(0, h + 4, 0, AMETHYST_BLOCK);
      put(0, h + 5, 0, light());
    }
    if (id == 28 || id == 15)
      for (int x : new int[] {-3, 3})
        for (int z : new int[] {-3, 3}) {
          put(x, h + 2, z, stone());
          put(x, h + 3, z, light());
          if (id == 28) {
            put(x, h + 4, z, SPRUCE_FENCE);
            put(x, h + 5, z, PURPLE_WOOL);
          }
        }
    if (id == 1) {
      put(1, 0, 1, CAMPFIRE);
      put(-1, 0, 0, RED_WOOL);
      put(-1, 0, -1, WHITE_WOOL);
    }
    if (id == 3 || id == 8 || id == 11) {
      for (int y = 0; y <= h + 3; y++) put(2, y, -1, id == 8 ? POLISHED_BLACKSTONE_BRICKS : BRICKS);
      put(2, h + 4, -1, CAMPFIRE);
    }
    if (id == 0 || id == 11 || id == 22 || id == 13) {
      for (int x = -2; x <= 2; x++) put(x, 3, 4, rank >= 3 ? CUT_COPPER : SPRUCE_SLAB);
      for (int x : new int[] {-2, 2}) {
        for (int y = 0; y < 3; y++) put(x, y, 4, DARK_OAK_FENCE);
        put(x, 4, 4, light());
      }
    }
    if (id == 23) {
      for (int k = -1; k <= 1; k++) {
        put(k, h + 1, 0, RED_WOOL);
        put(0, h + 1, k, RED_WOOL);
      }
    }
    if (id == 28 || id == 0) {
      for (int k = 0; k < 4; k++) put(0, h + 3 + k, 0, DARK_OAK_FENCE);
      for (int k = 1; k <= 3; k++)
        for (int dy = 5; dy <= 6; dy++) put(k, h + dy, 0, k == 2 ? YELLOW_WOOL : PURPLE_WOOL);
    }
    if (id == 18 || id == 29) {
      for (int y = 0; y <= h + 5; y++) put(0, y, -1, y % 2 == 0 ? AMETHYST_BLOCK : light());
      for (int k = -1; k <= 1; k++) put(k, h + 6, 0, AMETHYST_BLOCK);
    }
    if (id == 5 || id == 7 || id == 9 || id == 16)
      for (int k = -2; k <= 2; k++)
        put(k, 0, -2, id == 5 ? SPRUCE_LOG : id == 7 ? IRON_ORE : HAY_BLOCK);
    if (id == 12 || id == 13)
      for (int k = -2; k <= 2; k++) put(k, 0, -1, k == 0 ? CUT_COPPER : DARK_OAK_PLANKS);
    if (id == 19 || id == 17 || id == 22 || id == 24)
      for (int k = -2; k <= 2; k++) for (int y = 0; y < 2; y++) put(k, y, -2, BOOKSHELF);
    if (id == 26)
      for (int x = -2; x <= 2; x++) for (int y = 0; y < 3; y++) put(x, y, -1, IRON_BARS);
  }

  record Change(BlockPos pos, BlockState before, BlockState after) {
    String blocked(Town t, boolean live) {
      var w = t.getLevel();
      if (!w.hasChunkAt(pos)) return "Approche-toi de la parcelle";
      var state = w.getBlockState(pos);
      if (state.equals(after)) return "";
      if (!state.isAir()
          && !state.is(before.getBlock())
          && !(state.getBlock() instanceof BushBlock)
          && !state.is(SNOW)
          && !(pos.getY() == t.getBlockPos().getY() - 1
              && (state.is(GRASS_BLOCK) || state.is(DIRT))))
        return "Dégage " + state.getBlock().getName().getString();
      if (w.getBlockEntity(pos) != null && !state.is(before.getBlock())) return "Bloc occupé";
      if (live
          && !after.isAir()
          && !w.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty())
        return "Passage occupé";
      return "";
    }
  }

  static List<Change> changes(Town t, int id) {
    int rank = t.ranks[id];
    var old = new VillagePlan(t, id, rank).cells;
    var next = new VillagePlan(t, id, rank + 1).cells;
    var result = new ArrayList<Change>();
    for (var p : old.keySet())
      if (!next.containsKey(p)) result.add(new Change(p, old.get(p), AIR.defaultBlockState()));
    for (var e : next.entrySet())
      result.add(
          new Change(
              e.getKey(), old.getOrDefault(e.getKey(), AIR.defaultBlockState()), e.getValue()));
    return result;
  }
}
