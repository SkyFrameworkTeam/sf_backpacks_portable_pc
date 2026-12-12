package com.skyframework.backpacksportablepc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeContainer;
import com.skyframework.backpacksportablepc.upgrade.PortablePcUpgradeWrapper;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Común a Fabric y NeoForge. */
public final class PortablePcMod {

	public static final String MOD_ID = "sf_backpacks_portable_pc";
	public static final String BASE_MOD = "sophisticatedbackpacks";
	public static final ResourceKey<CreativeModeTab> BASE_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(BASE_MOD, "main"));
	/** La mejora va en la pestaña creativa justo después de esta. */
	public static final ResourceLocation CREATIVE_ANCHOR = ResourceLocation.fromNamespaceAndPath(BASE_MOD, "smithing_upgrade");
	/** Categoría de controles de Sophisticated Backpacks: la tecla sale junto a "Abrir mochila". */
	public static final String KEY_CATEGORY = "key.category.sophisticatedbackpacks.main";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final ResourceLocation UPGRADE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "portable_pc_upgrade");
	public static Item UPGRADE_ITEM;
	public static final UpgradeContainerType<PortablePcUpgradeWrapper, PortablePcUpgradeContainer> CONTAINER_TYPE =
			new UpgradeContainerType<>(PortablePcUpgradeContainer::new);

	private PortablePcMod() {
	}

	/** config/MOD_ID.json — claves "//..." son comentarios. */
	public static final class Config {
		private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
		private static Config instance = new Config();

		public boolean allowInBattle = false;
		public boolean allowFromPlacedBackpack = true;
		public double placedBackpackRange = 8.0;

		public static Config get() {
			return instance;
		}

		public static void load(Path configDir) {
			Path file = configDir.resolve(MOD_ID + ".json");
			if (!Files.exists(file)) {
				JsonObject root = new JsonObject();
				root.addProperty("//allowInBattle", "Permitir abrir el PC durante un combate Pokémon (el /pc de Cobblemon no lo permite).");
				root.addProperty("allowInBattle", false);
				root.addProperty("//allowFromPlacedBackpack", "Permitir el botón 'Abrir PC' en una mochila colocada en el suelo (el PC se cierra si te alejas).");
				root.addProperty("allowFromPlacedBackpack", true);
				root.addProperty("//placedBackpackRange", "Distancia máxima (bloques) a la que puedes alejarte de la mochila colocada con el PC abierto.");
				root.addProperty("placedBackpackRange", 8.0);
				try {
					Files.createDirectories(configDir);
					Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
				} catch (IOException e) {
					LOGGER.error("No se pudo crear {}", file, e);
				}
			}
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				Config loaded = GSON.fromJson(reader, Config.class);
				instance = loaded != null ? loaded : new Config();
			} catch (IOException | RuntimeException e) {
				LOGGER.error("No se pudo leer {}, valores por defecto", file, e);
				instance = new Config();
			}
			if (!(instance.placedBackpackRange > 0)) {
				instance.placedBackpackRange = 8.0;
			}
		}
	}
}
