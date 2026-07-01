package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import com.firemod.block.CharredWoodBlock;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class CharredBlockRegistry {
	private static final Map<Block, Block> SOURCE_TO_CHAR = new HashMap<>();
	private static final Map<Block, Block> CHAR_TO_SOURCE = new HashMap<>();
	private static boolean bootstrapped;

	private CharredBlockRegistry() {
	}

	public static void bootstrap() {
		if (bootstrapped) {
			return;
		}
		bootstrapped = true;
		MinecraftFireMod.LOGGER.info("Loading charred block registry...");

		try (var reader = new InputStreamReader(
			MinecraftFireMod.class.getClassLoader().getResourceAsStream("data/minecraftfiremod/charred_registry.json"),
			StandardCharsets.UTF_8
		)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			JsonArray entries = root.getAsJsonArray("entries");
			for (var element : entries) {
				JsonObject entry = element.getAsJsonObject();
				String sourcePath = entry.get("source").getAsString();
				String charName = entry.get("charred").getAsString();
				ResourceLocation sourceId = ResourceLocation.withDefaultNamespace(sourcePath);
				Block source = BuiltInRegistries.BLOCK.get(sourceId);
				if (source == null || source.defaultBlockState().isAir()) {
					continue;
				}
				Block charred = Registry.register(
					BuiltInRegistries.BLOCK,
					MinecraftFireMod.id(charName),
					new CharredWoodBlock(BlockBehaviour.Properties.of()
						.mapColor(MapColor.COLOR_BLACK)
						.strength(1.5f, 2.0f)
						.sound(SoundType.WOOD)
						.ignitedByLava())
				);
				Registry.register(
					BuiltInRegistries.ITEM,
					MinecraftFireMod.id(charName),
					new BlockItem(charred, new Item.Properties())
				);
				SOURCE_TO_CHAR.put(source, charred);
				CHAR_TO_SOURCE.put(charred, source);
			}
			MinecraftFireMod.LOGGER.info("Registered {} charred block variants", SOURCE_TO_CHAR.size());
		} catch (Exception exception) {
			throw new IllegalStateException("Failed to load charred block registry", exception);
		}
	}

	public static Block getCharredBlock(Block source) {
		return SOURCE_TO_CHAR.get(source);
	}

	public static Block getSourceBlock(Block charred) {
		return CHAR_TO_SOURCE.get(charred);
	}

	public static Map<Block, Block> sourceToCharMap() {
		return Collections.unmodifiableMap(SOURCE_TO_CHAR);
	}
}
