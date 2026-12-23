package co.silicontent.teufel.datagen;

import co.silicontent.teufel.block.ModBlocks;
import co.silicontent.teufel.item.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
		blockModelGenerators.createTrivialCube(ModBlocks.FLUORITE_BLOCK);
		blockModelGenerators.createTrivialCube(ModBlocks.RAW_FLUORITE_BLOCK);
		blockModelGenerators.createTrivialCube(ModBlocks.FLUORITE_ORE);
		blockModelGenerators.createTrivialCube(ModBlocks.DEEPSLATE_FLUORITE_ORE);
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerators) {
		itemModelGenerators.generateFlatItem(ModItems.FLUORITE, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(ModItems.PEACE_ESSENCE, ModelTemplates.FLAT_ITEM);
		itemModelGenerators.generateFlatItem(ModItems.PAIN_ESSENCE, ModelTemplates.FLAT_ITEM);
	}
}
