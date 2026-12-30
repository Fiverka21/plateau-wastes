package plateau.wastes;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.PlayerRespawnLogic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Plateauwastes.MODID)
public class Plateauwastes {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "plateauwastes";
    private static final int MIN_SPAWN_HEIGHT = 192;
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(BuiltInRegistries.FEATURE, MODID);
    public static final DeferredHolder<Feature<?>, WaterLakeFeature> WATER_LAKE = FEATURES.register(
        "water_lake", () -> new WaterLakeFeature(net.minecraft.world.level.levelgen.feature.LakeFeature.Configuration.CODEC)
    );
    public static final DeferredHolder<Feature<?>, HalfBuriedFossilFeature> HALF_BURIED_FOSSIL = FEATURES.register(
        "half_buried_fossil", () -> new HalfBuriedFossilFeature(NoneFeatureConfiguration.CODEC)
    );
    public static final DeferredHolder<Feature<?>, DeadTreeFeature> DEAD_TREE = FEATURES.register(
        "dead_tree", () -> new DeadTreeFeature(NoneFeatureConfiguration.CODEC)
    );
    public static final DeferredHolder<Feature<?>, DeadTreeFeature> LARGE_DEAD_TREE = FEATURES.register(
        "large_dead_tree", () -> new DeadTreeFeature(NoneFeatureConfiguration.CODEC, 5, 9, 2, 5)
    );

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Plateauwastes(IEventBus modEventBus, ModContainer modContainer) {
        FEATURES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(Plateauwastes::createSpawnPosition);
        NeoForge.EVENT_BUS.addListener(Plateauwastes::fixLoadedSpawnPosition);
    }

    private static void createSpawnPosition(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        BlockPos climateSpawn = level.getChunkSource().randomState().sampler().findSpawnPosition();
        BlockPos spawn = findSpawnPosition(level, climateSpawn);
        setSpawnPosition(level, event.getSettings(), spawn);
        event.setCanceled(true);
    }

    private static void fixLoadedSpawnPosition(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)
            || !level.dimension().equals(Level.OVERWORLD)
        ) {
            return;
        }

        setSpawnRadius(level);
        if (level.getSharedSpawnPos().getY() >= MIN_SPAWN_HEIGHT) {
            return;
        }

        BlockPos climateSpawn = level.getChunkSource().randomState().sampler().findSpawnPosition();
        level.setDefaultSpawnPos(findSpawnPosition(level, climateSpawn), 0.0F);
    }

    private static void setSpawnPosition(ServerLevel level, ServerLevelData levelData, BlockPos spawn) {
        setSpawnRadius(level);
        levelData.setSpawn(spawn, 0.0F);
    }

    private static void setSpawnRadius(ServerLevel level) {
        level.getGameRules().getRule(GameRules.RULE_SPAWN_RADIUS).set(0, level.getServer());
    }

    private static BlockPos findSpawnPosition(ServerLevel level, BlockPos climateSpawn) {
        int climateChunkX = climateSpawn.getX() >> 4;
        int climateChunkZ = climateSpawn.getZ() >> 4;
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();

        for (int radius = 0; radius <= 64; radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (radius != 0 && Math.abs(x) != radius && Math.abs(z) != radius) {
                        continue;
                    }

                    int chunkX = climateChunkX + x;
                    int chunkZ = climateChunkZ + z;
                    int blockX = (chunkX << 4) + 8;
                    int blockZ = (chunkZ << 4) + 8;
                    int baseHeight = generator.getBaseHeight(
                        blockX,
                        blockZ,
                        Heightmap.Types.WORLD_SURFACE_WG,
                        level,
                        randomState
                    );
                    if (baseHeight < MIN_SPAWN_HEIGHT) {
                        continue;
                    }

                    BlockPos spawn = PlayerRespawnLogic.getSpawnPosInChunk(level, new ChunkPos(chunkX, chunkZ));
                    if (spawn != null && spawn.getY() >= MIN_SPAWN_HEIGHT) {
                        return spawn;
                    }
                }
            }
        }

        return climateSpawn.offset(16, MIN_SPAWN_HEIGHT, 16);
    }
}
