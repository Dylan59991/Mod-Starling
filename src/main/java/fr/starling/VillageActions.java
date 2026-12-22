package fr.starling;

import static fr.starling.VillageData.*;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.enchantment.Enchantments;

final class VillageActions {
  static final String FULL = "Libère de la place dans ton inventaire.",
      LOW = "Réserves insuffisantes.",
      LOCK = "Fonction indisponible.";

  static String apply(Town t, ServerPlayer p, Network.Request r) {
    int i = r.id(), q = r.qty();
    if (i < 0 || i >= 30) return LOCK;
    switch (r.op()) {
      case "refresh":
        return "";
      case "bakery":
        {
          if (t.ranks[3] == 0) return LOCK;
          t.bakeryPaused = !t.bakeryPaused;
          return t.bakeryPaused
              ? "Boulangerie en pause • la farine reste en réserve."
              : "Cuisson automatique active.";
        }
      case "build":
        return t.build(i, false);
      case "evolve":
        return t.evolve();
      case "study":
        return i < 24 ? t.study(i) : LOCK;
      case "boss":
        return i < 4 ? VillageBattle.summon(t, p, i) : LOCK;
      case "service":
        return service(t, p, i, q);
      case "quest", "exchange":
        {
          if (i >= 15 || !t.active(i) || t.stage == 0 && r.op().equals("exchange")) return LOCK;
          var person = PEOPLE[i];
          var bag = new Economy(p, "market").new Bag();
          if (r.op().equals("quest")) {
            int count = 4 + t.contracts[i] % 5;
            if (!bag.move(new ItemStack(person.request()), -count))
              return "Apporte " + count + " × " + person.request().getDescription().getString();
            bag.commit();
            t.contracts[i]++;
            t.skills[i] = Math.min(100, t.skills[i] + 2);
            t.coins += 300 * (t.stage + 1);
            t.xp += 100 * (t.stage + 1);
            return "Mission réussie • +"
                + 300 * (t.stage + 1)
                + " pièces et +"
                + 100 * (t.stage + 1)
                + " XP";
          }
          if (t.supply[i] < 1 || !t.working(i))
            return "Reviens pendant mon service ou après le réassort.";
          if (t.coins < 50) return LOW;
          if (!bag.move(new ItemStack(person.gift()), 1 + t.skills[i] / 30)) return FULL;
          bag.commit();
          t.coins -= 50;
          t.supply[i]--;
          return "Échange terminé.";
        }
      case "deposit", "withdraw":
        {
          if (q != 1 && q != 8 && q != 32) return LOCK;
          boolean in = r.op().equals("deposit");
          if (i >= 10 || i == 9 && in) return LOCK;
          if (in ? t.stock[i] + q > t.storage() : t.stock[i] < q) return LOW;
          var bag = new Economy(p, "market").new Bag();
          if (!bag.move(stack(i), in ? -q : q))
            return in ? "Matériaux manquants dans ton inventaire." : FULL;
          bag.commit();
          t.stock[i] += in ? q : -q;
          return "Stock mis à jour.";
        }
      case "fund", "cash":
        {
          if (q != 250 && q != 1000 && q != 10000) return LOCK;
          var e = new Economy(p, "market");
          boolean in = r.op().equals("fund");
          if (in
              ? e.user.getLong("money") < q || t.coins > 100000000
              : t.ranks[13] == 0 || t.coins < q) return LOW;
          e.money(e.user, in ? -q : q);
          t.coins += in ? q : -q;
          return "Virement effectué.";
        }
      case "sell", "buy":
        {
          if (t.ranks[12] == 0 || i >= 10 || i == 9 && r.op().equals("buy")) return LOCK;
          if (r.op().equals("sell")) {
            if (t.stock[i] < 8) return LOW;
            t.stock[i] -= 8;
            t.coins += PRICES[i] * (t.known(12) ? 10 : 8);
          } else {
            int price = PRICES[i] * (t.known(13) ? 12 : 16);
            if (t.coins < price || t.stock[i] + 8 > t.storage()) return LOW;
            t.coins -= price;
            t.stock[i] += 8;
          }
          return "Marché conclu.";
        }
      default:
        return LOCK;
    }
  }

  static String service(Town t, ServerPlayer p, int i, int q) {
    int rank = t.ranks[i];
    if (rank == 0) return LOCK;
    var bag = new Economy(p, "market").new Bag();
    switch (i) {
      case 8:
        {
          if (t.stock[5] < 8) return "Il faut 8 fers.";
          var item = new ItemStack(q == 1 ? Items.IRON_CHESTPLATE : Items.IRON_SWORD);
          if (t.known(11) && q != 1) item.enchant(Enchantments.SHARPNESS, rank);
          if (!bag.move(item, 1)) return FULL;
          bag.commit();
          t.stock[5] -= 8;
          break;
        }
      case 11, 14:
        {
          int count =
              Math.min(
                  t.capacity() - t.populationReserved(), i == 14 ? (t.known(7) ? 2 : 1) : rank);
          if (count <= 0) return "Améliore les habitations ou le village.";
          if (t.coins < 100 || t.stock[4] < 1) return "Il faut 100 pièces et 1 pain.";
          if (i == 14 && t.guards + count > rank * 5) return "Agrandis la caserne.";
          t.coins -= 100;
          t.stock[4]--;
          t.xp += 100 * count;
          if (i == 14) t.guards += count;
          else t.settlers += count;
          break;
        }
      case 16:
        {
          if (t.coins < 500) return "Il faut 500 pièces.";
          var horse = EntityType.HORSE.create(p.level());
          var pos = t.plot(i).relative(t.getBlockState().getValue(TownHall.FACING), 4);
          if (!p.level().hasChunkAt(pos) || !p.level().getBlockState(pos).isAir())
            return "Dégage la sortie de l’écurie.";
          horse.moveTo(pos, 0, 0);
          horse.tameWithName(p);
          horse.equipSaddle(null);
          horse
              .getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
              .setBaseValue(.21 + rank * .025);
          if (!p.level().noCollision(horse) || !p.level().addFreshEntity(horse)) return LOCK;
          t.coins -= 500;
          break;
        }
      case 17:
        {
          if (t.stock[7] < 2 || t.stock[6] < 1) return "Il faut 2 herbes et 1 eau.";
          if (!bag.move(
              PotionUtils.setPotion(
                  new ItemStack(Items.POTION),
                  t.known(18) ? Potions.STRONG_HEALING : Potions.HEALING),
              1 + rank / 3)) return FULL;
          bag.commit();
          t.stock[7] -= 2;
          t.stock[6]--;
          break;
        }
      case 20:
        {
          if (t.mana < 20) return "Il faut 20 mana.";
          t.mana -= 20;
          p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200 * rank, 0));
          break;
        }
      case 21:
        {
          if (t.stock[8] < 8 || t.mana < 100) return "Il faut 8 cristaux et 100 mana.";
          if (!bag.move(Pets.egg(p.getRandom().nextInt(rank), 1), 1)) return FULL;
          bag.commit();
          t.mana -= 100;
          t.stock[8] -= 8;
          break;
        }
      case 22:
        {
          if (t.expedition > 0) return "Expédition en cours.";
          if (t.stock[4] < 5 || t.stage == 9 && t.mana < 100)
            return "Il faut 5 pains et au royaume, 100 mana.";
          t.dimensional = t.stage == 9;
          if (t.dimensional) t.mana -= 100;
          t.stock[4] -= 5;
          t.expedition = 180;
          break;
        }
      case 23:
        {
          if (t.stock[7] < 1) return "Il faut une herbe.";
          t.stock[7]--;
          t.health = Town.percent(t.health + rank * 10);
          p.heal(4 * rank);
          break;
        }
      case 24:
        {
          var sword = p.getMainHandItem();
          if (!(sword.getItem() instanceof SwordItem) || sword.isEnchanted())
            return "Tiens une épée sans enchantement.";
          if (t.mana < 100 || t.stock[8] < 4) return "Il faut 100 mana et 4 cristaux.";
          t.mana -= 100;
          t.stock[8] -= 4;
          sword.enchant(Enchantments.SHARPNESS, rank + (t.known(20) ? 1 : 0));
          sword.enchant(Enchantments.UNBREAKING, rank);
          sword.getOrCreateTag().putInt(VillageLife.RUNE, rank);
          sword.setHoverName(Component.literal("Lame du cœur arcanique"));
          break;
        }
      case 25:
        {
          int fee = t.known(23) ? 0 : 60 - rank * 10;
          var bed = p.getRespawnPosition();
          if (t.mana < fee || bed == null || p.getRespawnDimension() != p.level().dimension())
            return "Vérifie ton lit et ta réserve de mana.";
          var safe =
              net.minecraft.world.entity.player.Player.findRespawnPositionAndUseSpawnBlock(
                  p.serverLevel(), bed, p.getRespawnAngle(), false, true);
          if (safe.isEmpty()) return "Le lit est inaccessible.";
          t.mana -= fee;
          var v = safe.get();
          p.teleportTo(v.x, v.y, v.z);
          break;
        }
      case 28:
        {
          if (t.treaty >= rank || t.coins < 1000)
            return "Il faut 1 000 pièces et un rang de château libre.";
          t.coins -= 1000;
          t.treaty++;
          t.xp += 1500;
          break;
        }
      default:
        return USE[i];
    }
    return "Service effectué • " + BUILD[i];
  }
}
