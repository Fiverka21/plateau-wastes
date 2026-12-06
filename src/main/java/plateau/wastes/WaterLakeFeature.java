package plateau.wastes;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.LakeFeature;

/** A lake feature that avoids neighboring biome lookups during world generation. */
public final class WaterLakeFeature extends Feature<LakeFeature.Configuration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public WaterLakeFeature(Codec<LakeFeature.Configuration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<LakeFeature.Configuration> context) {
        BlockPos origin = context.origin();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        LakeFeature.Configuration configuration = context.config();

        if (origin.getY() <= level.getMinBuildHeight() + 4) {
            return false;
        }

        BlockPos lakeOrigin = origin.below(4);
        boolean[] lakeShape = new boolean[2048];
        int ellipsoids = random.nextInt(4) + 4;

        for (int i = 0; i < ellipsoids; i++) {
            double xSize = random.nextDouble() * 6.0 + 3.0;
            double ySize = random.nextDouble() * 4.0 + 2.0;
            double zSize = random.nextDouble() * 6.0 + 3.0;
            double xCenter = random.nextDouble() * (16.0 - xSize - 2.0) + 1.0 + xSize / 2.0;
            double yCenter = random.nextDouble() * (8.0 - ySize - 4.0) + 2.0 + ySize / 2.0;
            double zCenter = random.nextDouble() * (16.0 - zSize - 2.0) + 1.0 + zSize / 2.0;

            for (int x = 1; x < 15; x++) {
                for (int z = 1; z < 15; z++) {
                    for (int y = 1; y < 7; y++) {
                        double normalizedX = (x - xCenter) / (xSize / 2.0);
                        double normalizedY = (y - yCenter) / (ySize / 2.0);
                        double normalizedZ = (z - zCenter) / (zSize / 2.0);
                        if (normalizedX * normalizedX + normalizedY * normalizedY + normalizedZ * normalizedZ < 1.0) {
                            lakeShape[(x * 16 + z) * 8 + y] = true;
                        }
                    }
                }
            }
        }

        BlockState fluid = configuration.fluid().getState(random, lakeOrigin);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (isBoundary(lakeShape, x, z, y)) {
                        BlockState existing = level.getBlockState(lakeOrigin.offset(x, y, z));
                        if (y >= 4 && existing.liquid()) {
                            return false;
                        }
                        if (y < 4 && !existing.isSolid() && existing != fluid) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (lakeShape[(x * 16 + z) * 8 + y]) {
                        BlockPos position = lakeOrigin.offset(x, y, z);
                        if (canReplace(level.getBlockState(position))) {
                            boolean aboveFluid = y >= 4;
                            level.setBlock(position, aboveFluid ? AIR : fluid, 2);
                            if (aboveFluid) {
                                level.scheduleTick(position, AIR.getBlock(), 0);
                                markAboveForPostProcessing(level, position);
                            }
                        }
                    }
                }
            }
        }

        BlockState barrier = configuration.barrier().getState(random, lakeOrigin);
        if (!barrier.isAir()) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = 0; y < 8; y++) {
                        if (isBoundary(lakeShape, x, z, y) && (y < 4 || random.nextInt(2) != 0)) {
                            BlockPos position = lakeOrigin.offset(x, y, z);
                            BlockState existing = level.getBlockState(position);
                            if (existing.isSolid() && !existing.is(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)) {
                                level.setBlock(position, barrier, 2);
                                markAboveForPostProcessing(level, position);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }

    private static boolean isBoundary(boolean[] shape, int x, int z, int y) {
        return !shape[(x * 16 + z) * 8 + y]
            && (x < 15 && shape[((x + 1) * 16 + z) * 8 + y]
                || x > 0 && shape[((x - 1) * 16 + z) * 8 + y]
                || z < 15 && shape[(x * 16 + z + 1) * 8 + y]
                || z > 0 && shape[(x * 16 + z - 1) * 8 + y]
                || y < 7 && shape[(x * 16 + z) * 8 + y + 1]
                || y > 0 && shape[(x * 16 + z) * 8 + y - 1]);
    }

    private static boolean canReplace(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }
}
