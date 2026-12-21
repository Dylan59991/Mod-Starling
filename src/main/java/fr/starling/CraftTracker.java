package fr.starling;

import static fr.starling.CraftMastery.*;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
public class CraftTracker {
  static CraftTracker current;
  final Node target;
  final ResourceLocation recipe;
  final boolean paid;
  final String required;
  final Set<String> blocked = new HashSet<>();
  final List<Line> lines = new ArrayList<>();
  String note = "";
  int nextTick = -1;

  record Line(ItemStack icon, String name, int have, int need) {}

  CraftTracker(CompoundTag v) {
    target = Node.read(v.getCompound("target"));
    recipe = new ResourceLocation(v.getString("recipe"));
    required = v.getString("requires");
    paid = v.getBoolean("paid");
    for (var k : v.getList("blocked", 8)) blocked.add(k.getAsString());
  }

  static void receive(CompoundTag v) {
    current = v.contains("target") ? new CraftTracker(v) : null;
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    current = null;
  }

  String name(ItemStack first, Collection<String> options) {
    if (options.size() <= 1) return first.getHoverName().getString();
    if (options.stream().allMatch(id -> id.endsWith("_planks"))) return "Planches au choix";
    return first.getHoverName().getString() + " ou équiv.";
  }

  void update(Minecraft mc) {
    lines.clear();
    note = "";
    var inv = mc.player.getInventory().items;
    if (!paid) {
      if (!required.isEmpty())
        note = "Apprendre • " + new ItemStack(item(required)).getHoverName().getString();
      List<ItemStack> bag =
          inv.stream().filter(s -> !s.isEmpty() && !s.hasTag()).map(ItemStack::copy).toList();
      for (var c : target.costs.entrySet()) {
        var options = target.options(c.getKey());
        int count = 0;
        var icon = new ItemStack(item(c.getKey()));
        for (var s : bag) {
          if (s.isEmpty() || count == c.getValue()) continue;
          String id = key(s.getItem());
          if (!options.contains(id)) continue;
          if (blocked.contains(id)) {
            if (note.isEmpty()) note = "À apprendre • " + s.getHoverName().getString();
            continue;
          }
          icon = s.copy();
          int take = Math.min(s.getCount(), c.getValue() - count);
          count += take;
          s.shrink(take);
        }
        lines.add(new Line(icon, name(icon, options), count, c.getValue()));
      }
      return;
    }
    var rec = mc.level.getRecipeManager().byKey(recipe).orElse(null);
    if (rec == null || target.special()) {
      note = "Recette spéciale • voir /craft";
      return;
    }
    List<Ingredient> needs = new ArrayList<>();
    if (target.id.matches(
        "minecraft:netherite_(pickaxe|sword|hoe|axe|shovel|helmet|chestplate|leggings|boots)")) {
      needs.add(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
      needs.add(Ingredient.of(item(target.id.replace("netherite_", "diamond_"))));
      needs.add(Ingredient.of(Items.NETHERITE_INGOT));
    } else for (var ing : rec.getIngredients()) if (!ing.isEmpty()) needs.add(ing);
    if (needs.isEmpty() || needs.size() > 128) {
      note = "Voir la recette dans /craft";
      return;
    }
    List<ItemStack> slots = new ArrayList<>();
    for (var s : inv)
      if (!s.isEmpty() && (!blocked.contains(key(s.getItem())) || mc.player.isCreative()))
        slots.add(s);
    // A broad tag must not consume the only item matching a narrower ingredient.
    List<List<Integer>> allocated = new ArrayList<>();
    for (var s : slots) allocated.add(new ArrayList<>());
    Map<List<String>, Line> groups = new LinkedHashMap<>();
    for (int i = 0; i < needs.size(); i++) {
      var ing = needs.get(i);
      var choices = ing.getItems();
      if (choices.length == 0) {
        note = "Ingrédient spécial • voir /craft";
        continue;
      }
      var ids = Arrays.stream(choices).map(s -> key(s.getItem())).distinct().sorted().toList();
      var old = groups.get(ids);
      boolean found = assign(i, needs, slots, allocated, new boolean[slots.size()]);
      if (!found
          && note.isEmpty()
          && ids.stream().allMatch(blocked::contains)
          && !mc.player.isCreative())
        note = "À apprendre • " + choices[0].getHoverName().getString();
      groups.put(
          ids,
          new Line(
              choices[0],
              name(choices[0], ids),
              (old == null ? 0 : old.have) + (found ? 1 : 0),
              (old == null ? 0 : old.need) + 1));
    }
    lines.addAll(groups.values());
  }

  static boolean assign(
      int i,
      List<Ingredient> needs,
      List<ItemStack> slots,
      List<List<Integer>> allocated,
      boolean[] visited) {
    for (int j = 0; j < slots.size(); j++) {
      if (visited[j] || !needs.get(i).test(slots.get(j))) continue;
      visited[j] = true;
      var used = allocated.get(j);
      if (used.size() < slots.get(j).getCount()) {
        used.add(i);
        return true;
      }
      for (int k = 0; k < used.size(); k++)
        if (assign(used.get(k), needs, slots, allocated, visited)) {
          used.set(k, i);
          return true;
        }
    }
    return false;
  }

  @SubscribeEvent
  public static void draw(RenderGuiEvent.Post event) {
    var mc = Minecraft.getInstance();
    if (current == null
        || mc.options.hideGui
        || mc.options.renderDebug
        || mc.screen != null
        || mc.player == null
        || mc.level == null
        || mc.player.isSpectator()) return;
    current.render(mc, event.getGuiGraphics());
  }

  void render(Minecraft mc, GuiGraphics g) {
    int tick = mc.player.tickCount;
    if (tick >= nextTick || nextTick > tick + 5) {
      nextTick = tick + 5;
      try {
        update(mc);
      } catch (RuntimeException ex) {
        lines.clear();
        note = "Voir la recette dans /craft";
      }
    }
    var font = mc.font;
    int w = Math.min(182, g.guiWidth() / 2 - 6), x = 7, y = 7;
    int rows = Math.min(lines.size(), Math.min(6, Math.max(1, (g.guiHeight() - 124) / 20)));
    int h = 62 + 20 * rows;
    int gold = 0xffffd681, lilac = 0xffd0adff, green = 0xff94ffbc, cream = 0xfffff4ed;
    g.fill(x, y, x + w, y + h, 0xe90d0b1c);
    g.fillGradient(x + 1, y + 1, x + w - 1, y + 34, 0xfa462863, 0xdd26183b);
    g.fill(x, y, x + w, y + 1, gold);
    g.fill(x, y + 1, x + 2, y + h, 0xffac75ed);
    g.fill(x + 2, y + h - 1, x + w, y + h, 0xff8650b4);
    var result = new ItemStack(item(target.id));
    g.renderItem(result, x + 7, y + 9);
    g.drawString(font, paid ? "FABRICATION" : "DÉBLOCAGE", x + 29, y + 6, gold);
    g.drawString(
        font,
        font.plainSubstrByWidth(
            target.special() ? recipe.getPath() : result.getHoverName().getString(), w - 31),
        x + 29,
        y + 19,
        cream);
    int missing = 0, total = 0;
    for (Line l : lines) {
      missing += l.need - l.have;
      total += l.need;
    }
    int offset = lines.size() > rows ? (tick / 65 * rows) % lines.size() : 0;
    for (int i = 0; i < rows; i++) {
      Line l = lines.get((offset + i) % lines.size());
      int z = y + 36 + i * 20;
      int left = l.need - l.have;
      if (i % 2 == 0) g.fill(x + 3, z, x + w - 2, z + 19, 0x24bb98ff);
      g.renderItem(l.icon, x + 6, z + 1);
      String amount = left > 0 ? "−" + left : "✔";
      g.drawString(font, font.plainSubstrByWidth(l.name, w - 63), x + 26, z + 6, cream);
      g.drawString(
          font, amount, x + w - 7 - font.width(amount), z + 6, left > 0 ? 0xffffa3a7 : green);
    }
    int bottom = y + h;
    g.fill(x + 7, bottom - 24, x + w - 6, bottom - 21, 0xff513663);
    if (total > 0)
      g.fill(
          x + 7,
          bottom - 24,
          x + 7 + (w - 13) * (total - missing) / total,
          bottom - 21,
          missing == 0 ? green : 0xffbc8bff);
    String summary =
        !note.isEmpty()
            ? note
            : missing > 0
                ? "Manque " + missing + "  •  /craft stop"
                : paid ? "Ingrédients réunis" : "Matériaux réunis • /craft";
    g.drawString(
        font,
        font.plainSubstrByWidth(summary, w - 12),
        x + 7,
        bottom - 15,
        missing == 0 && note.isEmpty() ? green : lilac);
  }
}
