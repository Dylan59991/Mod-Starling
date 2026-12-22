package fr.starling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class MillMenu extends AbstractContainerMenu {
  final ContainerData data;
  final Container machine;
  int tab, page;
  boolean inventory;

  MillMenu(int id, Inventory inv) {
    this(id, inv, new SimpleContainer(63), new SimpleContainerData(16));
  }

  MillMenu(int id, Inventory inv, Container machine, ContainerData data) {
    super(Mill.MENU.get(), id);
    this.machine = machine;
    this.data = data;
    addDataSlots(data);
    for (int i = 0; i < 63; i++) {
      int index = i;
      addSlot(
          new Slot(machine, i, (i < 9 ? 104 : 278) + 18 * (i % 3), 78 + 18 * (i % 9 / 3)) {
            public boolean mayPlace(ItemStack s) {
              if (index >= 9 || data.get(0) < 6) return false;
              return Milling.recipes(inv.player.level()).stream().anyMatch(r -> r.accepts(s));
            }

            public boolean isActive() {
              return tab == 0 && data.get(0) == 6 && (index < 9 || index / 9 == page + 1);
            }

            public boolean mayPickup(Player p) {
              return index < 9 + MillEngine.CAP[data.get(1)];
            }
          });
    }
    for (int i = 0; i < 36; i++)
      addSlot(
          new Slot(inv, (i + 9) % 36, 99 + i % 9 * 18, 150 + i / 9 * 18 + (i >= 27 ? 4 : 0)) {
            public boolean isActive() {
              return inventory;
            }
          });
  }

  public boolean stillValid(Player p) {
    return machine.stillValid(p);
  }

  public boolean clickMenuButton(Player p, int id) {
    if (!(p instanceof ServerPlayer server) || !(machine instanceof MillEngine engine))
      return false;
    if (id == 14
        && engine.stillValid(p)
        && !p.isSpectator()
        && !MillEngine.targets(engine.stage).isEmpty()) {
      var pos = engine.getBlockPos();
      if (pos.equals(MillSites.guides.get(server))) MillSites.guides.remove(server);
      else MillSites.guides.put(server, pos);
      return true;
    }
    if (id >= 20 && id <= 23) return id == 20 + engine.tier && engine.act(server, 6);
    return id != 6 && engine.act(server, id);
  }

  public ItemStack quickMoveStack(Player p, int index) {
    var slot = getSlot(index);
    if (!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
    var s = slot.getItem();
    var before = s.copy();
    if (!(index < 63 ? moveItemStackTo(s, 63, 99, true) : slotForInput(s))) return ItemStack.EMPTY;
    if (s.isEmpty()) slot.set(ItemStack.EMPTY);
    else slot.setChanged();
    return before;
  }

  boolean slotForInput(ItemStack s) {
    return getSlot(0).mayPlace(s) && moveItemStackTo(s, 0, 9, false);
  }
}
