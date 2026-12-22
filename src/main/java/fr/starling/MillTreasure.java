package fr.starling;

import com.google.gson.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

/** A single roll emits one legal stack. Vanilla shuffles the 27 stacks and persists them. */
final class MillTreasure extends LootPoolSingletonContainer {
  static final DeferredRegister<LootPoolEntryType> TYPES =
      DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, "starling");
  static final RegistryObject<LootPoolEntryType> TYPE =
      TYPES.register("mill_item", () -> new LootPoolEntryType(new Codec()));
  static final String CRATE = "windmill_crate";

  static void register(IEventBus bus) {
    TYPES.register(bus);
    Starling.items.put(
        CRATE,
        Starling.ITEMS.register(
            CRATE,
            () ->
                new Item(new Item.Properties()) {
                  @Override
                  public InteractionResultHolder<ItemStack> use(
                      Level world, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (player instanceof ServerPlayer p && !p.isSpectator() && stack.is(this)) {
                      int kind = p.getRandom().nextInt(Crates.types.length);
                      Crates.key(new Economy(p, "market"), kind, 1);
                      stack.shrink(1);
                      p.sendSystemMessage(
                          Component.literal("§6Caisse du meunier • +1 clé " + Crates.types[kind]));
                      Crates.open(p, "crates");
                    }
                    return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
                  }
                }));
  }

  // Existing 0.23 structures had empty barrels. Never overwrite a player's stored items.
  static void seed(ServerLevel level, BlockPos pos) {
    if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel
        && !barrel.saveWithoutMetadata().contains("LootTable")
        && barrel.isEmpty()) {
      barrel.setLootTable(
          new ResourceLocation("starling", "chests/windmill"),
          net.minecraft.util.Mth.getSeed(pos) ^ level.getSeed());
      barrel.setChanged();
    }
  }

  static void migrate(MillEngine engine, ServerLevel world) {
    var anchor = engine.getBlockPos();
    var site = MillSites.at(world, anchor);
    if (site == null || !site.anchor().equals(anchor)) return;
    var right = site.front().getClockWise();
    var positions = new ArrayList<BlockPos>();
    for (int y : new int[] {-6, 0, 6, 12})
      for (int x : new int[] {-2, 2})
        positions.add(anchor.relative(site.front()).relative(right, x).above(y));
    if (engine.stage >= 2) positions.add(anchor.relative(right, 3));
    if (!positions.stream().allMatch(world::hasChunkAt)) return;
    positions.forEach(pos -> seed(world, pos));
    engine.lootVersion = 1;
    engine.setChanged();
  }

  final String group;
  final int min, max;

  MillTreasure(
      String group,
      int min,
      int max,
      int weight,
      int quality,
      LootItemCondition[] conditions,
      LootItemFunction[] functions) {
    super(weight, quality, conditions, functions);
    this.group = group;
    this.min = min;
    this.max = max;
    if (min < 1
        || max < min
        || max > 64
        || !Set.of("all", "lucky_blocks", "pet_eggs", "crates", "village").contains(group))
      throw new JsonSyntaxException("Invalid mill loot group or count: " + group);
  }

  public LootPoolEntryType getType() {
    return TYPE.get();
  }

  static List<Item> available(Level level) {
    return ForgeRegistries.ITEMS.getValues().stream()
        .filter(i -> i != Items.AIR && i.isEnabled(level.enabledFeatures()))
        .sorted(Comparator.comparing(i -> ForgeRegistries.ITEMS.getKey(i).toString()))
        .toList();
  }

  private List<Item> pool;
  private net.minecraft.world.flag.FeatureFlagSet features;

  protected void createItemStack(Consumer<ItemStack> out, LootContext context) {
    var random = context.getRandom();
    ItemStack stack =
        switch (group) {
          case "lucky_blocks" -> LuckyContent.block(random.nextInt(20));
          case "pet_eggs" -> Pets.egg(Crates.eggs[random.nextInt(Crates.eggs.length)], 1);
          case "crates" -> new ItemStack(Mill.item(CRATE));
          case "village" ->
              new ItemStack(
                  Mill.item(
                      MillLoot.ITEMS.get(
                          random.nextIntBetweenInclusive(
                              MillLoot.VILLAGE, MillLoot.ITEMS.size() - 1))));
          default -> {
            if (pool == null || !context.getLevel().enabledFeatures().equals(features)) {
              pool = available(context.getLevel());
              features = context.getLevel().enabledFeatures();
            }
            yield new ItemStack(pool.get(random.nextInt(pool.size())));
          }
        };
    int limit = Math.min(stack.getMaxStackSize(), max);
    stack.setCount(random.nextIntBetweenInclusive(Math.min(min, limit), limit));
    out.accept(stack);
  }

  static final class Codec extends LootPoolSingletonContainer.Serializer<MillTreasure> {
    public void serializeCustom(JsonObject json, MillTreasure e, JsonSerializationContext context) {
      super.serializeCustom(json, e, context);
      json.addProperty("group", e.group);
      json.addProperty("min", e.min);
      json.addProperty("max", e.max);
    }

    protected MillTreasure deserialize(
        JsonObject json,
        JsonDeserializationContext context,
        int weight,
        int quality,
        LootItemCondition[] conditions,
        LootItemFunction[] functions) {
      return new MillTreasure(
          GsonHelper.getAsString(json, "group"),
          GsonHelper.getAsInt(json, "min"),
          GsonHelper.getAsInt(json, "max"),
          weight,
          quality,
          conditions,
          functions);
    }
  }
}
