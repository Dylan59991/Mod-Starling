package fr.starling;

import java.io.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** The registered structure piece, not an arbitrary controller, defines the protected site. */
@Mod.EventBusSubscriber(modid = "starling")
public final class MillSites {
  static final ResourceLocation ID = new ResourceLocation("starling", "windmill");

  record Site(BlockPos anchor, Direction front) {
    boolean containsBlock(BlockPos pos) {
      BlockPos delta = pos.subtract(anchor);
      Direction right = front.getClockWise();
      int x = delta.getX() * right.getStepX() + delta.getZ() * right.getStepZ();
      int z = delta.getX() * front.getStepX() + delta.getZ() * front.getStepZ();
      return Blueprint.solid.contains(BlockPos.asLong(10 + x, 7 + delta.getY(), 10 - z));
    }
  }

  // Read once. Empty space and blocks added by the player remain editable.
  private static final class Blueprint {
    static final Set<Long> solid = read();

    static Set<Long> read() {
      var result = new HashSet<Long>();
      try (var stream =
          MillSites.class.getResourceAsStream("/data/starling/structures/windmill.nbt")) {
        var template = NbtIo.readCompressed(stream);
        var palette = template.getList("palette", Tag.TAG_COMPOUND);
        var blocks = template.getList("blocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
          var row = blocks.getCompound(i);
          if (palette.getCompound(row.getInt("state")).getString("Name").equals("minecraft:air"))
            continue;
          var p = row.getList("pos", Tag.TAG_INT);
          result.add(BlockPos.asLong(p.getInt(0), p.getInt(1), p.getInt(2)));
        }
        return result;
      } catch (IOException ex) {
        throw new UncheckedIOException(ex);
      }
    }
  }

  static Site at(ServerLevel world, BlockPos pos) {
    if (!world.getServer().isSameThread()) return null;
    var chunk = world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
    if (chunk == null || chunk.getAllReferences().isEmpty()) return null;
    var structure = world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);
    if (structure == null || chunk.getReferencesForStructure(structure).isEmpty()) return null;
    var start = world.structureManager().getStructureAt(pos, structure);
    if (!start.isValid()) return null;
    for (var piece : start.getPieces()) {
      var box = piece.getBoundingBox();
      if (box.isInside(pos) && piece instanceof PoolElementStructurePiece pool) {
        var c = box.getCenter();
        return new Site(
            new BlockPos(c.getX(), box.minY() + 7, c.getZ()),
            pool.getRotation().rotate(Direction.NORTH));
      }
    }
    return null;
  }

  static boolean protectedAt(ServerLevel w, BlockPos p) {
    Site site = at(w, p);
    if (site == null || !site.containsBlock(p)) return false;
    // The two cleaned cobweb spaces are usable again.
    BlockPos a = site.anchor.relative(site.front);
    return !(p.equals(a.relative(site.front.getClockWise()))
            || p.equals(a.relative(site.front.getCounterClockWise())))
        || w.getBlockState(p).is(Blocks.COBWEB);
  }

  private static final ThreadLocal<BlockPos> repairTarget = new ThreadLocal<>();

  public static boolean blocked(ServerLevel w, BlockPos p) {
    return !p.equals(repairTarget.get()) && protectedAt(w, p);
  }

  static boolean patch(ServerLevel level, BlockPos pos, Block replacement) {
    repairTarget.set(pos);
    try {
      boolean changed = level.setBlockAndUpdate(pos, replacement.defaultBlockState());
      if (changed && replacement == Blocks.BARREL) MillTreasure.seed(level, pos);
      return changed;
    } finally {
      repairTarget.remove();
    }
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void mining(BlockEvent.BreakEvent e) {
    if (e.getLevel() instanceof ServerLevel w && protectedAt(w, e.getPos())) e.setCanceled(true);
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void left(PlayerInteractEvent.LeftClickBlock e) {
    if (e.getLevel() instanceof ServerLevel w && protectedAt(w, e.getPos())) {
      e.setCanceled(true);
      if (e.getEntity() instanceof ServerPlayer p) {
        p.connection.send(new ClientboundBlockUpdatePacket(w, e.getPos()));
        p.displayClientMessage(Component.literal("§6Moulin arcanique • Structure protégée"), true);
      }
    }
  }

  @SubscribeEvent
  public static void explode(ExplosionEvent.Detonate e) {
    if (e.getLevel() instanceof ServerLevel w)
      e.getAffectedBlocks().removeIf(p -> protectedAt(w, p));
  }

  @SubscribeEvent
  public static void piston(PistonEvent.Pre e) {
    if (!(e.getLevel() instanceof ServerLevel w)) return;
    var move = e.getStructureHelper();
    if (protectedAt(w, e.getFaceOffsetPos())
        || move != null
            && move.resolve()
            && (move.getToPush().stream().anyMatch(p -> protectedAt(w, p))
                || move.getToDestroy().stream().anyMatch(p -> protectedAt(w, p))))
      e.setCanceled(true);
  }

  static final Map<ServerPlayer, Site> visits = new WeakHashMap<>();
  static final Map<ServerPlayer, BlockPos> guides = new WeakHashMap<>();

  @SubscribeEvent
  public static void visit(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount % 5 != 0) return;
    var w = p.serverLevel();
    var site = at(w, p.blockPosition());
    if (site == null) {
      visits.remove(p);
    } else if (!site.equals(visits.put(p, site))) {
      p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 55, 15));
      p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("§e✦ Starling ✦")));
      p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("§6Moulin arcanique")));
    }
    var a = guides.get(p);
    if (a != null
        && (!a.closerThan(p.blockPosition(), 36)
            || !w.hasChunkAt(a)
            || !(w.getBlockEntity(a) instanceof MillEngine engine)
            || !engine.showGuide(p))) guides.remove(p);
  }

  @SubscribeEvent(priority = EventPriority.HIGH)
  public static void repair(PlayerInteractEvent.RightClickBlock e) {
    if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
    var w = p.serverLevel();
    var site = at(w, e.getPos());
    var anchor = site == null ? guides.get(p) : site.anchor;
    if (anchor != null
        && w.hasChunkAt(anchor)
        && anchor.closerThan(e.getPos(), 32)
        && w.getBlockEntity(anchor) instanceof MillEngine engine
        && engine.install(p, e.getPos(), e.getItemStack())) {
      e.setCancellationResult(InteractionResult.SUCCESS);
      e.setCanceled(true);
    }
  }
}
