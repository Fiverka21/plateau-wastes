package plateau.wastes;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Plateauwastes.MODID)
public class Plateauwastes {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "plateauwastes";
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
    }
}
