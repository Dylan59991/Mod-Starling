package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.saveddata.SavedData;
import java.time.Instant;
import java.util.*;
import static fr.dylan59991.starling.Catalog.*;

/** A single authoritative ledger per world, independent of dimension and player respawns. */
final class PassData extends SavedData {
    private final CompoundTag root;
    private PassData(CompoundTag root) { this.root = root; }

    @Override public CompoundTag save(CompoundTag out) { return out.merge(root); }

    static State state(ServerPlayer player) {
        PassData data = player.server.overworld().getDataStorage().computeIfAbsent(PassData::new,
                () -> new PassData(new CompoundTag()), "starling_pass");
        return data.current(player, Instant.now().getEpochSecond());
    }

    private State current(ServerPlayer player, long now) {
        if (!root.contains("start")) {
            root.putLong("start", now / DAY);
            root.put("players", new CompoundTag());
        }
        long day = Math.max(0, now / DAY - root.getLong("start"));
        int season = (int)(day / SEASON_DAYS) + 1;
        if (root.getInt("season") != season) {
            root.putInt("season", season);
            root.putInt("community", 0);
        }
        CompoundTag players = root.getCompound("players");
        String uuid = player.getStringUUID();
        CompoundTag tag = players.getCompound(uuid);
        if (tag.getInt("season") != season) {
            var next = new CompoundTag();
            next.putInt("season", season);
            next.putInt("gems", tag.getInt("gems"));
            next.putInt("coins", tag.getInt("coins"));
            String history = tag.getString("history");
            if (tag.contains("season")) history = "Saison " + tag.getInt("season") + "   •   Niveau "
                    + level(tag.getInt("xp")) + "   •   " + tag.getInt("completed") + " missions\n" + history;
            next.putString("history", history.lines().limit(12).reduce("", (a,b) -> a + b + "\n"));
            tag = next;
            players.put(uuid, tag);
        }
        tag.putString("name", player.getGameProfile().getName());
        int date = (int)(day % SEASON_DAYS);
        tag.putInt("days", SEASON_DAYS - date);
        tag.putLong("reset", (now / DAY + 1) * DAY);
        for (int group = 0; group < 4; group++) {
            int period = group == 0 ? date : group == 1 ? date / 7 : 0;
            if (tag.getInt("period" + group) != period + 1) {
                tag.putInt("period" + group, period + 1);
                int offset = ((season - 1) * 38 + period) % SETS;
                tag.putInt("start" + group, offset);
                tag.putInt("sets" + group, 0);
                resetGroup(tag, group);
            }
        }
        if (tag.getInt("date") != date + 1) {
            tag.putInt("date", date + 1);
            tag.putInt("event", 0);
            tag.putBoolean("eventDone", false);
        }
        setDirty();
        return new State(this, tag);
    }

    private static void resetGroup(CompoundTag tag, int g) {
        int start = (tag.getInt("start" + g) + tag.getInt("sets" + g)) % SETS;
        tag.putInt("base" + g, (g * SETS + start) * 3);
        for (int i = g * 3; i < g * 3 + 3; i++) {
            tag.putInt("n" + i, 0);
            tag.putBoolean("done" + i, false);
        }
    }

    static Mission mission(CompoundTag t, int slot) {
        return MISSIONS.get(t.getInt("base" + slot / 3) + slot % 3);
    }

    static boolean available(CompoundTag t, int id) {
        return id >= 0 && id < 200 && id % 100 < level(t.getInt("xp"))
                && (id < 100 || t.getBoolean("buy0")) && !t.getBoolean("taken" + id);
    }

    record State(PassData data, CompoundTag tag) {
        CompoundTag snapshot() {
            var copy = tag.copy();
            copy.putInt("community", data.root.getInt("community"));
            copy.putLong("now", Instant.now().getEpochSecond());
            var players = data.root.getCompound("players");
            var leaders = players.getAllKeys().stream().map(players::getCompound)
                    .filter(t -> t.getInt("season") == tag.getInt("season"))
                    .sorted(Comparator.comparingInt((CompoundTag t) -> t.getInt("xp")).reversed()
                            .thenComparing(t -> t.getString("name")))
                    .limit(30).map(t -> t.getString("name") + "     •     Niveau " + level(t.getInt("xp"))
                            + "     •     " + t.getInt("xp") + " XP").toList();
            copy.putString("rank", String.join("\n", leaders));
            return copy;
        }

        void progress(Goal goal, int amount) {
            for (int i = 0; i < 12; i++) {
                Mission m = mission(tag, i);
                if (m.goal() == goal) tag.putInt("n" + i, Math.min(m.target(), tag.getInt("n" + i) + amount));
            }
            if (goal == Goal.MONSTER) {
                tag.putInt("kills", Math.min(250, tag.getInt("kills") + amount));
                tag.putInt("event", Math.min(20, tag.getInt("event") + amount));
                var world = data.root;
                world.putInt("community", Math.min(5000, world.getInt("community") + amount));
            }
        }

        private void earn(int xp, int gems) {
            tag.putInt("xp", Math.min(MAX_XP, tag.getInt("xp") + xp));
            tag.putInt("gems", tag.getInt("gems") + gems);
        }

        private boolean claim(ServerPlayer p, int id) {
            if (!available(tag, id)) return false;
            tag.putBoolean("taken" + id, true);
            Rewards.deliver(p, this, prize(id));
            return true;
        }

        private String buy(ServerPlayer player, int id) {
            if (id == 6) {
                if (tag.getInt("coins") < 100) return "Il faut 100 pièces";
                tag.putInt("coins", tag.getInt("coins") - 100);
                earn(0, 10);
            } else if (id == 7) {
                var inv = player.getInventory();
                if (inv.countItem(Items.EMERALD) < 1) return "Il faut une émeraude";
                inv.clearOrCountMatchingItems(s -> s.is(Items.EMERALD), 1, player.inventoryMenu.getCraftSlots());
                earn(0, 10);
            } else {
                if (id < 0 || id >= COSTS.length || tag.getBoolean("buy" + id)) return "Déjà activé";
                if (tag.getInt("gems") < COSTS[id]) return "Cristaux insuffisants";
                tag.putInt("gems", tag.getInt("gems") - COSTS[id]);
                if (id < 3) tag.putBoolean("buy" + id, true);
                else Rewards.deliver(player, this, new Prize(OFFERS[id], 1));
            }
            return "Achat effectué";
        }

        String act(ServerPlayer p, String action, int id) {
            switch (action) {
                case "refresh": return "";
                case "buy": return buy(p, id);
                case "reward":
                    return claim(p, id) ? prize(id).title() : "Indisponible";
                case "all":
                    int count = 0;
                    for (int i = 0; i < 200; i++) if (claim(p, i)) count++;
                    return count + " récompense(s) récupérée(s)";
                case "mission":
                    if (id < 0 || id >= MISSIONS.size()) break;
                    int slot = id / (3 * SETS) * 3 + id % 3;
                    Mission m = mission(tag, slot);
                    if (m.id() != id || tag.getBoolean("done" + slot) || tag.getInt("n" + slot) < m.target()) break;
                    tag.putBoolean("done" + slot, true);
                    tag.putInt("completed", tag.getInt("completed") + 1);
                    int xp = missionXp(tag, m);
                    earn(xp, 5);
                    return "+" + xp + " XP et 5 cristaux";
                case "bonus":
                    if (id < 0 || id >= 4 || tag.getInt("sets" + id) >= SETS) break;
                    for (int i = 3 * id; i < 3 * id + 3; i++) if (!tag.getBoolean("done" + i)) return "Validez les 3 missions";
                    earn(500, 10);
                    Rewards.deliver(p, this, new Prize(12, 1));
                    int sets = tag.getInt("sets" + id) + 1;
                    tag.putInt("sets" + id, sets);
                    if (sets < SETS) resetGroup(tag, id);
                    return "Bonus reçu • +500 XP, 10 cristaux et une bourse";
                case "challenge":
                    if (id < 0 || id >= TARGETS.length || tag.getBoolean("challenge" + id)) break;
                    var source = id == 3 ? data.root : tag;
                    if (source.getInt(KEYS[id]) < TARGETS[id]) break;
                    tag.putBoolean("challenge" + id, true);
                    earn(BONUSES[id], 30);
                    if (id == 3) Rewards.deliver(p, this, new Prize(0, 1));
                    return "Défi validé • +" + BONUSES[id] + " XP et 30 cristaux";
                case "event":
                    if (tag.getBoolean("eventDone") || tag.getInt("event") < 20) break;
                    tag.putBoolean("eventDone", true);
                    earn(500, 25);
                    return "+500 XP et 25 cristaux";
            }
            return "Objectif incomplet ou déjà récupéré";
        }
    }

    static final String[] KEYS = {"kills", "completed", "completed", "community"};
    static final int[] TARGETS = {250, 50, 25, 5000};
    static final int[] BONUSES = {2500, 5000, 3250, 1000};

    static int missionXp(CompoundTag tag, Mission m) {
        int bonus = (tag.getBoolean("buy1") ? 20 : 0)
                + (tag.getBoolean("buy2") && m.goal() == Goal.WALK ? 10 : 0);
        return m.xp() * (100 + bonus) / 100;
    }
}
