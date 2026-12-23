package fr.starling;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/** The controller owns persistent state. Its shopkeeper is recreated when the site loads. */
final class Miller extends PathfinderMob {
  static final RegistryObject<EntityType<Miller>> TYPE =
      Pets.entities.register(
          "arcane_miller",
          () ->
              EntityType.Builder.of(Miller::new, MobCategory.MISC)
                  .sized(.73f, 1.98f)
                  .noSave()
                  .noSummon()
                  .fireImmune()
                  .build("starling:arcane_miller"));

  static void register(IEventBus bus) {
    bus.addListener(
        (EntityAttributeCreationEvent event) ->
            event.put(TYPE.get(), Mob.createMobAttributes().build()));
    Starling.items.put(
        "exchange_coin",
        Starling.ITEMS.register(
            "exchange_coin", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON))));
  }

  private BlockPos home;
  private Vec3 anchor;

  Miller(EntityType<? extends Miller> type, Level world) {
    super(type, world);
    setNoAi(true);
    setNoGravity(true);
    setPersistenceRequired();
  }

  // Remain a clickable mob, but never let collisions, knockback or pistons move the stand.
  @Override
  public void move(MoverType cause, Vec3 displacement) {}

  @Override
  public void push(double x, double y, double z) {}

  @Override
  public void setDeltaMovement(Vec3 velocity) {
    super.setDeltaMovement(Vec3.ZERO);
  }

  @Override
  public boolean isPushable() {
    return false;
  }

  public boolean isPushedByFluid() {
    return false;
  }

  public boolean hurt(DamageSource source, float amount) {
    return false;
  }

  public boolean canBeLeashed(Player p) {
    return false;
  }

  public boolean canChangeDimensions() {
    return false;
  }

  @Override
  protected boolean canRide(Entity e) {
    return false;
  }

  static long seed(MillEngine engine) {
    var w = (ServerLevel) engine.getLevel();
    return w.getSeed() ^ Mth.getSeed(engine.getBlockPos()) ^ w.dimension().location().hashCode();
  }

  static void attend(MillEngine engine) {
    var world = (ServerLevel) engine.getLevel();
    var pos = engine.getBlockPos();
    if (!world.hasNearbyAlivePlayer(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 40)) return;
    var site = MillSites.at(world, pos);
    if (site == null) site = new MillSites.Site(pos, engine.getBlockState().getValue(Mill.FACING));
    if (!site.anchor().equals(pos)) return;
    if (!world
        .getEntitiesOfClass(Miller.class, new AABB(pos).inflate(5), m -> pos.equals(m.home))
        .isEmpty()) return;
    var side = site.front().getClockWise();
    // By the barrel first, then the opposite corner and the two rear corners.
    var spots =
        List.of(
            pos.relative(site.front(), 2).relative(side.getOpposite(), 3),
            pos.relative(site.front(), 2).relative(side, 3),
            pos.relative(site.front().getOpposite(), 2).relative(side.getOpposite(), 3),
            pos.relative(site.front().getOpposite(), 2).relative(side, 3),
            pos.relative(site.front()),
            pos.relative(side),
            pos.relative(side.getOpposite()),
            pos.relative(site.front().getOpposite()));
    for (int i = 0; i < spots.size(); i++) {
      int index = (Math.max(0, engine.ledger.station - 1) + i) % spots.size();
      var spot = spots.get(index);
      if (!world.hasChunkAt(spot)
          || !world.getBlockState(spot).getCollisionShape(world, spot).isEmpty()
          || !world.getBlockState(spot.above()).getCollisionShape(world, spot.above()).isEmpty())
        continue;
      var npc = TYPE.get().create(world);
      npc.home = pos;
      npc.moveTo(spot.getX() + .5, spot.getY(), spot.getZ() + .5, site.front().toYRot(), 0);
      npc.anchor = npc.position();
      if (world.addFreshEntity(npc) && engine.ledger.station != index + 1) {
        engine.ledger.station = index + 1;
        engine.setChanged();
      }
      return;
    }
  }

  @Override
  public void tick() {
    if (anchor != null && !anchor.equals(position())) setPos(anchor);
    super.tick();
    if (!level().isClientSide && tickCount % 5 == 0) {
      if (home == null
          || !level().hasChunkAt(home)
          || !(level().getBlockEntity(home) instanceof MillEngine)
          || !home.closerToCenterThan(position(), 5)) {
        discard();
        return;
      }
      var player = level().getNearestPlayer(this, 7);
      if (player != null) {
        double dx = player.getX() - getX(), dz = player.getZ() - getZ();
        setYRot((float) (Mth.atan2(dz, dx) * 180 / Math.PI) - 90);
        setYHeadRot(getYRot());
      }
    }
  }

  MillEngine nearby(ServerPlayer p) {
    if (!isAlive()
        || home == null
        || p.level() != level()
        || !p.isAlive()
        || p.isSpectator()
        || p.distanceToSqr(this) > 36
        || !level().hasChunkAt(home)
        || !(level().getBlockEntity(home) instanceof MillEngine engine)
        || !engine.stillValid(p)) return null;
    return engine;
  }

  @Override
  public InteractionResult mobInteract(Player player, InteractionHand hand) {
    if (player instanceof ServerPlayer p) {
      var engine = nearby(p);
      if (engine == null) return InteractionResult.FAIL;
      engine.ledger.start(seed(engine), p);
      engine.setChanged();
      show(p, engine, 0, "");
    }
    return InteractionResult.sidedSuccess(level().isClientSide);
  }

  static void handle(ServerPlayer p, Network.Session session, Network.Request r) {
    if (Network.sessions.get(p) != session
        || session.token() != r.session()
        || !(p.serverLevel().getEntity(session.actor()) instanceof Miller npc)) return;
    var engine = npc.nearby(p);
    if (engine == null) {
      Network.sessions.remove(p);
      return;
    }
    var book = engine.ledger;
    book.start(seed(engine), p);
    int id = r.id();
    String msg;
    if (r.op().equals("quest") && id >= 0 && id < 5 && r.qty() == book.current(id).id())
      msg = book.claim(p, id);
    else if (r.op().equals("buy") && id >= 0 && id < book.shop().size()) msg = book.buy(p, id);
    else if (r.op().equals("repair") && (id == 7 || id == 8))
      msg = engine.act(p, id) ? "Entretien effectué." : "Vérifie l’état et le matériel.";
    else if (r.op().equals("upgrade") && id == engine.tier)
      msg = engine.act(p, 6) ? "Niveau amélioré !" : "Vérifie le coût et le premier broyage.";
    else if (r.op().equals("control")) {
      Network.sessions.remove(p);
      p.openMenu(engine);
      return;
    } else return;
    engine.setChanged();
    npc.show(p, engine, r.session(), msg);
  }

  void show(ServerPlayer p, MillEngine engine, long previous, String msg) {
    var data = new CompoundTag();
    long token = UUID.randomUUID().getLeastSignificantBits();
    Network.sessions.put(p, new Network.Session("miller", token, getId()));
    data.putBoolean("miller", true);
    data.putLong("previous", previous);
    data.putLong("session", token);
    data.putInt("actor", getId());
    data.putString("message", msg);
    var book = engine.ledger;
    data.putInt("reputation", book.reputation());
    data.putInt("coins", MillerLedger.count(p, MillerLedger.coin(1)));
    data.putInt("tier", engine.tier);
    data.putInt("stage", engine.stage);
    data.putInt("health", engine.health());
    data.putInt("total", engine.total);
    data.putInt("oil", engine.oil);
    for (int lane = 0; lane < 5; lane++) {
      var q = book.current(lane);
      CompoundTag row = new CompoundTag();
      row.putInt("id", q.id());
      row.putInt("done", book.progress(p, q));
      row.putInt("stock", MillerLedger.count(p, q.delivery()));
      Economy.list(data, "quests").add(row);
    }
    for (var deal : book.shop()) {
      var row = new CompoundTag();
      row.put("item", Economy.stack(deal.item()));
      row.putInt("price", deal.price());
      Economy.list(data, "deals").add(row);
    }
    Network.view(p, data);
  }
}
