package fr.starling;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

final class TownHall extends HorizontalDirectionalBlock implements EntityBlock {
  static final RegistryObject<TownHall> BLOCK =
      Starling.BLOCKS.register("town_hall", TownHall::new);
  static final RegistryObject<BlockEntityType<Town>> TYPE =
      Mill.TYPES.register(
          "town_hall", () -> BlockEntityType.Builder.of(Town::new, BLOCK.get()).build(null));

  static void register(IEventBus bus) {
    bus.addListener(
        (EntityAttributeCreationEvent e) -> {
          e.put(Townsfolk.TYPE.get(), Townsfolk.attributes());
          e.put(SiegeLord.TYPE.get(), SiegeLord.attributes());
        });
    Townsfolk.init();
    SiegeLord.init();
  }

  TownHall() {
    super(
        BlockBehaviour.Properties.copy(Blocks.REINFORCED_DEEPSLATE)
            .strength(-1, 3600000)
            .noLootTable()
            .lightLevel(s -> 12));
  }

  public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
    return new Town(pos, s);
  }

  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
    b.add(FACING);
  }

  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level w, BlockState s, BlockEntityType<T> type) {
    return w.isClientSide || type != TYPE.get()
        ? null
        : (level, pos, state, be) -> ((Town) be).tick();
  }

  public InteractionResult use(
      BlockState state,
      Level w,
      BlockPos pos,
      Player who,
      InteractionHand hand,
      BlockHitResult hit) {
    if (who instanceof ServerPlayer p
        && !p.isSpectator()
        && w.getBlockEntity(pos) instanceof Town town) {
      var held = p.getItemInHand(hand);
      if (held.getItem() instanceof VillageItem item) item.supply(town, p, held);
      else town.open(p, null, 0, "");
    }
    return InteractionResult.sidedSuccess(w.isClientSide);
  }
}
