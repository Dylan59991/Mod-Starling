package fr.starling;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public class Mill extends HorizontalDirectionalBlock implements EntityBlock {
  static final DeferredRegister<BlockEntityType<?>> TYPES =
      DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "starling");
  static final DeferredRegister<MenuType<?>> MENUS =
      DeferredRegister.create(ForgeRegistries.MENU_TYPES, "starling");
  static final RegistryObject<Mill> BLOCK = Starling.BLOCKS.register("windmill", Mill::new);
  static final RegistryObject<BlockEntityType<MillEngine>> ENGINE =
      TYPES.register(
          "windmill", () -> BlockEntityType.Builder.of(MillEngine::new, BLOCK.get()).build(null));
  static final RegistryObject<MenuType<MillMenu>> MENU =
      MENUS.register("windmill", () -> new MenuType<>(MillMenu::new, FeatureFlags.DEFAULT_FLAGS));

  static void register(IEventBus bus) {
    TYPES.register(bus);
    MENUS.register(bus);
    Milling.register(bus);
    Starling.items.put(
        "windmill",
        Starling.ITEMS.register(
            "windmill", () -> new BlockItem(BLOCK.get(), new Item.Properties())));
    Starling.items.put(
        "mill_plan",
        Starling.ITEMS.register(
            "mill_plan",
            () ->
                new Item(new Item.Properties().stacksTo(1)) {
                  @Override
                  public InteractionResultHolder<ItemStack> use(
                      Level level, Player player, InteractionHand hand) {
                    var stack = player.getItemInHand(hand);
                    if (player instanceof ServerPlayer p && !p.isSpectator()) {
                      if (CraftMastery.warn(p, stack)) return InteractionResultHolder.fail(stack);
                      // Do not load a chunk or grant remote inventory access.
                      for (var pos : BlockPos.withinManhattan(p.blockPosition(), 8, 8, 8)) {
                        if (level.hasChunkAt(pos)
                            && level.getBlockEntity(pos) instanceof MillEngine engine
                            && engine.stillValid(p)) {
                          p.openMenu(engine);
                          return InteractionResultHolder.consume(stack);
                        }
                      }
                      p.displayClientMessage(
                          Component.literal("Approche-toi du contrôleur du moulin (8 blocs)."),
                          true);
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                  }
                }));
    for (String id :
        List.of(
            "iron_gear",
            "drive_shaft",
            "millstone",
            "machine_oil",
            "repair_kit",
            "raw_salt",
            "fine_salt",
            "wheat_flour",
            "corn_flour",
            "barley_flour",
            "rice_flour",
            "cocoa_powder",
            "coal_powder",
            "dough")) {
      Starling.items.put(id, Starling.ITEMS.register(id, () -> new Item(new Item.Properties())));
    }
    for (String id : List.of("corn", "barley", "rice")) {
      var crop =
          Starling.BLOCKS.register(
              id,
              () ->
                  new CropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)) {
                    protected ItemLike getBaseSeedId() {
                      return item(id);
                    }
                  });
      Starling.items.put(
          id,
          Starling.ITEMS.register(
              id, () -> new ItemNameBlockItem(crop.get(), new Item.Properties())));
    }
  }

  static Item item(String id) {
    return Starling.items.get(id).get();
  }

  Mill() {
    super(
        BlockBehaviour.Properties.copy(Blocks.REINFORCED_DEEPSLATE)
            .strength(-1, 3600000)
            .noLootTable()
            .noOcclusion()
            .lightLevel(s -> 10));
    registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
  }

  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
    // The template installs the controller. No portable copies, including in creative.
    if (ctx.getPlayer() instanceof ServerPlayer p)
      p.displayClientMessage(
          Component.literal("§6Le contrôleur est fixé au moulin arcanique."), true);
    return null;
  }

  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  public BlockState mirror(BlockState state, Mirror mirror) {
    return rotate(state, mirror.getRotation(state.getValue(FACING)));
  }

  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new MillEngine(pos, state);
  }

  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level level, BlockState state, BlockEntityType<T> type) {
    return level.isClientSide || type != ENGINE.get()
        ? null
        : (l, p, s, be) -> ((MillEngine) be).tick();
  }

  public InteractionResult use(
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    if (player instanceof ServerPlayer p
        && level.getBlockEntity(pos) instanceof MillEngine engine
        && !p.isSpectator()) {
      p.openMenu(engine);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }

  public void onRemove(BlockState old, Level level, BlockPos pos, BlockState next, boolean moving) {
    if (!old.is(next.getBlock()) && level.getBlockEntity(pos) instanceof MillEngine engine)
      Containers.dropContents(level, pos, engine);
    super.onRemove(old, level, pos, next, moving);
  }
}
