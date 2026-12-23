package co.silicontent.teufel.itemtab;

import co.silicontent.teufel.TeufelMod;
import co.silicontent.teufel.block.ModBlocks;
import co.silicontent.teufel.item.ModItems;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeModeTabs {
	public static final CreativeModeTab FLUORITE_ITEM_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			TeufelMod.id("fluorite_items"),
			FabricCreativeModeTab.builder()
					.icon(() -> new ItemStack(ModItems.FLUORITE))
					.title(Component.translatable("tab.teufel.fluorite_items"))
					.displayItems((parameters, output) -> {
						output.accept(ModItems.FLUORITE);
						output.accept(ModItems.PEACE_ESSENCE);
						output.accept(ModItems.PAIN_ESSENCE);
					}).build());

	public static final CreativeModeTab FLUORITE_BLOCK_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			TeufelMod.id("fluorite_blocks"),
			FabricCreativeModeTab.builder()
					.icon(() -> new ItemStack(ModBlocks.FLUORITE_BLOCK))
					.title(Component.translatable("tab.teufel.fluorite_blocks"))
					.displayItems((parameters, output) -> {
						output.accept(ModBlocks.FLUORITE_BLOCK);
						output.accept(ModBlocks.RAW_FLUORITE_BLOCK);
						output.accept(ModBlocks.FLUORITE_ORE);
						output.accept(ModBlocks.DEEPSLATE_FLUORITE_ORE);
					}).build());

	public static void registerModCreativeModeTabs() {
		TeufelMod.LOGGER.info("Registering creative mode tabs for " + TeufelMod.MOD_ID);
	}
}
