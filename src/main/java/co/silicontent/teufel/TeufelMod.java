package co.silicontent.teufel;

import co.silicontent.teufel.item.ModItems;
import co.silicontent.teufel.itemtab.ModCreativeModeTabs;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TeufelMod implements ModInitializer {
	public static final String MOD_ID = "teufel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModCreativeModeTabs.registerModCreativeModeTabs();
		ModItems.registerModItems();
	}

	/**
	 * Generates an identifier for mod components in the format {@code MOD_ID:component_name}. For example,
	 * passing in {@code "diamond"} with a vanilla Minecraft MOD_ID would return an identifier of
	 * {@code minecraft:diamond}.
	 * @param path the string path or name to be used in the identifier
	 * @return an {@link net.minecraft.resources.Identifier} in the format {@code MOD_ID:path} for registration and other stuff
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
