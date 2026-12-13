package dev.preuse.preuseutilities.sky;

import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public enum CustomSky {
	VANILLA("vanilla", false),
	GALAXY("galaxy", true),
	MILKY_WAY("milky_way", true),
	BEAUTIFUL_SUNSET("beautiful_sunset", true),
	AURORA("aurora", true),
	ANIME_CLOUDS("anime_clouds", true),
	CRIMSON_NIGHT("crimson_night", true),
	CYBERPUNK("cyberpunk", true),
	NEON_NIGHT("neon_night", true);

	private final String translationKey;
	private final Identifier textureId;

	CustomSky(String key, boolean hasTexture) {
		this.translationKey = "sky.preuseutilities." + key;
		this.textureId = hasTexture
			? Identifier.fromNamespaceAndPath(PreUseUtilitiesClient.MOD_ID, "textures/sky/" + key + ".png")
			: null;
	}

	public Component getDisplayName() {
		return Component.translatable(this.translationKey);
	}

	public Identifier getTextureId() {
		return this.textureId;
	}

	public boolean isCustom() {
		return this.textureId != null;
	}

	public static CustomSky byName(String name) {
		if (name == null || name.isBlank()) {
			return VANILLA;
		}
		try {
			return CustomSky.valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ignored) {
			return VANILLA;
		}
	}
}
