package dev.preuse.preuseutilities.sky;

import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public enum CustomSky {
	VANILLA("Vanilla / Off", null),
	GALAXY("Galaxy", "galaxy"),
	MILKY_WAY("Milky Way", "milky_way"),
	BEAUTIFUL_SUNSET("Beautiful Sunset", "beautiful_sunset"),
	AURORA("Aurora", "aurora"),
	ANIME_CLOUDS("Anime Clouds", "anime_clouds"),
	CRIMSON_NIGHT("Crimson Night", "crimson_night"),
	CYBERPUNK("Cyberpunk", "cyberpunk"),
	NEON_NIGHT("Neon Night", "neon_night");

	private final String displayName;
	private final Identifier textureId;

	CustomSky(String displayName, String textureKey) {
		this.displayName = displayName;
		this.textureId = textureKey == null
			? null
			: Identifier.fromNamespaceAndPath(PreUseUtilitiesClient.MOD_ID, "textures/sky/" + textureKey + ".png");
	}

	public String getDisplayName() {
		return this.displayName;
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
