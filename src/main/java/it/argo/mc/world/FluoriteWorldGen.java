package it.argo.mc.world;

import it.argo.mc.FluoriteMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;

public class FluoriteWorldGen {

    // Keys referencing the data-driven feature JSON files
    public static final RegistryKey<net.minecraft.world.gen.feature.ConfiguredFeature<?, ?>> FLUORITE_ORE_CONFIGURED =
            RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, Identifier.of(FluoriteMod.MOD_ID, "fluorite_ore"));

    public static final RegistryKey<net.minecraft.world.gen.feature.PlacedFeature> FLUORITE_ORE_PLACED =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(FluoriteMod.MOD_ID, "fluorite_ore"));

    public static void register() {
        // Add the placed feature to all Overworld biomes in the underground ores step
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.UNDERGROUND_ORES,
                FLUORITE_ORE_PLACED
        );
    }
}
