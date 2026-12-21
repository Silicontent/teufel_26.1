package co.silicontent.teufel.block;

import co.silicontent.teufel.TeufelMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ModBlocks {
	public static final Block FLUORITE_BLOCK = registerBlock("fluorite_block",
			properties -> new Block(properties
					.strength(4f)
					.requiresCorrectToolForDrops()
					.sound(SoundType.AMETHYST)));

	public static final Block RAW_FLUORITE_BLOCK = registerBlock("raw_fluorite_block",
			properties -> new Block(properties
					.strength(3f)
					.requiresCorrectToolForDrops()));

	public static final Block FLUORITE_ORE = registerBlock("fluorite_ore",
			properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties
					.strength(3f)
					.requiresCorrectToolForDrops()
					.sound(SoundType.STONE)));

	public static final Block DEEPSLATE_FLUORITE_ORE = registerBlock("deepslate_fluorite_ore",
			properties -> new DropExperienceBlock(UniformInt.of(3, 6), properties
					.strength(4f)
					.requiresCorrectToolForDrops()
					.sound(SoundType.DEEPSLATE)));


	/**
	 * Using some name and predetermined properties, register a modded block with Minecraft.
	 * @param name the ID of the block, as used in commands and with advanced tooltips active
	 * @param function the properties and functions of the block, such as blast resistance and breaking requirements
	 * @return the registered {@link net.minecraft.world.level.block.Block} object
	 */
	private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
		Identifier id = TeufelMod.id(name);
		// create a block with the provided functions/properties
		Block block = function.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id)));
		// register the item for the block, so that it can be placed down and seen in the inventory
		registerBlockItem(name, block);
		// register the actual block
		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	/**
	 * Helper method to generate and register an item corresponding to a block. This allows the block to
	 * appear in the inventory and be placed down.
	 * @param name the ID of the block item
	 * @param block the {@link net.minecraft.world.level.block.Block} to have an item created for it
	 */
	private static void registerBlockItem(String name, Block block) {
		Identifier id = TeufelMod.id(name);
		// useBlockDescriptionPrefix() specifies that "block.teufel.thing" is used as our identifier in places like
		// lang files, rather than "item.teufel.thing"
		Registry.register(
				BuiltInRegistries.ITEM, id,
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))));
	}

	public static void registerModBlocks() {
		TeufelMod.LOGGER.info("Registering blocks for " + TeufelMod.MOD_ID);
	}
}
