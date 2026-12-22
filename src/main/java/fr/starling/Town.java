package fr.starling;

import static fr.starling.VillageData.*;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** One independent saved simulation per town hall. All time is loaded game time. */
final class Town extends BlockEntity {
  int[] ranks = new int[30],
      stock = new int[10],
      contracts = new int[15],
      supply = new int[15],
      skills = new int[15];
  int stage,
      xp,
      coins,
      settlers,
      guards,
      mana,
      health = 90,
      prisoners,
      tech,
      clock,
      flour,
      pace,
      defeated,
      expedition,
      treaty;
  int job = -1, cursor, research = -1, seconds;
  String obstruction = "";
  List<VillagePlan.Change> plan;
  int caravan;
  boolean dimensional, bakeryPaused;
  UUID boss;
  static final Map<ServerPlayer, Town> visitors = new WeakHashMap<>();

  Town(BlockPos p, BlockState b) {
    super(TownHall.TYPE.get(), p, b);
    Arrays.fill(supply, 4);
    Arrays.fill(skills, 1);
  }

  BlockPos offset(BlockPos p, int x, int y, int z) {
    var front = getBlockState().getValue(TownHall.FACING);
    return p.relative(front.getCounterClockWise(), x).relative(front, z).above(y);
  }

  BlockPos plot(int id) {
    int slot =
        switch (id) {
          case 0 -> 14;
          case 14 -> 0;
          case 10 -> 15;
          case 15 -> 10;
          default -> id;
        };
    return offset(worldPosition, 10 * (slot % 6 - 2), 0, 10 * (slot / 6 - 2));
  }

  boolean known(int i) {
    return (tech & (1 << i)) != 0;
  }

  boolean active(int i) {
    return i < 2 || ranks[PEOPLE[i].post()] > 0;
  }

  boolean working(int i) {
    return active(i) && (i < 2 || level.isDay() || i == 6);
  }

  int people() {
    int n = 0;
    if (stage > 0) for (int i = 0; i < 15; i++) if (active(i)) n++;
    return n + settlers + guards;
  }

  int capacity() {
    return Math.min(CAP[stage], 2 + ranks[1] * 60);
  }

  int storage() {
    return 128 + 512 * ranks[9];
  }

  int maxMana() {
    return 400 + 100 * ranks[18] + 100 * ranks[29] + (known(22) ? 500 : 0);
  }

  static int percent(int n) {
    return Math.min(100, Math.max(0, n));
  }

  int[] mood() {
    int n = Math.max(1, people());
    return new int[] {
      percent((stock[2] + stock[4] * 4) * 20 / n),
      percent(ranks[1] * 6000 / n),
      percent(
          15
              + ranks[15] * 10
              + ranks[14] * 4
              + guards * (known(8) ? 8 : 4)
              + (known(6) ? 12 : 0)
              + (known(9) ? 10 : 0)),
      percent(20 + 12 * ranks[11] + 5 * ranks[12] + 6 * ranks[20]),
      percent(health + 3 * ranks[23]),
      percent(coins / 50 + 8 * ranks[12] + 6 * ranks[13])
    };
  }

  int happiness() {
    return Arrays.stream(mood()).sum() / 6;
  }

  static int productivity(int m) {
    return m <= 40 ? 50 : m <= 60 ? 75 : m <= 80 ? 100 : m < 100 ? 115 : 125;
  }

  int cost(int id) {
    return (ranks[id] + 1) * 8;
  }

  int populationReserved() {
    int n = people();
    for (int i = 2; i < 15; i++) if (!active(i) && OPEN[PEOPLE[i].post()] <= stage + 1) n++;
    return n;
  }

  int nextFree() {
    for (int i = 1; i < 30; i++) if (OPEN[i] <= stage + 1 && ranks[i] == 0) return i;
    return -1;
  }

  String build(int id, boolean grant) {
    if (job >= 0) return "Un chantier est déjà en cours.";
    if (OPEN[id] > stage + 1 || ranks[id] >= 5 || ranks[id] >= stage + 1)
      return "Rang indisponible à ce niveau.";
    int price = cost(id);
    if (!grant && (stock[0] < price || stock[1] < price))
      return "Dépose " + price + " planches et " + price + " pierres.";
    var work = VillagePlan.changes(this, id);
    for (var c : work) {
      var issue = c.blocked(this, false);
      if (!issue.isEmpty()) return obstruction = issue + " • " + c.pos().toShortString();
    }
    if (!grant) {
      stock[0] -= price;
      stock[1] -= price;
    }
    job = id;
    cursor = 0;
    plan = work;
    obstruction = "";
    return "Thoren commence les travaux.";
  }

  void advance() {
    if (plan == null) plan = VillagePlan.changes(this, job);
    var w = (ServerLevel) level;
    for (int n = 0; n < 3 + ranks[0] && cursor < plan.size(); n++) {
      var c = plan.get(cursor);
      String issue = c.blocked(this, true);
      if (!issue.isEmpty()) {
        obstruction = issue + " • " + c.pos().toShortString();
        return;
      }
      obstruction = "";
      if (!w.getBlockState(c.pos()).equals(c.after())) {
        if (!w.setBlock(c.pos(), c.after(), 2)) {
          obstruction = "Pose impossible • " + c.pos().toShortString();
          return;
        }
        if (n == 0)
          w.sendParticles(
              ParticleTypes.HAPPY_VILLAGER,
              c.pos().getX() + .5,
              c.pos().getY() + 1,
              c.pos().getZ() + .5,
              2,
              .2,
              .1,
              .2,
              0);
      }
      cursor++;
      setChanged();
    }
    if (cursor == plan.size()) {
      ranks[job]++;
      xp += job == 0 && ranks[0] == 1 ? 500 : 100 * (stage + 1) * ranks[job];
      skills[1] = Math.min(100, skills[1] + 1);
      job = -1;
      cursor = 0;
      plan = null;
      setChanged();
    }
  }

  String millStatus() {
    if (ranks[2] == 0) return "Débloqué au niveau 3";
    if (!working(2)) return "Elwyn se repose";
    if (stock[2] == 0) return "Blé manquant";
    if (ranks[2] >= 4 && mana < 2) return "Mana insuffisant";
    if (stock[3] >= storage()) return "Réserve pleine";
    return "Mouture en cours";
  }

  String evolve() {
    if (stage >= 9) return "Le royaume est légendaire.";
    if (job >= 0 || nextFree() != -1 || ranks[0] == 0) return "Termine les travaux du village.";
    if (xp < XP[stage + 1] || coins < COST[stage + 1])
      return "Il manque des pièces ou de l’expérience.";
    coins -= COST[++stage];
    return "Bienvenue • " + STAGES[stage];
  }

  int researchCost(int i) {
    return 6 + 6 * ((i % 6) / 2);
  }

  int duration(int i) {
    return Math.max(10, (60 + 30 * (i % 6 / 2)) / (1 + ranks[19]) / (known(21) ? 2 : 1));
  }

  String study(int i) {
    int who = EXPERT[i / 6], cost = researchCost(i);
    if (research != -1 || known(i)) return "Recherche occupée ou déjà terminée.";
    if (i % 6 >= 2 && !known(i - 2)) return "Termine la recherche juste au-dessus.";
    if (!working(who)) return PEOPLE[who].name() + " doit être au travail.";
    if (stock[1] < cost || coins < cost * 20 || mana < (i >= 18 ? cost : 0))
      return "Ressources, pièces ou mana insuffisants.";
    stock[1] -= cost;
    coins -= cost * 20;
    if (i >= 18) mana -= cost;
    research = i;
    seconds = duration(i);
    return "Recherche lancée avec " + PEOPLE[who].name() + ".";
  }

  void add(int i, int q) {
    stock[i] = Math.min(storage(), stock[i] + q);
  }

  void produce() {
    int rate = productivity(happiness());
    int mill = ranks[2];
    if (mill > 0 && working(2) && stock[2] > 0 && (mill < 4 || mana >= 2) && stock[3] < storage()) {
      flour += (8 << mill) * rate;
      if (flour >= 360000) {
        flour -= 360000;
        stock[2]--;
        add(3, 1);
        if (mill >= 4) mana -= 2;
        if (mill == 5 && ((ServerLevel) level).random.nextInt(8) == 0) add(9, 1);
      }
    }
    pace += rate;
    if (pace < 3000) return;
    pace -= 3000;
    add(0, ranks[5] * (known(5) ? 4 : 2));
    add(1, ranks[6] * (known(5) ? 4 : 2));
    add(6, ranks[10] + (known(0) ? 2 : 0));
    if (working(11)) add(2, (4 * ranks[4] + (known(1) ? 3 : 0)) * (known(4) ? 2 : 1));
    if (working(10)) add(5, ranks[7]);
    if (working(5)) add(7, ranks[27] + (known(3) ? 2 : 0));
    if (known(2)) add(4, 2);
    int bread = bakeryPaused ? 0 : Math.min(ranks[3], Math.min(storage() - stock[4], stock[3] / 2));
    stock[3] -= bread * 2;
    add(4, bread);
    mana = Math.min(maxMana(), mana + 5 * ranks[18] * (known(19) ? 2 : 1) + 20 * ranks[29]);
    add(8, ranks[29] + (stage >= 8 ? 1 : 0));
    if (ranks[12] > 0)
      coins =
          Math.min(
              100000000,
              coins
                  + 10 * ranks[12]
                  + treaty * 25
                  + (known(16) ? people() : 0)
                  + (known(14) ? Math.min(100, coins / 100) : 0));
    if (known(17)) add(8, 1);
  }

  void upkeep() {
    int need = (people() + 9) / 10, bread = Math.min(stock[4], (need + 3) / 4);
    stock[4] -= bread;
    need = Math.max(0, need - bread * 4);
    boolean fed = stock[2] >= need;
    stock[2] = Math.max(0, stock[2] - need);
    health = percent(health + (fed ? 2 : -5) + ranks[23]);
    if (happiness() <= 20 && settlers > 0 && level.random.nextBoolean()) settlers--;
    for (int i = 0; i < 15; i++)
      if (working(i) && supply[i] < 4 + ranks[PEOPLE[i].post()]) supply[i]++;
  }

  void advanceResearch() {
    if (research >= 0 && working(EXPERT[research / 6]) && --seconds <= 0) {
      tech |= 1 << research;
      research = -1;
      xp += 500;
    }
  }

  void tick() {
    if (job >= 0 && level.getGameTime() % 4 == 0) advance();
    if (level.getGameTime() % 20 != 0) return;
    clock++;
    if (clock % 3 == 0 && ranks[0] == 0)
      ((ServerLevel) level)
          .sendParticles(
              ParticleTypes.END_ROD,
              worldPosition.getX() + .5,
              worldPosition.getY() + 1.3,
              worldPosition.getZ() + .5,
              6,
              .24,
              .3,
              .24,
              .02);
    if (job < 0 && stage > 0 && nextFree() >= 0 && (obstruction.isEmpty() || clock % 5 == 0))
      build(nextFree(), true);
    if (clock % 2 == 0) Townsfolk.attend(this);
    advanceResearch();
    if (stage > 0) {
      produce();
      if (clock % 120 == 0) upkeep();
      if (expedition > 0 && --expedition == 0) {
        coins += ((dimensional ? 8000 : 1000) * ranks[22]) * (known(15) ? 2 : 1);
        xp += dimensional ? 4000 : 1000;
        add(8, dimensional ? 32 : 4);
      }
      if (clock % 10 == 0) {
        VillageBattle.patrol(this);
        VillageLife.tick(this);
      }
    }
    setChanged();
  }

  int[] read(CompoundTag n, String key, int[] fallback) {
    int[] a = n.getIntArray(key);
    return a.length == fallback.length ? a : fallback;
  }

  @Override
  public void load(CompoundTag n) {
    super.load(n);
    if (!n.contains("Village")) return;
    bakeryPaused = n.getBoolean("BakeryPaused");
    caravan = n.getInt("Caravan");
    dimensional = n.getBoolean("Dimensional");
    ranks = read(n, "Ranks", ranks);
    stock = read(n, "Stock", stock);
    contracts = read(n, "Contracts", contracts);
    skills = read(n, "Skills", skills);
    supply = read(n, "Supply", supply);
    stage = n.getInt("Village");
    xp = n.getInt("XP");
    coins = n.getInt("Coins");
    settlers = n.getInt("Settlers");
    guards = n.getInt("Guards");
    mana = n.getInt("Mana");
    health = n.getInt("Health");
    prisoners = n.getInt("Prisoners");
    tech = n.getInt("Tech");
    clock = n.getInt("Clock");
    flour = n.getInt("Flour");
    pace = n.getInt("Pace");
    defeated = n.getInt("Wins");
    expedition = n.getInt("Expedition");
    treaty = n.getInt("Treaty");
    job = n.getInt("Job");
    cursor = n.getInt("Cursor");
    research = n.getInt("Study");
    seconds = n.getInt("Seconds");
    plan = null;
    boss = n.hasUUID("Boss") ? n.getUUID("Boss") : null;
  }

  @Override
  protected void saveAdditional(CompoundTag n) {
    super.saveAdditional(n);
    n.putBoolean("BakeryPaused", bakeryPaused);
    n.putInt("Caravan", caravan);
    n.putBoolean("Dimensional", dimensional);
    n.putIntArray("Ranks", ranks);
    n.putIntArray("Stock", stock);
    n.putIntArray("Contracts", contracts);
    n.putIntArray("Skills", skills);
    n.putIntArray("Supply", supply);
    n.putInt("Village", stage);
    n.putInt("XP", xp);
    n.putInt("Coins", coins);
    n.putInt("Settlers", settlers);
    n.putInt("Guards", guards);
    n.putInt("Mana", mana);
    n.putInt("Health", health);
    n.putInt("Prisoners", prisoners);
    n.putInt("Tech", tech);
    n.putInt("Clock", clock);
    n.putInt("Flour", flour);
    n.putInt("Pace", pace);
    n.putInt("Wins", defeated);
    n.putInt("Expedition", expedition);
    n.putInt("Treaty", treaty);
    n.putInt("Job", job);
    n.putInt("Cursor", cursor);
    n.putInt("Study", research);
    n.putInt("Seconds", seconds);
    if (boss != null) n.putUUID("Boss", boss);
  }

  void open(ServerPlayer p, Townsfolk actor, long previous, String message) {
    visitors.put(p, this);
    var s =
        new Network.Session(
            "village",
            UUID.randomUUID().getLeastSignificantBits(),
            actor == null ? -1 : actor.getId());
    Network.sessions.put(p, s);
    var n = new CompoundTag();
    saveAdditional(n);
    n.putLong("session", s.token());
    n.putLong("previous", previous);
    n.putBoolean("village", true);
    n.putInt("Actor", actor == null ? -1 : actor.role());
    n.putLong("Origin", (actor == null ? worldPosition : actor.blockPosition()).asLong());
    n.putString("MillStatus", millStatus());
    n.putString("Message", message);
    n.putString("Blocked", obstruction);
    n.putInt("Steps", plan == null ? 0 : plan.size());
    n.putInt("MaxMana", maxMana());
    n.putInt("Capacity", capacity());
    n.putInt("Population", people());
    n.putInt("Storage", storage());
    n.putInt("Happiness", happiness());
    n.putIntArray("Mood", mood());
    n.putBoolean("Day", level.isDay());
    n.putLong("Wallet", new Economy(p, "market").user.getLong("money"));
    Network.view(p, n);
  }

  static void handle(ServerPlayer p, Network.Session s, Network.Request r) {
    var t = visitors.get(p);
    if (!s.equals(Network.sessions.get(p))
        || s.token() != r.session()
        || t == null
        || t.isRemoved()
        || p.level() != t.level
        || !t.level.hasChunkAt(t.worldPosition)) return;
    var actor = p.level().getEntity(s.actor()) instanceof Townsfolk npc ? npc : null;
    if (s.actor() < 0
        ? !t.worldPosition.closerToCenterThan(p.position(), 7)
        : actor == null
            || !actor.isAlive()
            || !t.worldPosition.equals(actor.home)
            || actor.distanceToSqr(p) > 49) return;
    String result = VillageActions.apply(t, p, r);
    if (!r.op().equals("refresh")) t.setChanged();
    t.open(p, actor, s.token(), result);
  }
}
