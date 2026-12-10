package dev.preuse.preuseutilities.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import dev.preuse.preuseutilities.sky.CustomSky;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class PreUseConfig {
	public static final float DEFAULT_SCALE = 2.0f;
	public static final float MIN_SCALE = 1.0f;
	public static final float MAX_SCALE = 5.0f;
	public static final float SCALE_STEP = 0.25f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("preuseutilities.json");
	private static final PreUseConfig INSTANCE = new PreUseConfig();

	private boolean enlargeEnabled = true;
	private boolean dropProtectionEnabled = true;
	private String customSky = CustomSky.VANILLA.name();
	private boolean timeOverrideEnabled = false;
	private long timeOverrideTicks = 18000L;
	private Map<String, Float> itemScales = new LinkedHashMap<>();
	private Set<String> blockedItems = new LinkedHashSet<>();

	private transient final Map<Item, Float> scaleCache = new HashMap<>();
	private transient final Set<Item> blockedCache = new HashSet<>();

	private PreUseConfig() {
	}

	public static PreUseConfig get() {
		return INSTANCE;
	}

	public synchronized void load() {
		if (!Files.exists(CONFIG_PATH)) {
			rebuildCaches();
			save();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
			ConfigData data = GSON.fromJson(reader, ConfigData.class);
			if (data != null) {
				this.enlargeEnabled = data.enlargeEnabled;
				this.dropProtectionEnabled = data.dropProtectionEnabled;
				this.customSky = CustomSky.byName(data.customSky).name();
				this.timeOverrideEnabled = data.timeOverrideEnabled;
				this.timeOverrideTicks = clampTimeTicks(data.timeOverrideTicks);
				this.itemScales = data.itemScales != null ? new LinkedHashMap<>(data.itemScales) : new LinkedHashMap<>();
				this.blockedItems = data.blockedItems != null ? new LinkedHashSet<>(data.blockedItems) : new LinkedHashSet<>();
			}
		} catch (IOException | JsonParseException e) {
			PreUseUtilitiesClient.LOGGER.warn("Failed to load config from {}, using defaults", CONFIG_PATH, e);
			this.enlargeEnabled = true;
			this.dropProtectionEnabled = true;
			this.customSky = CustomSky.VANILLA.name();
			this.timeOverrideEnabled = false;
			this.timeOverrideTicks = 18000L;
			this.itemScales = new LinkedHashMap<>();
			this.blockedItems = new LinkedHashSet<>();
		}

		rebuildCaches();
	}

	public synchronized void save() {
		ConfigData data = new ConfigData();
		data.enlargeEnabled = this.enlargeEnabled;
		data.dropProtectionEnabled = this.dropProtectionEnabled;
		data.customSky = CustomSky.byName(this.customSky).name();
		data.timeOverrideEnabled = this.timeOverrideEnabled;
		data.timeOverrideTicks = clampTimeTicks(this.timeOverrideTicks);
		data.itemScales = new LinkedHashMap<>(this.itemScales);
		data.blockedItems = new LinkedHashSet<>(this.blockedItems);

		try {
			Path parent = CONFIG_PATH.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Path tempPath = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");
			try (Writer writer = Files.newBufferedWriter(tempPath, StandardCharsets.UTF_8)) {
				GSON.toJson(data, writer);
			}
			try {
				Files.move(tempPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tempPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			PreUseUtilitiesClient.LOGGER.error("Failed to save config to {}", CONFIG_PATH, e);
		}
	}

	private void rebuildCaches() {
		scaleCache.clear();
		for (Map.Entry<String, Float> entry : itemScales.entrySet()) {
			Item item = resolveItem(entry.getKey());
			if (item != null && entry.getValue() != null) {
				scaleCache.put(item, clampScale(entry.getValue()));
			}
		}

		blockedCache.clear();
		for (String idStr : blockedItems) {
			Item item = resolveItem(idStr);
			if (item != null) {
				blockedCache.add(item);
			}
		}
	}

	private static Item resolveItem(String idString) {
		if (idString == null || idString.isEmpty()) {
			return null;
		}
		Identifier id = Identifier.tryParse(idString);
		if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
			return null;
		}
		Item item = BuiltInRegistries.ITEM.getValue(id);
		return item == Items.AIR ? null : item;
	}

	public static float clampScale(float scale) {
		float clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
		return Math.round(clamped / SCALE_STEP) * SCALE_STEP;
	}

	public static long clampTimeTicks(long ticks) {
		return Math.max(0L, Math.min(24000L, ticks));
	}

	public synchronized float getScale(ItemStack stack) {
		if (!enlargeEnabled || stack == null || stack.isEmpty()) {
			return 1.0f;
		}
		return scaleCache.getOrDefault(stack.getItem(), 1.0f);
	}

	public synchronized float getConfiguredScale(Item item) {
		return scaleCache.getOrDefault(item, DEFAULT_SCALE);
	}

	public synchronized boolean isScaled(Item item) {
		return scaleCache.containsKey(item);
	}

	public synchronized void setScale(Item item, float scale) {
		if (item == null || item == Items.AIR) {
			return;
		}
		float normalized = clampScale(scale);
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		itemScales.put(id.toString(), normalized);
		scaleCache.put(item, normalized);
	}

	public synchronized void removeScale(Item item) {
		if (item == null || item == Items.AIR) {
			return;
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		itemScales.remove(id.toString());
		scaleCache.remove(item);
	}

	public synchronized boolean isDropBlocked(ItemStack stack) {
		if (!dropProtectionEnabled || stack == null || stack.isEmpty()) {
			return false;
		}
		return blockedCache.contains(stack.getItem());
	}

	public synchronized boolean isBlocked(Item item) {
		return blockedCache.contains(item);
	}

	public synchronized void setBlocked(Item item, boolean blocked) {
		if (item == null || item == Items.AIR) {
			return;
		}
		String id = BuiltInRegistries.ITEM.getKey(item).toString();
		if (blocked) {
			blockedItems.add(id);
			blockedCache.add(item);
		} else {
			blockedItems.remove(id);
			blockedCache.remove(item);
		}
	}

	public synchronized boolean isEnlargeEnabled() {
		return enlargeEnabled;
	}

	public synchronized void setEnlargeEnabled(boolean enlargeEnabled) {
		this.enlargeEnabled = enlargeEnabled;
	}

	public synchronized boolean isDropProtectionEnabled() {
		return dropProtectionEnabled;
	}

	public synchronized void setDropProtectionEnabled(boolean dropProtectionEnabled) {
		this.dropProtectionEnabled = dropProtectionEnabled;
	}

	public synchronized CustomSky getCustomSky() {
		return CustomSky.byName(this.customSky);
	}

	public synchronized void setCustomSky(CustomSky sky) {
		this.customSky = (sky != null ? sky : CustomSky.VANILLA).name();
	}

	public synchronized boolean isTimeOverrideEnabled() {
		return timeOverrideEnabled;
	}

	public synchronized void setTimeOverrideEnabled(boolean timeOverrideEnabled) {
		this.timeOverrideEnabled = timeOverrideEnabled;
	}

	public synchronized long getTimeOverrideTicks() {
		return timeOverrideTicks;
	}

	public synchronized void setTimeOverrideTicks(long timeOverrideTicks) {
		this.timeOverrideTicks = clampTimeTicks(timeOverrideTicks);
	}

	private static final class ConfigData {
		boolean enlargeEnabled = true;
		boolean dropProtectionEnabled = true;
		String customSky = CustomSky.VANILLA.name();
		boolean timeOverrideEnabled = false;
		long timeOverrideTicks = 18000L;
		Map<String, Float> itemScales = new LinkedHashMap<>();
		Set<String> blockedItems = new LinkedHashSet<>();
	}
}
