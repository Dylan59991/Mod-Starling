package fr.starling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LightLayer;

final class FieldPets {
  static final int CRAB = 119, CHAMELEON = 120, AXOLOTL = 121, FIREFLY = 122;
  static final String[] TALENTS = {
    "Plage • 5 fragments pour une clé commune",
    "Mémorise les teintes de cinq biomes",
    "Une réserve d’air par plongée",
    "Signale les zones propices aux monstres"
  };

  static void tick(ServerPlayer p, Pets.State state) {
    if (!Pass.valid(p) || state.team.isEmpty()) return;
    var level = p.serverLevel();
    var pos = p.blockPosition();
    for (var pet : state.team) {
      switch (pet.getInt("n")) {
        case CRAB -> {
          if (p.tickCount % 200 != 0
              || !p.onGround()
              || !level.getBiome(pos).is(BiomeTags.IS_BEACH)
              || !level.getBlockState(pos.below()).is(BlockTags.SAND)
              || p.getRandom().nextInt(6) != 0) continue;
          var d = state.d;
          if (level.getGameTime() < d.getLong("nextDig")) continue;
          d.putLong("nextDig", level.getGameTime() + 1200);
          int n = d.getInt("beachPieces") + 1;
          if (n == 5) Crates.key(new Economy(p, "market"), 0, 1);
          d.putInt("beachPieces", n % 5);
          p.displayClientMessage(
              Component.literal(
                  n == 5
                      ? "§6Crabe • Clé commune obtenue"
                      : "§eCrabe • Fragment de clé " + n + "/5"),
              true);
          state.store.setDirty();
        }
        case CHAMELEON -> {
          if (p.tickCount % 40 != 0) continue;
          var biome = level.getBiome(pos);
          String key = biome.unwrapKey().orElseThrow().location().toString();
          var book = Economy.child(pet, "palette");
          if (!book.contains(key) && book.size() < 5) {
            book.putInt(key, biome.value().getGrassColor(pos.getX(), pos.getZ()));
            state.store.setDirty();
          }
          if (book.contains(key) && pet.getInt("tint") != book.getInt(key)) {
            pet.putInt("tint", book.getInt(key));
            state.store.setDirty();
          }
        }
        case AXOLOTL -> {
          if (!p.isUnderWater()
              && p.getAirSupply() >= p.getMaxAirSupply()
              && state.d.getBoolean("rescue")) {
            state.d.remove("rescue");
            state.store.setDirty();
          } else if (p.isUnderWater() && p.getAirSupply() <= 40 && !state.d.getBoolean("rescue")) {
            p.setAirSupply(Math.min(p.getMaxAirSupply(), p.getAirSupply() + 120));
            state.d.putBoolean("rescue", true);
            state.store.setDirty();
            p.displayClientMessage(Component.literal("§bAxolotl • Réserve d’air"), true);
          }
        }
        case FIREFLY -> {
          if (p.tickCount % 40 != 0) continue;
          for (var candidate :
              BlockPos.spiralAround(
                  pos, 5, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.SOUTH)) {
            if (level.hasChunkAt(candidate)
                && level.getMaxLocalRawBrightness(candidate) <= 7
                && level.getBrightness(LightLayer.BLOCK, candidate) == 0
                && level.isEmptyBlock(candidate)
                && level.isEmptyBlock(candidate.above())
                && level.getBlockState(candidate.below()).isSolidRender(level, candidate.below())) {
              level.sendParticles(
                  p,
                  ParticleTypes.END_ROD,
                  false,
                  candidate.getX() + .5,
                  candidate.getY() + .25,
                  candidate.getZ() + .5,
                  6,
                  .25,
                  .2,
                  .25,
                  .01);
              break;
            }
          }
        }
      }
    }
  }
}
