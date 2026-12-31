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
    final CompoundTag root;
    PassData(CompoundTag root) { this.root = root; }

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
        int duration=Math.max(SEASON_DAYS,root.getInt("duration"));
        int season=Math.max(1,root.getInt("initialSeason"));
        if(day>=duration) {
            day-=duration;
            season+=1+(int)(day/SEASON_DAYS);
            day%=SEASON_DAYS;
            duration=SEASON_DAYS;
            root.putLong("start",now/DAY-day);
            root.putInt("initialSeason",season);
            root.putInt("duration",duration);
        }
        if (root.getInt("season") != season) {
            root.putInt("season", season);
            root.putInt("community", 0);
        }
        CompoundTag players = root.getCompound("players");
        String uuid = player.getStringUUID();
        CompoundTag tag = players.getCompound(uuid);
        if(tag.contains("season") && !tag.getBoolean("zeroBased")) {
            tag.putInt("xp",tag.getInt("xp")+1000);
            tag.putBoolean("zeroBased",true);
        }
        if (tag.getInt("season") != season) {
            var next = new CompoundTag();
            next.putInt("season", season);
            next.putBoolean("zeroBased",true);
            next.putInt("gems", tag.getInt("gems"));
            next.putInt("coins", tag.getInt("coins"));
            Club.migrate(tag,next);
            next.putString("purchases",tag.getString("purchases"));
            next.putIntArray("basket",tag.getIntArray("basket"));
            if(tag.contains("marketStars"))next.put("marketStars",tag.getCompound("marketStars"));
            next.putInt("basketRev",tag.getInt("basketRev"));
            if(tag.contains("crates")) next.put("crates",tag.getCompound("crates"));
            if (tag.contains("pets")) next.put("pets",tag.getCompound("pets"));
            String history = tag.getString("history");
            if (tag.contains("season")) history = "Saison " + tag.getInt("season") + "   •   Niveau "
                    + level(tag.getInt("xp")) + "   •   " + tag.getInt("completed") + " missions\n" + history;
            next.putString("history", history.lines().limit(12).reduce("", (a,b) -> a + b + "\n"));
            tag = next;
            players.put(uuid, tag);
        }
        tag.putString("name", player.getGameProfile().getName());
        int date = (int)day;
        tag.putInt("days", duration - date);
        tag.putLong("reset", (now / DAY + 1) * DAY);
        for (int group = 0; group < 4; group++) {
            int period = group == 0 ? date : group == 1 ? date / 7 : 0;
            if (tag.getInt("period" + group) != period + 1) {
                tag.putInt("period" + group, period + 1);
                int offset = Math.floorMod((season - 1) * 38 + period,Seasons.limit(group));
                tag.putInt("spring"+group,-1);
                tag.putInt("migration"+group,-1);
                tag.putInt("start" + group, offset);
                tag.putInt("sets" + group, 0);
                resetGroup(tag, group);
            } else migrateGroup(tag,group);
        }
        if (tag.getInt("date") != date + 1) {
            tag.putInt("date", date + 1);
            tag.putInt("event", 0);
            tag.putBoolean("eventDone", false);
        }
        setDirty();
        return new State(this, tag);
    }

    static void migrateGroup(CompoundTag tag,int g) {
        if(!tag.contains("spring"+g)) {
            int old=tag.getInt("sets"+g);
            tag.putInt("spring"+g,old);
            if(old==SETS) resetGroup(tag,g);
        }
        if(tag.contains("migration"+g)) return;
        int completed=tag.getInt("sets"+g);
        tag.putInt("migration"+g,completed);
        // Old saves at the previous cap have already received their last bonus.
        if(completed==BASE_SETS) resetGroup(tag,g);
    }

    static void resetGroup(CompoundTag tag, int g) {
        int start=tag.getInt("start"+g), completed=tag.getInt("sets"+g);
        int spring=tag.getInt("spring"+g);
        int sequence=spring<0?(start+completed)%Seasons.limit(g):completed-spring;
        int added=Math.min(Seasons.limit(g)-SETS,(sequence+1)/4);
        int oldIndex=(spring<0?0:spring)+sequence-added;
        boolean fresh=oldIndex>=SETS || sequence%4==2 && added<Seasons.limit(g)-SETS;
        int first=fresh?1800+3*(g*42+(oldIndex>=SETS?(spring<0?sequence:completed)-SETS:added))
            :base(g,(spring<0?oldIndex:start+oldIndex)%SETS);
        // Keep the current trio on upgrade, interleave the next new sets, then
        // finish any remaining additions without replaying an old set.
        int checkpoint=tag.getInt("migration"+g);
        if(!fresh && checkpoint>=0) {
            completed=oldIndex;
            int elapsed=completed-checkpoint, inserted=(elapsed+4)/6;
            int old=completed-inserted;
            if(old>=BASE_SETS || elapsed%6==1) {
                int extra=old>=BASE_SETS?completed-BASE_SETS:inserted;
                first=base(g,extra*6+1);
            } else first=(g*BASE_SETS+(start+old)%BASE_SETS)*3;
        }
        tag.putInt("base"+g,first);
        for (int i = g * 3; i < g * 3 + 3; i++) {
            tag.putInt("n" + i, 0);
            tag.putBoolean("done" + i, false);
        }
    }

    static Mission mission(CompoundTag t, int slot) {
        int id=t.getInt("base" + slot / 3) + slot % 3;
        // 500 objectives leave two slots in the last trio. Invite a daily goal from another group.
        return MISSIONS.get(id==2300?1802:id);
    }

    static void advance(CompoundTag t,String key,int amount) {
        if(amount<=0) return;
        for(int slot=0;slot<12;slot++) {
            Mission m=mission(t,slot);
            if(m.key().equals(key) && !t.getBoolean("done"+slot))
                t.putInt("n"+slot,(int)Math.min(m.target(),(long)t.getInt("n"+slot)+amount));
        }
    }

    static boolean available(CompoundTag t, int id) {
        if(id<0 || id>=REWARD_COUNT || t.getBoolean("taken"+id)) return false;
        int row=TRACKS.length-1;
        while(id<TRACK_START[row]) row--;
        if(!unlocked(t,row)) return false;
        return id-TRACK_START[row]<level(t.getInt("xp"));
    }

    static int packPrice(int id){return switch(id){case 1->1390;case 2->2490;case 3,110->900;case 125->1990;default->(id-100)*100;};}

    record State(PassData data, CompoundTag tag) {
        CompoundTag snapshot(ServerPlayer p) {
            var copy = tag.copy();
            copy.remove("pets"); copy.remove("crates");
            Administration.describe(p,data.root,copy);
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
            if(data!=null && data.root.getBoolean("paused")) return;
            Elite.progress(tag,goal.ordinal(),amount);
            advance(tag,goal.name(),amount);
            Festival.withPet(tag,goal,amount);
            if (goal == Goal.MONSTER) {
                tag.putInt("kills", Math.min(250, tag.getInt("kills") + amount));
                if(!Studio.closed(data.root,Instant.now().getEpochSecond())) tag.putInt("event", Math.min(40,tag.getInt("event")+amount));
                var world = data.root;
                world.putInt("community", Math.min(5000, world.getInt("community") + amount));
            }
        }

        void earn(int xp, int gems) {
            int before=level(tag.getInt("xp"));
            tag.putInt("xp", Math.min(cap(tag)*1000, tag.getInt("xp")+xp));
            int after=level(tag.getInt("xp"));
            if(after>before) {
                String line="Niveau "+after+" atteint • Récompenses disponibles";
                tag.putString("notices",(line+"\n"+tag.getString("notices")).lines().limit(30)
                        .collect(java.util.stream.Collectors.joining("\n")));
                tag.putBoolean("unread",true);
            }
            tag.putInt("gems", tag.getInt("gems") + gems);
        }

        private CompoundTag rules(){return data==null?new CompoundTag():data.root.getCompound("studio");}

        private boolean claim(ServerPlayer p, int id) {
            if (!available(tag, id)) return false;
            tag.putBoolean("taken" + id, true);
            for (Prize reward:Studio.rewards(rules(),id)) Rewards.deliver(p,this,reward);
            return true;
        }

        private String buy(ServerPlayer player, int id) {
            if(id==0)return act(player,"track",1);
            if (id<0 || id>=COSTS.length || tag.getBoolean("buy"+id)) return "Offre indisponible";
            if (tag.getInt("gems")<COSTS[id]) return "Cristaux insuffisants";
            tag.putInt("gems",tag.getInt("gems")-COSTS[id]);
            if (id<3) tag.putBoolean("buy"+id,true);
            else Rewards.deliver(player,this,new Prize(OFFERS[id],1));
            return "Achat effectué";
        }

        private String pack(ServerPlayer p,int id) {
            if(id==0)return act(p,"track",2);
            if((id==1 || id==2) && rules().getBoolean("stop"+id))return "Vente suspendue";
            int levels, cost;
            switch(id) {
                case 0 -> { levels=0; cost=PRICES[2]; }
                case 1 -> { levels=10; cost=packPrice(id); }
                case 2 -> { levels=25; cost=packPrice(id); }
                case 3 -> { levels=10; cost=packPrice(id); }
                default -> {
                    if(id<=100 || id>400) return "Quantité invalide";
                    levels=id-100;
                    cost=packPrice(id);
                }
            }
            if ((id==1 && tag.getBoolean("buy0")) || ((id==0 || id==2) && tag.getBoolean("elitePass")))
                return "Pass déjà actif";
            int max=cap(tag);
            if(level(tag.getInt("xp"))+levels>max) return "Plafond du pass dépassé";
            if(tag.getInt("gems")<cost) return "Cristaux insuffisants";
            tag.putInt("gems",tag.getInt("gems")-cost);
            if(id==1) tag.putBoolean("buy0",true);
            if(id==0 || id==2) tag.putBoolean("elitePass",true);
            if(id==2) Rewards.deliver(p,this,new Prize(76,1));
            earn(levels*1000,0);
            String name=switch(id){case 0->"Pass Élite";case 1->"Pack Premium";case 2->"Pack Élite";default->levels+" niveaux";};
            return Shop.receipt(tag,name,cost,Instant.now().getEpochSecond());
        }

        String act(ServerPlayer p, String action, int id) {
            switch (action) {
                case "refresh": return "";
                case "read": tag.putBoolean("unread",false); return "";
                case "elite": return Elite.claim(this,p,id);
                case "chest": return Elite.milestone(this,p,id);
                case "favorite":return Club.toggle(tag,id);
                case "subscribe":return Club.subscribe(tag,id,Instant.now().getEpochSecond());
                case "alerts":
                    tag.putBoolean("alerts",!tag.getBoolean("alerts"));
                    return tag.getBoolean("alerts")?"Alertes activées":"Alertes désactivées";
                case "track":
                    if(id<=0 || id>=TRACKS.length || unlocked(tag,id)) return "Pass indisponible ou déjà actif";
                    if(rules().getBoolean("stop"+id))return "Vente suspendue";
                    if(!Pets.pay(tag,"gems",Studio.price(rules(),id))) return "Cristaux insuffisants";
                    tag.putBoolean(license(id),true);
                    return Shop.receipt(tag,"Pass "+TRACKS[id],Studio.price(rules(),id),Instant.now().getEpochSecond());
                case "exchange": return Shop.exchange(tag,id);
                case "addCart": return Shop.change(tag,id,1);
                case "subCart": return Shop.change(tag,id,-1);
                case "emptyCart": return Shop.clear(tag);
                case "offer": return Shop.buy(this,p,id);
                case "pack": return pack(p,id);
                case "buy": return buy(p, id);
                case "reward":
                    return claim(p, id) ? Studio.rewards(rules(),id).stream().map(Prize::title).collect(java.util.stream.Collectors.joining(" + ")) : "Indisponible";
                case "all":
                    int count = 0;
                    for (int i = 0; i < REWARD_COUNT; i++) if (claim(p, i)) count++;
                    return count + " récompense(s) récupérée(s)";
                case "mission":
                    if(id>=MISSIONS.size() && id<MISSIONS.size()+12) {
                        int guest=id-MISSIONS.size();
                        if(mission(tag,guest).id()!=1802)break;
                    } else if (id < 0 || id >= MISSIONS.size()) break;
                    int slot=id>=MISSIONS.size()?id-MISSIONS.size():id%3;
                    if(id>=MISSIONS.size())id=1802;
                    while(slot<12 && mission(tag,slot).id()!=id) slot+=3;
                    if(slot>=12) break;
                    Mission m = mission(tag,slot);
                    if (tag.getBoolean("done" + slot) || tag.getInt("n" + slot) < m.target()) break;
                    tag.putBoolean("done" + slot, true);
                    tag.putInt("completed", tag.getInt("completed") + 1);
                    int xp = missionXp(tag, m);
                    earn(xp, 5);
                    return "+" + xp + " XP et 5 cristaux";
                case "bonus":
                    if (id < 0 || id >= 4 || tag.getInt("sets" + id) >= Seasons.limit(id)) break;
                    for (int i = 3 * id; i < 3 * id + 3; i++) if (!tag.getBoolean("done" + i)) return "Validez les 3 missions";
                    earn(boost(tag,500), 10);
                    Rewards.deliver(p, this, new Prize(12, 1));
                    int sets = tag.getInt("sets" + id) + 1;
                    tag.putInt("sets" + id, sets);
                    if (sets < Seasons.limit(id)) resetGroup(tag, id);
                    return "Bonus reçu • +"+boost(tag,500)+" XP, 10 cristaux et une bourse";
                case "challenge":
                    if (id < 0 || id >= TARGETS.length || tag.getBoolean("challenge" + id)) break;
                    var source = id == 3 ? data.root : tag;
                    if (source.getInt(KEYS[id]) < TARGETS[id]) break;
                    tag.putBoolean("challenge" + id, true);
                    earn(boost(tag,BONUSES[id]), 30);
                    if (id == 3) Rewards.deliver(p, this, new Prize(0, 1));
                    return "Défi validé • +" + boost(tag,BONUSES[id]) + " XP et 30 cristaux";
                case "event":
                    if (Studio.closed(data.root,Instant.now().getEpochSecond()) || tag.getBoolean("eventDone") || tag.getInt("event") < Studio.goal(data.root)) break;
                    tag.putBoolean("eventDone", true);
                    int eventXp=boost(tag,Studio.xp(rules())), gems=Studio.gems(rules());
                    earn(eventXp,gems);
                    return "+"+eventXp+" XP et "+gems+" cristaux";
            }
            return "Objectif incomplet ou déjà récupéré";
        }
    }

    static final String[] KEYS = {"kills", "completed", "completed", "community"};
    static final int[] TARGETS = {250, 50, 25, 5000};
    static final int[] BONUSES = {2500, 5000, 3250, 1000};

    static int missionXp(CompoundTag tag, Mission m) {
        int bonus = (tag.getBoolean("buy1") ? 20 : 0)
                + (tag.getBoolean("buy2") && m.exploration() ? 10 : 0);
        return boost(tag,m.xp() * (100 + bonus) / 100);
    }
}
