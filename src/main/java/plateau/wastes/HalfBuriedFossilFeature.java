package plateau.wastes;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class HalfBuriedFossilFeature extends Feature<NoneFeatureConfiguration> {
    private static final List<ResourceLocation> STRUCTURES = List.of(
        ResourceLocation.withDefaultNamespace("fossil/spine_1"),
        ResourceLocation.withDefaultNamespace("fossil/spine_2"),
        ResourceLocation.withDefaultNamespace("fossil/spine_3"),
        ResourceLocation.withDefaultNamespace("fossil/spine_4"),
        ResourceLocation.withDefaultNamespace("fossil/skull_1"),
        ResourceLocation.withDefaultNamespace("fossil/skull_2"),
        ResourceLocation.withDefaultNamespace("fossil/skull_3"),
        ResourceLocation.withDefaultNamespace("fossil/skull_4")
    );

    public HalfBuriedFossilFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        ResourceLocation structureId = STRUCTURES.get(random.nextInt(STRUCTURES.size()));
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(structureId);
        if (template.isEmpty()) {
            return false;
        }
        Rotation rotation = Rotation.getRandom(random);
        Vec3i size = template.get().getSize(rotation);
        BlockPos surface = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, context.origin());
        BlockPos position = surface.below(Math.max(1, size.getY() / 2));
        StructurePlaceSettings settings = new StructurePlaceSettings()
            .setRotation(rotation)
            .setRandom(random)
            .addProcessor(new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE));

        return template.get().placeInWorld(level, position, position, settings, random, 4);
    }
}
