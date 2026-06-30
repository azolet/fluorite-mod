package it.argo.mc;

import it.argo.mc.block.FluoriteOreBlock;
import it.argo.mc.world.FluoriteWorldGen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FluoriteMod implements ModInitializer {
	public static final String MOD_ID = "fluorite";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier FLUORITE_ORE_BLOCK_ID = Identifier.of(MOD_ID, "fluorite_ore_block");
    public static final RegistryKey<Block> FLUORITE_ORE_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, FLUORITE_ORE_BLOCK_ID);
    public static final RegistryKey<Item> FLUORITE_ORE_BLOCK_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, FLUORITE_ORE_BLOCK_ID);

    public static final Identifier PURE_FLUORITE_BLOCK_ID = Identifier.of(MOD_ID, "pure_fluorite_block");
    public static final RegistryKey<Block> PURE_FLUORITE_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, PURE_FLUORITE_BLOCK_ID);
    public static final RegistryKey<Item> PURE_FLUORITE_BLOCK_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, PURE_FLUORITE_BLOCK_ID);

    public static final Identifier FLUORITE_DUST_ID = Identifier.of(MOD_ID, "fluorite_dust");
    public static final RegistryKey<Item> FLUORITE_DUST_KEY = RegistryKey.of(RegistryKeys.ITEM, FLUORITE_DUST_ID);

    public static final SimpleParticleType FLUORITE_GLOW = FabricParticleTypes.simple();

    public static final Block FLUORITE_ORE_BLOCK = new FluoriteOreBlock(AbstractBlock.Settings.copy(Blocks.STONE)
            .registryKey(FLUORITE_ORE_BLOCK_KEY)
            .strength(3.0f, 3.0f)
            .requiresTool()
            .ticksRandomly()
            .luminance(state -> state.get(FluoriteOreBlock.LIT) ? 7 : 0));

    public static final Block PURE_FLUORITE_BLOCK = new Block(AbstractBlock.Settings.copy(Blocks.STONE)
            .registryKey(PURE_FLUORITE_BLOCK_KEY)
            .strength(5.0f, 6.0f) // Harder than ore
            .requiresTool()
            .luminance(state -> 15)); // Always max lit

    public static final Item FLUORITE_DUST = new Item(new Item.Settings().registryKey(FLUORITE_DUST_KEY));

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Fluorite Mod...");

        Registry.register(Registries.BLOCK, FLUORITE_ORE_BLOCK_ID, FLUORITE_ORE_BLOCK);
        Registry.register(Registries.ITEM, FLUORITE_ORE_BLOCK_ID, new BlockItem(FLUORITE_ORE_BLOCK, new Item.Settings().registryKey(FLUORITE_ORE_BLOCK_ITEM_KEY).useBlockPrefixedTranslationKey()));
        
        Registry.register(Registries.BLOCK, PURE_FLUORITE_BLOCK_ID, PURE_FLUORITE_BLOCK);
        Registry.register(Registries.ITEM, PURE_FLUORITE_BLOCK_ID, new BlockItem(PURE_FLUORITE_BLOCK, new Item.Settings().registryKey(PURE_FLUORITE_BLOCK_ITEM_KEY).useBlockPrefixedTranslationKey()));
        
        Registry.register(Registries.ITEM, FLUORITE_DUST_ID, FLUORITE_DUST);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(MOD_ID, "fluorite_glow"), FLUORITE_GLOW);

        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.item.ItemGroups.INGREDIENTS)
                .register(content -> {
                    content.add(FLUORITE_DUST);
                });

        FluoriteWorldGen.register();
	}
}