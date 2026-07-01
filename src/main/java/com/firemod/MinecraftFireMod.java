package com.firemod;

import com.firemod.event.FireEventHandler;
import com.firemod.fire.CharTransformation;
import com.firemod.registry.ModBlockEntities;
import com.firemod.registry.ModBlocks;
import com.firemod.registry.ModItems;
import com.firemod.registry.ModParticles;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinecraftFireMod implements ModInitializer {
	public static final String MOD_ID = "minecraftfiremod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		ModBlockEntities.register();
		ModParticles.register();
		CharTransformation.init();
		FireEventHandler.register();

		LOGGER.info("MinecraftFireMod initialized — realistic fire enabled");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
