package plateau.wastes;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class DeadTreeFeature extends Feature<NoneFeatureConfiguration> {
    private final int minHeight;
    private final int maxHeight;
    private final int minLeaves;
    private final int maxLeaves;

    public DeadTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        this(codec, 1, 4, 1, 3);
    }

    public DeadTreeFeature(Codec<NoneFeatureConfiguration> codec, int minHeight, int maxHeight, int minLeaves, int maxLeaves) {
        super(codec);
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.minLeaves = minLeaves;
        this.maxLeaves = maxLeaves;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int height = random.nextInt(maxHeight - minHeight + 1) + minHeight;
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();

        for (int y = 0; y < height; y++) {
            BlockPos position = origin.above(y);
            if (!level.getBlockState(position).isAir()) {
                return false;
            }
            level.setBlock(position, log, 2);
        }

        int leafCount = random.nextInt(maxLeaves - minLeaves + 1) + minLeaves;
        BlockPos top = origin.above(height - 1);
        for (int i = 0; i < leafCount; i++) {
            BlockPos position = top.offset(random.nextInt(3) - 1, random.nextInt(2), random.nextInt(3) - 1);
            if (level.getBlockState(position).isAir()) {
                level.setBlock(position, leaves, 2);
            }
        }

        return true;
    }
}
