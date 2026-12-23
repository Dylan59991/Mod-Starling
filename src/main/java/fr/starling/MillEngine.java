package fr.starling;

import java.util.*;
import java.util.stream.IntStream;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

final class MillEngine extends RandomizableContainerBlockEntity implements WorldlyContainer {
  static final int[] MAX = {5000, 10000, 8000, 15000};
  static final int[] SPEED = {2, 3, 4, 6, 10}; // half units
  static final int[] CAP = {9, 18, 27, 36, 54};
  static final int[] FEED = IntStream.range(0, 9).toArray();
  static final int[][] DRAIN =
      Arrays.stream(CAP).mapToObj(n -> IntStream.range(9, n + 9).toArray()).toArray(int[][]::new);
  static final String[] PART = {"Pales", "Engrenages", "Meules", "Axe"};
  static final String[] PHASE = {
    "Nettoyage",
    "Structure et coffre",
    "Transmission",
    "Pales",
    "Meules",
    "Mise en service",
    "En service"
  };
  static final String[] STATUS = {
    "À restaurer",
    "En attente",
    "Vent nul",
    "Pièce cassée",
    "Stock plein",
    "Broyage",
    "Débloquer /craft",
    "Mécanisme grippé"
  };
  static final String[] NAMES = {"Artisanal", "Renforcé", "Mécanique", "Industriel", "Magistral"};
  NonNullList<ItemStack> contents = NonNullList.withSize(63, ItemStack.EMPTY);
  int lootVersion = 1;
  final MillerLedger ledger = new MillerLedger();
  int installed, stage, tier, wind, status, oil, work, total;
  String job = "";
  int[] life = MAX.clone();
  final ContainerData data =
      new ContainerData() {
        public int getCount() {
          return 16;
        }

        public int get(int i) {
          return switch (i) {
            case 0 -> stage;
            case 1 -> tier;
            case 2 -> wind;
            case 3 -> status;
            case 4 -> work;
            case 5 -> oil;
            case 6, 7, 8, 9 -> life[i - 6];
            case 10 -> total & 65535;
            case 11 -> total >>> 16;
            case 12 -> duration;
            case 14 -> installed & 65535;
            case 15 -> installed >>> 16;
            default -> health();
          };
        }

        public void set(int i, int v) {}
      };
  int duration;

  MillEngine(BlockPos pos, BlockState state) {
    super(Mill.ENGINE.get(), pos, state);
  }

  protected Component getDefaultName() {
    return Component.literal("Moulin mécanique");
  }

  public int getContainerSize() {
    return contents.size();
  }

  protected NonNullList<ItemStack> getItems() {
    return contents;
  }

  protected void setItems(NonNullList<ItemStack> v) {
    contents = v;
  }

  protected AbstractContainerMenu createMenu(int id, Inventory inv) {
    return new MillMenu(id, inv, this, data);
  }

  public void load(CompoundTag n) {
    super.load(n);
    contents = NonNullList.withSize(63, ItemStack.EMPTY);
    ContainerHelper.loadAllItems(n, contents);
    lootVersion = n.getInt("MillLootVersion");
    ledger.load(n.getCompound("Miller"));
    stage = n.getInt("Stage");
    installed = n.getInt("Installed");
    tier = n.getInt("Tier");
    work = n.getInt("Work");
    oil = n.getInt("Oil");
    total = n.getInt("Total");
    job = n.getString("Job");
    life = n.getIntArray("Life");
    if (life.length != 4) life = MAX.clone();
  }

  protected void saveAdditional(CompoundTag n) {
    super.saveAdditional(n);
    ContainerHelper.saveAllItems(n, contents);
    n.putInt("MillLootVersion", lootVersion);
    n.put("Miller", ledger.save());
    n.putInt("Stage", stage);
    n.putInt("Installed", installed);
    n.putInt("Tier", tier);
    n.putInt("Work", work);
    n.putInt("Oil", oil);
    n.putInt("Total", total);
    n.putIntArray("Life", life);
    n.putString("Job", job);
  }

  // Forge hoppers consult the capability before falling back to WorldlyContainer.
  private LazyOptional<IItemHandlerModifiable>[] sides =
      SidedInvWrapper.create(this, Direction.values());

  @Override
  public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
    if (cap == ForgeCapabilities.ITEM_HANDLER) {
      if (isRemoved() || side == null) return LazyOptional.empty();
      return sides[side.ordinal()].cast();
    }
    return super.getCapability(cap, side);
  }

  @Override
  public void invalidateCaps() {
    super.invalidateCaps();
    for (var side : sides) side.invalidate();
  }

  @Override
  public void reviveCaps() {
    super.reviveCaps();
    sides = SidedInvWrapper.create(this, Direction.values());
  }

  public int[] getSlotsForFace(Direction side) {
    return stage < 6 ? new int[0] : side == Direction.DOWN ? DRAIN[tier] : FEED;
  }

  public boolean canTakeItemThroughFace(int i, ItemStack s, Direction side) {
    return stage == 6 && side == Direction.DOWN && i >= 9 && i < 9 + CAP[tier];
  }

  public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction side) {
    return side != Direction.DOWN && canPlaceItem(i, s);
  }

  public boolean canPlaceItem(int i, ItemStack s) {
    return stage == 6 && i < 9 && Milling.recipes(level).stream().anyMatch(r -> r.accepts(s));
  }

  static List<ItemStack> bill(int action, int tier) {
    return switch (action) {
      case 1 ->
          List.of(
              new ItemStack(Items.OAK_PLANKS, 12),
              new ItemStack(Items.STONE_BRICKS, 8),
              new ItemStack(Items.CHEST));
      case 2 ->
          List.of(
              new ItemStack(Items.COPPER_INGOT, 16),
              new ItemStack(Mill.item("iron_gear"), 4),
              new ItemStack(Mill.item("drive_shaft")));
      case 3 -> List.of(new ItemStack(Items.WHITE_WOOL, 24));
      case 4 -> List.of(new ItemStack(Mill.item("millstone"), 2));
      case 6 ->
          List.of(
              new ItemStack(Mill.item("iron_gear"), (tier + 1) * 2),
              new ItemStack(Items.GOLD_INGOT, (tier + 1) * 4));
      case 7 -> List.of(new ItemStack(Mill.item("machine_oil")));
      case 8 -> List.of(new ItemStack(Mill.item("repair_kit")));
      case 9 -> List.of(new ItemStack(Items.WHITE_WOOL, 6));
      case 10 -> List.of(new ItemStack(Mill.item("iron_gear")));
      case 11 -> List.of(new ItemStack(Mill.item("millstone")));
      case 12 -> List.of(new ItemStack(Mill.item("drive_shaft")));
      default -> List.of();
    };
  }

  boolean act(ServerPlayer p, int action) {
    if (!stillValid(p)
        || p.isSpectator()
        || action < 0
        || action > 13
        || (stage < 6 ? action != stage : action < 6)) return false;
    if (action == 6 && (tier >= 4 || total == 0)
        || action == 7 && oil > 0
        || action == 8 && Arrays.equals(life, MAX)
        || action >= 9 && action <= 12 && life[action - 9] == MAX[action - 9]) return false;
    var bag = p.getInventory();
    var costs = remaining(action, tier, installed);
    for (ItemStack cost : costs) {
      if (action >= 6 && CraftMastery.warn(p, cost)) return false;
      if (!p.isCreative()
          && bag.items.stream()
                  .filter(s -> ItemStack.isSameItemSameTags(s, cost))
                  .mapToInt(ItemStack::getCount)
                  .sum()
              < cost.getCount()) {
        p.sendSystemMessage(
            Component.literal("Matériau manquant • " + cost.getCount() + " × ")
                .append(cost.getHoverName()));
        return false;
      }
    }
    if (!p.isCreative())
      for (ItemStack cost : costs) {
        int left = cost.getCount();
        for (int i = 0; i < bag.items.size() && left > 0; i++)
          if (ItemStack.isSameItemSameTags(bag.getItem(i), cost))
            left -= bag.removeItem(i, left).getCount();
      }
    if (action < 6) {
      restore(action);
      installed = 0;
      stage++;
    } else if (action == 6) tier++;
    else if (action == 7) oil = 500;
    else if (action == 8)
      for (int i = 0; i < 4; i++) life[i] = Math.min(MAX[i], life[i] + MAX[i] / 4);
    else if (action <= 12) life[action - 9] = MAX[action - 9];
    if (action == 5 || action == 13) CraftMastery.assign(this, p);
    level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, .5f, 1.3f);
    setChanged();
    return true;
  }

  // The controller sits on the second floor. Only replace damaged parts of the template.
  void patch(int x, int y, int z, Block before, Block after) {
    Direction front = getBlockState().getValue(Mill.FACING);
    var pos = worldPosition.relative(front.getClockWise(), x).above(y).relative(front, z);
    if (level.hasChunkAt(pos)
        && level.getBlockState(pos).is(before)
        && level.getBlockEntity(pos) == null)
      MillSites.patch((net.minecraft.server.level.ServerLevel) level, pos, after);
  }

  void restore(int step) {
    switch (step) {
      case 0 -> {
        for (int x : new int[] {-1, 1}) patch(x, 0, 1, Blocks.COBWEB, Blocks.AIR);
      }
      case 1, 3 -> {
        for (var t : targets(step)) patch(t.x, t.y, t.z, t.before, t.after);
      }
      case 2 -> patch(0, 12, 6, Blocks.EXPOSED_COPPER, Blocks.COPPER_BLOCK);
      case 4 -> {
        for (int x : new int[] {-1, 1})
          patch(x, 6, 0, Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
      }
      case 5 -> patch(0, 12, 7, Blocks.AMETHYST_BLOCK, Blocks.SEA_LANTERN);
    }
  }

  // Structure costs are split across the physical locations, so manual and
  // controller installation can be mixed without charging twice.
  record Target(int x, int y, int z, Block before, Block after, Item material, int count) {
    BlockPos position(MillEngine engine) {
      Direction front = engine.getBlockState().getValue(Mill.FACING);
      return engine.worldPosition.relative(front.getClockWise(), x).above(y).relative(front, z);
    }
  }

  static final List<Target> BUILDING = new ArrayList<>(), BLADES = new ArrayList<>();

  static {
    for (int x : new int[] {-2, 2}) {
      BUILDING.add(
          new Target(
              x, -5, 6, Blocks.CRACKED_STONE_BRICKS, Blocks.STONE_BRICKS, Items.STONE_BRICKS, 4));
      BUILDING.add(
          new Target(
              x, 18, 2, Blocks.MOSSY_COBBLESTONE, Blocks.DARK_OAK_PLANKS, Items.OAK_PLANKS, 3));
      BUILDING.add(
          new Target(x, 0, -2, Blocks.STRIPPED_OAK_LOG, Blocks.DARK_OAK_LOG, Items.OAK_PLANKS, 3));
    }
    BUILDING.add(new Target(3, 0, 0, Blocks.COMPOSTER, Blocks.BARREL, Items.CHEST, 1));
    for (int a : new int[] {-1, 1})
      for (int b : new int[] {-1, 1})
        for (int k = 3; k <= 8; k++)
          BLADES.add(
              new Target(
                  a * k,
                  12 + b * k,
                  7,
                  Blocks.LIGHT_GRAY_WOOL,
                  Blocks.WHITE_WOOL,
                  Items.WHITE_WOOL,
                  1));
  }

  static List<Target> targets(int step) {
    return step == 1 ? BUILDING : step == 3 ? BLADES : List.of();
  }

  static List<ItemStack> remaining(int action, int tier, int mask) {
    var costs = bill(action, tier);
    var list = targets(action);
    for (int i = 0; i < list.size(); i++)
      if ((mask & (1 << i)) != 0) {
        var target = list.get(i);
        for (var s : costs) if (s.is(target.material)) s.shrink(target.count);
      }
    return costs.stream().filter(s -> !s.isEmpty()).toList();
  }

  boolean install(ServerPlayer p, BlockPos pos, ItemStack held) {
    var list = targets(stage);
    for (int i = 0; i < list.size(); i++) {
      var t = list.get(i);
      if (!pos.equals(t.position(this)) || (installed & (1 << i)) != 0) continue;
      if (!held.is(t.material) || !p.isCreative() && held.getCount() < t.count) {
        hint(p, t);
        return true;
      }
      if (!level.getBlockState(pos).is(t.before)
          || !MillSites.patch((net.minecraft.server.level.ServerLevel) level, pos, t.after)) {
        p.sendSystemMessage(
            Component.literal("§eEmplacement modifié. Termine cette étape au contrôleur."));
        return true;
      }
      if (!p.isCreative()) held.shrink(t.count);
      installed |= 1 << i;
      if (Integer.bitCount(installed) == list.size()) {
        stage++;
        installed = 0;
        p.displayClientMessage(
            Component.literal("§aÉtape terminée • Retourne au contrôleur"), true);
      }
      level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, .5f, 1.3f);
      setChanged();
      return true;
    }
    return false;
  }

  void hint(ServerPlayer p, Target t) {
    var pos = t.position(this);
    String piece =
        t.before == Blocks.MOSSY_COBBLESTONE
            ? "Toit"
            : t.material == Items.WHITE_WOOL
                ? "Pale"
                : t.material == Items.CHEST
                    ? "Stockage"
                    : t.material == Items.OAK_PLANKS ? "Poutre" : "Mur";
    p.displayClientMessage(
        Component.literal("§b" + piece + " • Clic droit avec " + t.count + " × ")
            .append(t.material.getDescription())
            .append(" §e• " + pos.toShortString()),
        true);
  }

  boolean showGuide(ServerPlayer p) {
    var list = targets(stage);
    Target nearest = null;
    var hand = p.getMainHandItem();
    boolean holdingMaterial = false;
    for (int i = 0; i < list.size(); i++)
      if ((installed & (1 << i)) == 0 && hand.is(list.get(i).material)) holdingMaterial = true;
    double best = Double.MAX_VALUE;
    for (int i = 0; i < list.size(); i++) {
      if ((installed & (1 << i)) != 0) continue;
      var t = list.get(i);
      var pos = t.position(this);
      if (holdingMaterial && !hand.is(t.material)) continue;
      double distance = p.distanceToSqr(pos.getCenter());
      if (distance < best) {
        best = distance;
        nearest = t;
      }
      if (distance > 144) continue;
      // Trace a luminous cube around each unresolved position.
      var dust =
          new net.minecraft.core.particles.DustParticleOptions(
              new org.joml.Vector3f(.05f, .95f, 1f), .85f);
      double f = (p.tickCount % 40) / 35.0;
      for (double a : new double[] {-.045, 1.045})
        for (double b : new double[] {-.045, 1.045}) {
          var w = p.serverLevel();
          w.sendParticles(
              p, dust, true, pos.getX() + f, pos.getY() + a, pos.getZ() + b, 1, 0, 0, 0, 0);
          w.sendParticles(
              p, dust, true, pos.getX() + a, pos.getY() + f, pos.getZ() + b, 1, 0, 0, 0, 0);
          w.sendParticles(
              p, dust, true, pos.getX() + a, pos.getY() + b, pos.getZ() + f, 1, 0, 0, 0, 0);
        }
    }
    if (nearest == null) return false;
    if (p.tickCount % 20 == 0) hint(p, nearest);
    return true;
  }

  int weather() {
    if (level.isThundering()) return 4;
    var biome = level.getBiome(worldPosition);
    int bias = (biome.is(Biomes.MEADOW) ? 1 : 0) + (worldPosition.getY() > 90 ? 1 : 0);
    long slice = level.getGameTime() / 1200;
    int roll =
        Math.floorMod(net.minecraft.util.Mth.getSeed(worldPosition) ^ slice * 7919L, 100)
            + bias * 8;
    return level.isRaining() ? 3 : roll < 5 ? 0 : roll < 25 ? 1 : roll < 85 ? 2 : 3;
  }

  int health() {
    int min = 100;
    for (int i = 0; i < 4; i++) min = Math.min(min, (life[i] * 100 + MAX[i] - 1) / MAX[i]);
    return min;
  }

  void tick() {
    if ((level.getGameTime() + worldPosition.asLong()) % 40 == 0) Miller.attend(this);
    if (lootVersion == 0 && level.getGameTime() % 20 == 0)
      MillTreasure.migrate(this, (net.minecraft.server.level.ServerLevel) level);
    if (level.getGameTime() % 20 == 0) wind = weather();
    if (stage != 6) {
      status = 0;
      return;
    }
    status = process();
  }

  int process() {
    int h = health();
    if (h == 0) return 3;
    if (wind == 0) return 2;
    if (h <= 20 && oil == 0) {
      if (level.getGameTime() % 100 == 0)
        level.playSound(
            null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, .45f, .6f);
      if (h <= 5 && level.getGameTime() % 100 < 80) return 7;
    }
    int input = -1;
    for (int i : FEED)
      if (!contents.get(i).isEmpty()) {
        input = i;
        break;
      }
    if (input < 0) return 1;
    var src = contents.get(input);
    for (Milling r : Milling.recipes(level)) {
      if (!r.accepts(src)) continue;
      var out = r.getResultItem(level.registryAccess());
      if (!job.equals(r.getId().toString())) {
        job = r.getId().toString();
        work = 0;
        setChanged();
      }
      duration = r.seconds * 160;
      if (CraftMastery.denyMachine(this, src) || CraftMastery.denyMachine(this, out)) return 6;
      int room = 0;
      for (int j : DRAIN[tier]) {
        var dest = contents.get(j);
        if (dest.isEmpty() || ItemStack.isSameItemSameTags(dest, out))
          room += out.getMaxStackSize() - dest.getCount();
        if (room >= out.getCount()) break;
      }
      if (room < out.getCount()) return 4;
      // One second costs 160 units. Keep the remainder for fractional tier and wind ratios.
      work += SPEED[tier] * wind * (h <= 20 && oil == 0 ? 1 : 2);
      setChanged();
      if (work < duration) return 5;
      work -= duration;
      src.shrink(1);
      int left = out.getCount();
      for (int j : DRAIN[tier]) {
        var dest = contents.get(j);
        if (!dest.isEmpty() && !ItemStack.isSameItemSameTags(dest, out)) continue;
        int add = Math.min(left, out.getMaxStackSize() - dest.getCount());
        if (dest.isEmpty()) contents.set(j, out.copyWithCount(add));
        else dest.grow(add);
        left -= add;
        if (left == 0) break;
      }
      total += out.getCount();
      if (ledger.active) ledger.produced(out, Miller.seed(this));
      int wear = wind == 4 ? 3 : 1;
      if (oil > 0) {
        oil--;
        wear = wind == 4 ? 1 : 0;
      }
      for (int i = 0; i < 4; i++) life[i] = Math.max(0, life[i] - wear);
      return 5;
    }
    return 1;
  }
}
