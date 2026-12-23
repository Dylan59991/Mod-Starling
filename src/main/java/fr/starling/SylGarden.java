package fr.starling;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.RegistryObject;

/** Standalone garden. Only uses farmland and empty spaces, never force-loads chunks. */
final class SylGarden extends Block implements EntityBlock {
  // Same capabilities for the new casings. Saved flags are indexed by role.
  static final int[] roles = {0, 1, 2, 3, 4, 5, 4, 1, 5, 2, 3, 4, 4, 1, 2, 3};
  static final List<RegistryObject<Block>> crops = new ArrayList<>();
  static final RegistryObject<SylGarden> CORE =
      Starling.BLOCKS.register("machine_0", SylGarden::new);
  static final RegistryObject<BlockEntityType<Field>> TYPE =
      Mill.TYPES.register(
          "syl_garden", () -> BlockEntityType.Builder.of(Field::new, CORE.get()).build(null));
  static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);

  static class Plant extends Block {
    Plant() {
      super(
          BlockBehaviour.Properties.copy(Blocks.WHEAT)
              .noLootTable()
              .noOcclusion()
              .lightLevel(s -> s.getValue(AGE) * 3));
      registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    @Override
    public void animateTick(
        BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
      if (state.getValue(AGE) == 3 && random.nextInt(14) == 0)
        level.addParticle(
            net.minecraft.core.particles.ParticleTypes.END_ROD,
            pos.getX() + random.nextDouble(),
            pos.getY() + .65,
            pos.getZ() + random.nextDouble(),
            0,
            .012,
            0);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
      b.add(AGE);
    }
  }

  static void register() {
    for (int i = 0; i < SylFarm.product.length; i++)
      crops.add(Starling.BLOCKS.register("syl_plant_" + i, Plant::new));
    for (int i = 0; i < roles.length; i++) {
      String id = "machine_" + i;
      var block =
          i == 0
              ? CORE
              : Starling.BLOCKS.register(
                  id,
                  () ->
                      new Block(
                          BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
                              .noOcclusion()
                              .lightLevel(s -> 8)));
      Starling.items.put(
          id, Starling.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties())));
    }
  }

  SylGarden() {
    super(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion().lightLevel(s -> 13));
  }

  public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
    return new Field(pos, s);
  }

  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level l, BlockState state, BlockEntityType<T> type) {
    return l.isClientSide || type != TYPE.get()
        ? null
        : (w, p, s, t) -> {
          if ((w.getGameTime() + p.asLong()) % 100 == 0)
            ((Field) t).tick(System.currentTimeMillis());
        };
  }

  public InteractionResult use(
      BlockState state, Level l, BlockPos pos, Player pl, InteractionHand h, BlockHitResult hit) {
    if (pl instanceof ServerPlayer p
        && !p.isSpectator()
        && l.getBlockEntity(pos) instanceof Field f) Syl.say(p, f.use(p, p.getItemInHand(h)));
    return InteractionResult.sidedSuccess(l.isClientSide);
  }

  public void onRemove(BlockState old, Level l, BlockPos pos, BlockState next, boolean moving) {
    if (!old.is(next.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof Field f) {
      f.clear();
      for (int i = 0; i < SylFarm.product.length; i++)
        for (int n = f.d.getInt("store" + i); n > 0; n -= 64)
          popResource(l, pos, Syl.stack(SylFarm.product[i]).copyWithCount(Math.min(64, n)));
    }
    super.onRemove(old, l, pos, next, moving);
  }

  static final class Field extends BlockEntity {
    CompoundTag d = new CompoundTag();

    Field(BlockPos pos, BlockState s) {
      super(TYPE.get(), pos, s);
    }

    public void load(CompoundTag n) {
      super.load(n);
      d = n.getCompound("garden");
    }

    protected void saveAdditional(CompoundTag n) {
      super.saveAdditional(n);
      n.put("garden", d);
    }

    boolean modules() {
      int mask = 0;
      for (var q :
          BlockPos.betweenClosed(worldPosition.offset(-2, 0, -2), worldPosition.offset(2, 2, 2))) {
        if (!level.hasChunkAt(q)) return false;
        var b = level.getBlockState(q).getBlock();
        if (b instanceof SylGarden && !q.equals(worldPosition)) return false;
        if (b == Blocks.WATER) mask |= 2;

        if (b != Blocks.AIR)
          for (int j = 1; j < roles.length; j++)
            if (b == ((BlockItem) Mill.item("machine_" + j)).getBlock()) mask |= 1 << roles[j];
      }
      for (int j = 1; j <= 5; j++) d.putBoolean("machine" + j, (mask & (1 << j)) != 0);
      return true;
    }

    List<BlockPos> soil(boolean free) {
      List<BlockPos> result = new ArrayList<>();
      int radius = 1 + d.getInt("farm");
      for (var q :
          BlockPos.betweenClosed(
              worldPosition.offset(-radius, 0, -radius), worldPosition.offset(radius, 0, radius))) {
        if (!level.hasChunkAt(q)) return List.of();
        if (!level.getBlockState(q.below()).is(Blocks.FARMLAND)) continue;
        if (free
            ? level.isEmptyBlock(q)
            : level.getBlockState(q).is(crops.get(d.getInt("crop")).get()))
          result.add(q.immutable());
      }
      return result;
    }

    void clear() {
      if (d.contains("cropTime")) for (var q : soil(false)) level.removeBlock(q, false);
    }

    String use(ServerPlayer p, ItemStack held) {
      if (!modules()) return "Laisse au moins trois blocs entre générateurs.";
      tick(System.currentTimeMillis());
      if (held.is(Mill.item("mana_crystal")) && d.getInt("farm") < 4) {
        if (d.contains("cropTime")) return "Arrête la culture avant d’agrandir.";
        held.shrink(1);
        Pets.add(d, "farm", 1);
        setChanged();
        return "Zone • " + SylFarm.area(d) + " cases";
      }
      if (held.isEmpty()) {
        for (int i = 0; i < SylFarm.product.length; i++)
          if (d.getInt("store" + i) > 0) {
            int n = Math.min(64, d.getInt("store" + i));
            Crates.deliver(
                new Economy(p, "market"), Syl.stack(SylFarm.product[i]).copyWithCount(n));
            Pets.add(d, "store" + i, -n);
            setChanged();
            return "Récolte × " + n;
          }
        if (p.isShiftKeyDown()) {
          clear();
          d.remove("cropTime");
          setChanged();
          return "Exploitation arrêtée";
        }
      }
      if (d.contains("cropTime"))
        return "Croissance • "
            + Math.max(
                0,
                (d.getLong("cropTime")
                        + SylFarm.duration(d, d.getInt("crop"))
                        - System.currentTimeMillis())
                    / 1000)
            + " s • accroupi à main vide pour arrêter.";
      int k = held.is(Items.WHEAT_SEEDS) ? 0 : -1;
      for (int i = 0; i < SylFarm.product.length; i++)
        if (held.is(Mill.item(SylFarm.product[i]))) k = i;
      if (k < 0) return "Plante une graine de blé ou une récolte de Thalwen.";
      if (k > 6 && !d.getBoolean("machine5")) return "Autel de mutation requis.";
      if (!d.getBoolean("machine1")) return "Irrigateur ou eau à deux blocs requis.";
      var cells = soil(true);
      if (cells.isEmpty()) return "Prépare des terres labourées autour du générateur.";
      held.shrink(1);
      d.putInt("crop", k);
      d.putLong("cropTime", System.currentTimeMillis());
      for (var q : cells) level.setBlockAndUpdate(q, crops.get(k).get().defaultBlockState());
      setChanged();
      return "Semis • " + cells.size() + " plants";
    }

    void tick(long now) {
      if (!d.contains("cropTime") || !modules()) return;
      int k = d.getInt("crop");
      long start = d.getLong("cropTime");
      if (!d.getBoolean("machine1") || start > now) {
        d.putLong("cropTime", now);
        setChanged();
        return;
      }
      long elapsed = Math.min(8 * 3600000, now - start), duration = SylFarm.duration(d, k);
      int cycles = (int) (elapsed / duration), stage = (int) Math.min(3, elapsed * 4 / duration);
      var cells = soil(false);
      if (cells.isEmpty()) {
        int r = 1 + d.getInt("farm");
        if (level.hasChunksAt(worldPosition.offset(-r, 0, -r), worldPosition.offset(r, 0, r))) {
          d.remove("cropTime");
          setChanged();
        }
        return;
      }
      for (var q : cells) {
        var soil = level.getBlockState(q.below());
        if (soil.getValue(FarmBlock.MOISTURE) < 7)
          level.setBlock(q.below(), soil.setValue(FarmBlock.MOISTURE, 7), 2);
        var s = level.getBlockState(q);
        if (s.getValue(AGE) != stage) level.setBlock(q, s.setValue(AGE, stage), 2);
      }
      if (cycles == 0) return;
      int limit = d.getBoolean("machine3") ? 4096 : 64;
      int stored = d.getInt("store" + k);
      int perCycle = cells.size() * (d.getBoolean("machine5") ? 2 : 1);
      limit = Math.max(limit, perCycle);
      if (stored + perCycle > limit) return;
      boolean auto = d.getBoolean("machine2");
      int done = auto ? Math.min(cycles, (limit - stored) / perCycle) : 1;
      Pets.add(d, "store" + k, done * perCycle);
      if (auto) d.putLong("cropTime", now - elapsed % duration);
      else {
        clear();
        d.remove("cropTime");
      }
      setChanged();
    }
  }
}
