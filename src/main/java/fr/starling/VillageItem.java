package fr.starling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** The town hall is the target of consumable village supplies. */
final class VillageItem extends Item {
  final String key;

  VillageItem(String key) {
    super(new Item.Properties());
    this.key = key;
  }

  static void register() {
    for (String id : MillLoot.ITEMS.subList(MillLoot.VILLAGE, MillLoot.ITEMS.size())) {
      Starling.items.put(id, Starling.ITEMS.register(id, () -> new VillageItem(id)));
    }
  }

  public void appendHoverText(ItemStack s, Level level, List<Component> lines, TooltipFlag f) {
    lines.add(
        Component.literal(
            "§6Village • §f"
                + switch (key) {
                  case "construction_plan" -> "Accès à la mairie à six blocs.";
                  case "royal_seal" -> "500 pièces de trésorerie.";
                  case "mana_crystal" -> "Rend 50 mana.";
                  case "builder_hammer" -> "Accélère le chantier actif. Réutilisable.";
                  case "starling_coins" -> "Dépose 250 pièces.";
                  case "village_heart" -> "Restaure la santé et le mana.";
                  case "prosperity_rune" -> "1 000 pièces par rang du marché.";
                  case "royal_banner" -> "Recrute un garde sans frais.";
                  case "prosperity_chest" -> "Ouvrir en main pour un lot du royaume.";
                  case "enchanted_flour" -> "Ajoute huit pains aux réserves.";
                  case "village_contract" -> "500 XP pour le village.";
                  default -> "Avance une recherche de 30 secondes.";
                }));
    if (!key.equals("prosperity_chest")) lines.add(Component.literal("§dClic droit sur la mairie"));
  }

  public InteractionResultHolder<ItemStack> use(Level w, Player p, InteractionHand hand) {
    var s = p.getItemInHand(hand);
    if (p instanceof ServerPlayer player && !player.isSpectator()) {
      if (CraftMastery.warn(player, s)) return InteractionResultHolder.fail(s);
      if (key.equals("prosperity_chest")) {
        var bag = new Economy(player, "market").new Bag();
        if (bag.move(s, -1)
            && bag.move(new ItemStack(Mill.item("starling_coins")), 2)
            && bag.move(new ItemStack(Mill.item("mana_crystal")), 3)
            && bag.move(Pets.egg(0, 1), 1)) {
          bag.commit();
          player.getCooldowns().addCooldown(this, 12);
        } else player.displayClientMessage(Component.literal(VillageActions.FULL), true);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
      }
      if (key.equals("construction_plan")) {
        for (var pos : BlockPos.withinManhattan(p.blockPosition(), 6, 6, 6)) {
          if (pos.closerToCenterThan(p.position(), 6)
              && w.hasChunkAt(pos)
              && w.getBlockEntity(pos) instanceof Town t) {
            t.open(player, null, 0, "Plan • " + VillageData.STAGES[t.stage]);
            return InteractionResultHolder.consume(s);
          }
        }
      }
      player.displayClientMessage(
          Component.literal("Utilise cet objet à la mairie du village."), true);
    }
    return InteractionResultHolder.sidedSuccess(s, w.isClientSide);
  }

  void supply(Town t, ServerPlayer p, ItemStack held) {
    if (CraftMastery.warn(p, held) || p.getCooldowns().isOnCooldown(this)) return;
    boolean consume = true;
    switch (key) {
      case "construction_plan", "prosperity_chest" -> {
        t.open(p, null, 0, "");
        return;
      }
      case "royal_seal" -> t.coins += 500;
      case "starling_coins" -> t.coins += 250;
      case "village_contract" -> t.xp += 500;
      case "mana_crystal" -> {
        if (t.mana >= t.maxMana()) {
          unavailable(p);
          return;
        }
        t.mana = Math.min(t.maxMana(), t.mana + 50);
      }
      case "builder_hammer" -> {
        if (t.job < 0) {
          unavailable(p);
          return;
        }
        consume = false;
        for (int n = 0; n < 4 && t.job >= 0; n++) t.advance();
      }
      case "village_heart" -> {
        if (t.mana >= t.maxMana() && t.health >= 100) {
          unavailable(p);
          return;
        }
        t.mana = t.maxMana();
        t.health = 100;
      }
      case "prosperity_rune" -> {
        if (t.ranks[12] == 0) {
          unavailable(p);
          return;
        }
        t.coins += 1000 * t.ranks[12];
      }
      case "royal_banner" -> {
        if (t.guards >= t.ranks[14] * 5 || t.populationReserved() >= t.capacity()) {
          unavailable(p);
          return;
        }
        t.guards++;
        t.xp += 100;
      }
      case "enchanted_flour" -> {
        if (t.stock[4] + 8 > t.storage()) {
          unavailable(p);
          return;
        }
        t.add(4, 8);
      }
      case "arcane_gear" -> {
        if (t.research < 0) {
          unavailable(p);
          return;
        }
        t.seconds = Math.max(1, t.seconds - 30);
      }
      default -> {
        return;
      }
    }
    if (consume) held.shrink(1);
    p.getCooldowns().addCooldown(this, 12);
    t.setChanged();
    p.displayClientMessage(
        Component.literal(
            "§6"
                + getDescription().getString()
                + " • §f"
                + (t.obstruction.isEmpty() ? "Village mis à jour" : t.obstruction)),
        true);
  }

  void unavailable(ServerPlayer p) {
    p.displayClientMessage(Component.literal("Conditions non remplies • Objet conservé"), true);
  }
}
