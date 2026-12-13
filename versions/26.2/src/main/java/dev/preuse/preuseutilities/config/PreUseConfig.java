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
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Client config.
 *
 * <p>Reads happen on hot render paths (every item entity, every sky draw, every time-of-day query), so all
 * getters are lock-free: they read volatile fields or immutable snapshots that are swapped on write.
 * Writes are rare (menu interactions) and synchronized. Changes are only written to disk via
 * {@link #saveIfDirty()}, which is called when the menu closes and when the client stops.</p>
 */
public final class PreUseConfig {
	public static final float DEFAULT_SCALE = 2.0f;
	public static final float MIN_SCALE = 1.0f;
	public static final float MAX_SCALE = 5.0f;
	public static final float SCALE_STEP = 0.25f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("preuseutilities.json");
	private static final PreUseConfig INSTANCE = new PreUseConfig();

	private volatile boolean enlargeEnabled = true;
	private volatile boolean dropProtectionEnabled = true;
	private volatile CustomSky customSky = CustomSky.VANILLA;
	private volatile boolean timeOverrideEnabled = false;
	private volatile long timeOverrideTicks = 18000L;

	// Persisted (string-keyed) data, only touched while holding the lock.
	private final Map<String, Float> itemScales = new LinkedHashMap<>();
	private final Set<String> blockedItems = new LinkedHashSet<>();

	// Immutable snapshots for lock-free reads; replaced (never mutated) on write.
	private volatile Map<Item, Float> scaleCache = Collections.emptyMap();
	private volatile Set<Item> blockedCache = Collections.emptySet();

	private boolean dirty = false;

	private PreUseConfig() {
	}

	public static PreUseConfig get() {
		return INSTANCE;
	}

	public synchronized void load() {
		if (!Files.exists(CONFIG_PATH)) {
			resetToDefaults();
			this.dirty = true;
			saveIfDirty();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
			ConfigData data = GSON.fromJson(reader, ConfigData.class);
			if (data != null) {
				this.enlargeEnabled = data.enlargeEnabled;
				this.dropProtectionEnabled = data.dropProtectionEnabled;
				this.customSky = CustomSky.byName(data.customSky);
				this.timeOverrideEnabled = data.timeOverrideEnabled;
				this.timeOverrideTicks = clampTimeTicks(data.timeOverrideTicks);
				this.itemScales.clear();
				if (data.itemScales != null) {
					this.itemScales.putAll(data.itemScales);
				}
				this.blockedItems.clear();
				if (data.blockedItems != null) {
					this.blockedItems.addAll(data.blockedItems);
				}
			} else {
				resetToDefaults();
			}
		} catch (IOException | JsonParseException e) {
			PreUseUtilitiesClient.LOGGER.warn("Failed to load config from {}, using defaults", CONFIG_PATH, e);
			backupBrokenConfig();
			resetToDefaults();
		}

		rebuildCaches();
		this.dirty = false;
	}

	private void resetToDefaults() {
		this.enlargeEnabled = true;
		this.dropProtectionEnabled = true;
		this.customSky = CustomSky.VANILLA;
		this.timeOverrideEnabled = false;
		this.timeOverrideTicks = 18000L;
		this.itemScales.clear();
		this.blockedItems.clear();
		rebuildCaches();
	}

	/** Keeps a copy of an unreadable config so the user's settings are not silently lost on the next save. */
	private static void backupBrokenConfig() {
		Path backup = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".bak");
		try {
			Files.copy(CONFIG_PATH, backup, StandardCopyOption.REPLACE_EXISTING);
			PreUseUtilitiesClient.LOGGER.warn("Backed up unreadable config to {}", backup);
		} catch (IOException e) {
			PreUseUtilitiesClient.LOGGER.error("Failed to back up unreadable config to {}", backup, e);
		}
	}

	/** Writes the config to disk if anything changed since the last load or save. */
	public synchronized void saveIfDirty() {
		if (!this.dirty) {
			return;
		}
		ConfigData data = new ConfigData();
		data.enlargeEnabled = this.enlargeEnabled;
		data.dropProtectionEnabled = this.dropProtectionEnabled;
		data.customSky = this.customSky.name();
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
			this.dirty = false;
		} catch (IOException e) {
			PreUseUtilitiesClient.LOGGER.error("Failed to save config to {}", CONFIG_PATH, e);
		}
	}

	private void rebuildCaches() {
		Map<Item, Float> scales = new HashMap<>();
		for (Map.Entry<String, Float> entry : this.itemScales.entrySet()) {
			Item item = resolveItem(entry.getKey());
			if (item != null && entry.getValue() != null) {
				scales.put(item, clampScale(entry.getValue()));
			}
		}
		this.scaleCache = Collections.unmodifiableMap(scales);

		Set<Item> blocked = new HashSet<>();
		for (String idStr : this.blockedItems) {
			Item item = resolveItem(idStr);
			if (item != null) {
				blocked.add(item);
			}
		}
		this.blockedCache = Collections.unmodifiableSet(blocked);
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

	// ---- Lock-free reads ----

	public float getScale(ItemStack stack) {
		if (!this.enlargeEnabled || stack == null || stack.isEmpty()) {
			return 1.0f;
		}
		Float scale = this.scaleCache.get(stack.getItem());
		return scale != null ? scale : 1.0f;
	}

	public float getConfiguredScale(Item item) {
		Float scale = this.scaleCache.get(item);
		return scale != null ? scale : DEFAULT_SCALE;
	}

	public boolean isScaled(Item item) {
		return this.scaleCache.containsKey(item);
	}

	public boolean isDropBlocked(ItemStack stack) {
		if (!this.dropProtectionEnabled || stack == null || stack.isEmpty()) {
			return false;
		}
		return this.blockedCache.contains(stack.getItem());
	}

	public boolean isBlocked(Item item) {
		return this.blockedCache.contains(item);
	}

	public boolean isEnlargeEnabled() {
		return this.enlargeEnabled;
	}

	public boolean isDropProtectionEnabled() {
		return this.dropProtectionEnabled;
	}

	public CustomSky getCustomSky() {
		return this.customSky;
	}

	public boolean isTimeOverrideEnabled() {
		return this.timeOverrideEnabled;
	}

	public long getTimeOverrideTicks() {
		return this.timeOverrideTicks;
	}

	// ---- Writes (in memory only; persisted by saveIfDirty) ----

	public synchronized void setScale(Item item, float scale) {
		if (item == null || item == Items.AIR) {
			return;
		}
		float normalized = clampScale(scale);
		Float current = this.scaleCache.get(item);
		if (current != null && current == normalized) {
			return;
		}
		this.itemScales.put(BuiltInRegistries.ITEM.getKey(item).toString(), normalized);
		Map<Item, Float> scales = new HashMap<>(this.scaleCache);
		scales.put(item, normalized);
		this.scaleCache = Collections.unmodifiableMap(scales);
		this.dirty = true;
	}

	public synchronized void removeScale(Item item) {
		if (item == null || !this.scaleCache.containsKey(item)) {
			return;
		}
		this.itemScales.remove(BuiltInRegistries.ITEM.getKey(item).toString());
		Map<Item, Float> scales = new HashMap<>(this.scaleCache);
		scales.remove(item);
		this.scaleCache = Collections.unmodifiableMap(scales);
		this.dirty = true;
	}

	public synchronized void setBlocked(Item item, boolean blocked) {
		if (item == null || item == Items.AIR || this.blockedCache.contains(item) == blocked) {
			return;
		}
		String id = BuiltInRegistries.ITEM.getKey(item).toString();
		Set<Item> next = new HashSet<>(this.blockedCache);
		if (blocked) {
			this.blockedItems.add(id);
			next.add(item);
		} else {
			this.blockedItems.remove(id);
			next.remove(item);
		}
		this.blockedCache = Collections.unmodifiableSet(next);
		this.dirty = true;
	}

	public synchronized void setEnlargeEnabled(boolean enlargeEnabled) {
		if (this.enlargeEnabled != enlargeEnabled) {
			this.enlargeEnabled = enlargeEnabled;
			this.dirty = true;
		}
	}

	public synchronized void setDropProtectionEnabled(boolean dropProtectionEnabled) {
		if (this.dropProtectionEnabled != dropProtectionEnabled) {
			this.dropProtectionEnabled = dropProtectionEnabled;
			this.dirty = true;
		}
	}

	public synchronized void setCustomSky(CustomSky sky) {
		CustomSky next = sky != null ? sky : CustomSky.VANILLA;
		if (this.customSky != next) {
			this.customSky = next;
			this.dirty = true;
		}
	}

	public synchronized void setTimeOverrideEnabled(boolean timeOverrideEnabled) {
		if (this.timeOverrideEnabled != timeOverrideEnabled) {
			this.timeOverrideEnabled = timeOverrideEnabled;
			this.dirty = true;
		}
	}

	public synchronized void setTimeOverrideTicks(long timeOverrideTicks) {
		long clamped = clampTimeTicks(timeOverrideTicks);
		if (this.timeOverrideTicks != clamped) {
			this.timeOverrideTicks = clamped;
			this.dirty = true;
		}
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
