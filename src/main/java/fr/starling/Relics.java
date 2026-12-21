package fr.starling;

import static fr.starling.Starling.*;
import static net.minecraft.world.effect.MobEffects.*;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.registries.*;

public class Relics {
  static List<Offer> goods = new ArrayList<>();
  static final DeferredRegister<BlockEntityType<?>> TYPES =
      DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "starling");
  static final List<RegistryObject<Block>> containers = new ArrayList<>();
  static final RegistryObject<BlockEntityType<Vault>> STORAGE =
      TYPES.register(
          "vault",
          () ->
              BlockEntityType.Builder.of(
                      Vault::new,
                      containers.stream().map(RegistryObject::get).toArray(Block[]::new))
                  .build(null));

  static class Chest extends BaseEntityBlock {
    Chest() {
      super(Properties.of().strength(3).sound(SoundType.WOOD).lightLevel(s -> 6));
    }

    public RenderShape getRenderShape(BlockState s) {
      return RenderShape.MODEL;
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
      return new Vault(pos, s);
    }

    public InteractionResult use(
        BlockState s, Level w, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
      if (w.getBlockState(pos.above()).isRedstoneConductor(w, pos.above()))
        return InteractionResult.FAIL;
      if (p instanceof ServerPlayer sp && w.getBlockEntity(pos) instanceof Vault v) {
        sp.openMenu(v);
        w.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, .6f, 1);
        progress(p, "open", this.asItem(), 0);
      }
      return InteractionResult.sidedSuccess(w.isClientSide);
    }

    public void onRemove(BlockState s, Level w, BlockPos pos, BlockState after, boolean move) {
      if (!s.is(after.getBlock()) && w.getBlockEntity(pos) instanceof Vault v) {
        Containers.dropContents(w, pos, v);
        w.updateNeighbourForOutputSignal(pos, this);
      }
      super.onRemove(s, w, pos, after, move);
    }

    public boolean hasAnalogOutputSignal(BlockState s) {
      return true;
    }

    public int getAnalogOutputSignal(BlockState s, Level w, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(w.getBlockEntity(pos));
    }
  }

  static class Vault extends RandomizableContainerBlockEntity {
    NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);

    Vault(BlockPos pos, BlockState s) {
      super(STORAGE.get(), pos, s);
    }

    protected Component getDefaultName() {
      return getBlockState().getBlock().getName();
    }

    public int getContainerSize() {
      return 27;
    }

    protected NonNullList<ItemStack> getItems() {
      return contents;
    }

    protected void setItems(NonNullList<ItemStack> v) {
      contents = v;
    }

    public void load(CompoundTag n) {
      super.load(n);
      contents = NonNullList.withSize(27, ItemStack.EMPTY);
      if (!tryLoadLootTable(n)) ContainerHelper.loadAllItems(n, contents);
    }

    protected void saveAdditional(CompoundTag n) {
      super.saveAdditional(n);
      if (!trySaveLootTable(n)) ContainerHelper.saveAllItems(n, contents);
    }

    protected AbstractContainerMenu createMenu(int i, Inventory inv) {
      return ChestMenu.threeRows(i, inv, this);
    }

    public void stopOpen(Player p) {
      if (level != null && !level.isClientSide)
        level.playSound(null, worldPosition, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, .5f, 1);
    }
  }

  static void add(int i, String id, String name, int g, int price) {
    goods.add(new Offer(id, name, g, price));
    if (i <= 14 || i >= 51 && i <= 60 || i == 98 || i == 125) {
      boolean chest = i == 98 || i == 125;
      var b =
          BLOCKS.register(
              id,
              () -> {
                if (chest) return new Chest();
                var props =
                    Block.Properties.of()
                        .strength(g == 2 ? 4 : 2, 6)
                        .lightLevel(s -> g == 2 ? 3 : i == 56 || i == 2 || i == 4 ? 15 : 7);
                if (g == 2) props.requiresCorrectToolForDrops();
                if (i == 10) props.friction(.98f);
                if (i == 57 || i == 6) props.sound(SoundType.WOOD);
                return new Block(props);
              });
      if (chest) containers.add(b);
      items.put(id, ITEMS.register(id, () -> new BlockItem(b.get(), new Item.Properties())));
      return;
    }
    items.put(id, ITEMS.register(id, () -> make(i, g)));
  }

  static class Suit extends ArmorItem {
    final int id;

    Suit(int i, Type type, Item.Properties p) {
      super(ArmorMaterials.DIAMOND, type, p);
      id = i;
    }


    @Override
    public String getArmorTexture(ItemStack s, Entity e, EquipmentSlot slot, String type) {
      return "starling:textures/models/armor/starling_" + id + ".png";
    }
  }

  static Item make(int i, int g) {
    var p = new Item.Properties();
    if (g == 3)
      return new Item(
          p.food(
              new FoodProperties.Builder()
                  .nutrition(6 + i % 5)
                  .saturationMod(.7f)
                  .alwaysEat()
                  .effect(
                      () ->
                          new MobEffectInstance(
                              switch (i) {
                                case 41, 91, 112 -> REGENERATION;
                                case 42, 113 -> DAMAGE_BOOST;
                                case 43, 114 -> MOVEMENT_SPEED;
                                case 44, 92, 115 -> NIGHT_VISION;
                                default -> ABSORPTION;
                              },
                              400,
                              0),
                      1)
                  .build()));
    return switch (i) {
      case 21, 22, 23, 24, 71, 72, 116 ->
          new SwordItem(
              Tiers.NETHERITE,
              i == 22 ? 7 : i == 24 ? 2 : 4,
              i == 22 ? -3.2f : i == 24 ? -1.6f : -2.3f,
              p) {
            public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) {
              if (!t.level().isClientSide)
                t.addEffect(
                    new MobEffectInstance(
                        i == 72 ? WITHER : i == 116 ? WEAKNESS : MOVEMENT_SLOWDOWN, 60, 1));
              return super.hurtEnemy(s, t, a);
            }
          };
      case 25 -> new ShieldItem(p.durability(960));
      case 74 -> new TridentItem(p.durability(500));
      case 75, 117 -> new PickaxeItem(Tiers.NETHERITE, 2, -2.8f, p);
      case 76, 118 -> new AxeItem(Tiers.NETHERITE, 6, -3, p);
      case 77, 119 -> new ShovelItem(Tiers.NETHERITE, 2, -3, p);
      case 78 -> new HoeItem(Tiers.NETHERITE, -2, -.5f, p);
      case 79 -> new FishingRodItem(p.durability(350));
      case 80, 120 -> new BowItem(p.durability(850));
      case 39, 85 -> new ElytraItem(p.durability(864));
      case 35, 37, 81, 107, 121 -> new Suit(i, ArmorItem.Type.HELMET, p);
      case 31, 32, 33, 34, 36, 82, 86, 122 -> new Suit(i, ArmorItem.Type.CHESTPLATE, p);
      case 83, 123 -> new Suit(i, ArmorItem.Type.LEGGINGS, p);
      case 84, 124 -> new Suit(i, ArmorItem.Type.BOOTS, p);
      case 15, 16, 17, 18, 19, 20, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70 -> new Item(p);
      default -> new Magic(i, p.stacksTo(drink(i) || i == 101 || i==105 || i==106 || i==126 ? 16 : 1));
    };
  }

  static boolean drink(int i) {
    return i >= 45 && i <= 47 || i == 49 || i >= 94 && i <= 97 || i == 101;
  }

  static void progress(Player p, String kind, Item it, int pts) {
    if (p instanceof ServerPlayer sp && Pass.valid(sp))
      Pass.player(sp).event(kind, ForgeRegistries.ITEMS.getKey(it).getPath(), pts);
  }

  static class Magic extends Item {
    final int id;

    Magic(int i, Properties p) {
      super(p);
      id = i;
    }

    public UseAnim getUseAnimation(ItemStack s) {
      return drink(id) ? UseAnim.DRINK : UseAnim.NONE;
    }

    public int getUseDuration(ItemStack s) {
      return drink(id) ? 26 : 0;
    }

    public void appendHoverText(ItemStack s, Level w, List<Component> lines, TooltipFlag f) {
      lines.add(
          Component.literal(
              "§b"
                  + switch (id) {
                    case 101 -> "XP du pass ×2 • 15 min • plafond journalier maintenu";
                    case 45 -> "Débloque 27 places de sac supplémentaires";
                    case 38 -> "Sac personnel • 27 ou 54 places";

                    case 49 -> "Utiliser sur un loup, chat ou perroquet sauvage";
                    case 90 -> "Téléportation courte";
                    case 104 -> "Oriente-toi vers le point d’apparition";
                    case 27, 73, 26 -> "Tir magique";
                    case 28 -> "Soigne les alliés proches";
                    case 29 -> "Ralentit les monstres proches";
                    case 50 -> "Offre des biscuits • recharge 5 min";
                    default -> effect().getDisplayName().getString() + " • clic droit";
                  }));
    }

    MobEffect effect() {
      return switch (id) {
        case 126 -> WATER_BREATHING;
        case 46, 103 -> SLOW_FALLING;
        case 47, 97 -> INVISIBILITY;
        case 87, 96 -> DAMAGE_BOOST;
        case 88 -> MOVEMENT_SPEED;
        case 94, 111 -> REGENERATION;
        case 95, 102 -> DIG_SPEED;
        case 40, 106 -> DAMAGE_RESISTANCE;
        case 105 -> FIRE_RESISTANCE;
        case 109 -> GLOWING;
        case 110 -> LUCK;
        case 89 -> ABSORPTION;
        default -> NIGHT_VISION;
      };
    }

    public ItemStack finishUsingItem(ItemStack s, Level w, LivingEntity entity) {
      if (entity instanceof ServerPlayer p) {
        var a = Pass.player(p);
        if (id == 101) {
          long end = Math.max(a.e.now, a.profile.getLong("boost"));
          a.profile.putLong("boost", end + 900000);
          p.sendSystemMessage(
              Component.literal("§dPass • XP doublée pendant 15 minutes supplémentaires"));
        } else if (id == 45) a.profile.putBoolean("extended", true);
        else p.addEffect(new MobEffectInstance(effect(), 3600, id == 96 || id == 95 ? 1 : 0));
        if (!p.isCreative()) s.shrink(1);
        progress(p, "use", this, 0);
      }
      return s;
    }

    public InteractionResult interactLivingEntity(
        ItemStack s, Player p, LivingEntity target, InteractionHand hand) {
      if (id != 49 || !(target instanceof TamableAnimal pet) || pet.isTame())
        return InteractionResult.PASS;
      if (!p.level().isClientSide) {
        pet.tame(p);
        if (!p.isCreative()) s.shrink(1);
        progress(p, "use", this, 0);
      }
      return InteractionResult.sidedSuccess(p.level().isClientSide);
    }

    public InteractionResultHolder<ItemStack> use(Level w, Player p, InteractionHand h) {
      var s = p.getItemInHand(h);
      if (id == 49) return InteractionResultHolder.pass(s);
      if (drink(id)) {
        if (id == 45
            && p instanceof ServerPlayer sp
            && Pass.player(sp).profile.getBoolean("extended")) {
          p.sendSystemMessage(Component.literal("Sac déjà agrandi"));
          return InteractionResultHolder.fail(s);
        }
        p.startUsingItem(h);
        return InteractionResultHolder.consume(s);
      }
      if (p instanceof ServerPlayer sp) {
        int cd = 500;
        if (id == 38) {
          var acc = Pass.player(sp).profile;
          boolean big = acc.getBoolean("extended");
          SimpleContainer bag =
              new SimpleContainer(big ? 54 : 27) {
                public void setChanged() {
                  super.setChanged();
                  var n = new CompoundTag();
                  for (int k = 0; k < getContainerSize(); k++)
                    if (!getItem(k).isEmpty()) n.put("" + k, Economy.stack(getItem(k)));
                  acc.put("pack", n);
                  sp.getServer()
                      .overworld()
                      .getDataStorage()
                      .get(Economy.Data::new, "starling_market")
                      .setDirty();
                }
              };
          var saved = acc.getCompound("pack");
          for (int k = 0; k < bag.getContainerSize(); k++)
            if (saved.contains("" + k)) bag.setItem(k, ItemStack.of(saved.getCompound("" + k)));
          sp.openMenu(
              new SimpleMenuProvider(
                  (i, inv, pl) ->
                      big ? ChestMenu.sixRows(i, inv, bag) : ChestMenu.threeRows(i, inv, bag),
                  s.getHoverName()));
          cd = 10;
        } else if (id == 104) {
          var pos = w.getSharedSpawnPos();
          p.sendSystemMessage(Component.literal("Point d’apparition • " + pos.toShortString()));
          cd = 30;
        } else if (id == 90) {
          var hit = p.pick(12, 1, false);
          var v = hit.getLocation().subtract(p.getLookAngle().scale(.8));
          if (!p.randomTeleport(v.x, v.y + .5, v.z, true)) return InteractionResultHolder.fail(s);
          cd = 160;
        } else if (id == 26 || id == 27 || id == 73) {
          for (int k = 0; k < (id == 27 ? 4 : 1); k++) {
            var shot = new Arrow(w, p);
            shot.pickup = AbstractArrow.Pickup.DISALLOWED;
            shot.setBaseDamage(id == 27 ? 2 : 5);
            shot.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 2, id == 27 ? 9 : 1);
            if (id == 26) shot.addEffect(new MobEffectInstance(MOVEMENT_SLOWDOWN, 80, 2));
            w.addFreshEntity(shot);
          }
          cd = id == 27 ? 60 : 25;
        } else if (id == 28 || id == 29 || id == 109) {
          for (var t : w.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(9))) {
            if (id == 28 && t instanceof Player) t.heal(6);
            else if (id != 28 && t instanceof net.minecraft.world.entity.monster.Enemy)
              t.addEffect(new MobEffectInstance(id == 29 ? MOVEMENT_SLOWDOWN : GLOWING, 200, 2));
          }
          w.playSound(
              null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1);
        } else if (id == 50) {
          p.getInventory().placeItemBackInInventory(new ItemStack(Items.COOKIE, 3));
          cd = 6000;
        } else p.addEffect(new MobEffectInstance(effect(), 350, 0));
        progress(p, "use", this, 0);
        p.getCooldowns().addCooldown(this, cd);
      }
      return InteractionResultHolder.sidedSuccess(s, w.isClientSide);
    }
  }
}
