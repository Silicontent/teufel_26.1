package co.silicontent.teufel.item;

import co.silicontent.teufel.TeufelMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {
	public static final Item FLUORITE = registerItem("fluorite", Item::new);
	public static final Item PEACE_ESSENCE = registerItem("peace_essence", Item::new);
	public static final Item PAIN_ESSENCE = registerItem("pain_essence", Item::new);


	/**
	 * Using some name and item properties, register an item with Minecraft so that it can appear and
	 * be used in-game.
	 * @param name the simple ID of the item, as used in commands and with advanced tooltips active
	 * @param function the specific properties of the item, if there are any
	 * @return an {@link net.minecraft.world.item.Item} object representing the item once it is registered
	 */
	private static Item registerItem(String name, Function<Item.Properties, Item> function) {
		Identifier id = TeufelMod.id(name);
		return Registry.register(
				BuiltInRegistries.ITEM,
				id,
				function.apply(
						new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))
				)
		);
	}

	public static void registerModItems() {
		TeufelMod.LOGGER.info("Registering items for " + TeufelMod.MOD_ID);

		// add items to VANILLA creative mode tabs
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
			output.accept(FLUORITE);
		});
	}
}