package it.argo.mc;

import it.argo.mc.block.FluoriteBlock;
import it.argo.mc.world.FluoriteWorldGen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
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

    public static final Identifier FLUORITE_BLOCK_ID = Identifier.of(MOD_ID, "fluorite_block");
    public static final RegistryKey<Block> FLUORITE_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, FLUORITE_BLOCK_ID);
    public static final RegistryKey<Item> FLUORITE_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, FLUORITE_BLOCK_ID);

    public static final Block FLUORITE_BLOCK = new FluoriteBlock(AbstractBlock.Settings.copy(Blocks.STONE)
            .registryKey(FLUORITE_BLOCK_KEY)
            .ticksRandomly()
            .luminance(state -> state.get(FluoriteBlock.LIT) ? 7 : 0));

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Fluorite Mod...");

        Registry.register(Registries.BLOCK, FLUORITE_BLOCK_ID, FLUORITE_BLOCK);
        Registry.register(Registries.ITEM, FLUORITE_BLOCK_ID, new BlockItem(FLUORITE_BLOCK, new Item.Settings().registryKey(FLUORITE_ITEM_KEY).useBlockPrefixedTranslationKey()));

        FluoriteWorldGen.register();
	}
}