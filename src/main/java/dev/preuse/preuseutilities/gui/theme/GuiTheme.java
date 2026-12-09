package dev.preuse.preuseutilities.gui.theme;

import dev.preuse.preuseutilities.gui.render.UiRender;

import java.util.Locale;

public enum GuiTheme {
	CLASSIC_GRAY("Classic Gray", 0xF02A2A2E, 0xF01C1C1F, 0xFF8A8A90, 0xFFC8C8CC, 0xFF9A9AA0, 0xFFF0F0F0, 0xFF9A9A9A, ThemeEffect.NONE),
	NEON("Neon", 0xF0140A24, 0xF0050308, 0xFF00E5FF, 0xFF00E5FF, 0xFFFF2BD6, 0xFFEFFFFF, 0xFF8A7FA8, ThemeEffect.NONE),
	WOOD("Wood", 0xF04A3022, 0xF02E1C12, 0xFF8B5E3C, 0xFFE3C8A0, 0xFFC49A6C, 0xFFF5E9D8, 0xFFB09A80, ThemeEffect.NONE),
	OCEAN("Ocean", 0xF00B2A4A, 0xF0041426, 0xFF3A7BD5, 0xFF7EC8FF, 0xFF2F5FD0, 0xFFE8F4FF, 0xFF7F9DB8, ThemeEffect.NONE),
	NETHER("Nether", 0xF03A0A0A, 0xF0120404, 0xFFB0301A, 0xFFFF8A1F, 0xFFFFC23D, 0xFFFFEDE0, 0xFFB08A7A, ThemeEffect.NONE),
	ENDER("Ender", 0xF0241038, 0xF00C0516, 0xFF7A3FD0, 0xFFB98CFF, 0xFFE0C8FF, 0xFFF3ECFF, 0xFF9C8AB8, ThemeEffect.NONE),
	EMERALD("Emerald", 0xF00E2E1A, 0xF0061409, 0xFF1F8A4C, 0xFF2EE88A, 0xFF17B864, 0xFFE8FFF0, 0xFF7FA88E, ThemeEffect.NONE),
	GOLD("Gold", 0xF03A2A12, 0xF01E1408, 0xFFB08A2E, 0xFFFFD84A, 0xFFFFB800, 0xFFFFF6DC, 0xFFB8A57A, ThemeEffect.NONE),
	CHRISTMAS("Christmas", 0xF0123222, 0xF0081A10, 0xFFC8102E, 0xFFE8283C, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFA8C0B0, ThemeEffect.CHRISTMAS),
	WINTER("Winter", 0xF0183252, 0xF0081428, 0xFFBFE6FF, 0xFF9AD8FF, 0xFFFFFFFF, 0xFFF2FAFF, 0xFF8FA8C0, ThemeEffect.WINTER);

	public final String displayName;
	public final int bgTop;
	public final int bgBottom;
	public final int border;
	public final int accent;
	public final int accent2;
	public final int text;
	public final int textDim;
	public final ThemeEffect effect;

	GuiTheme(
		String displayName,
		int bgTop,
		int bgBottom,
		int border,
		int accent,
		int accent2,
		int text,
		int textDim,
		ThemeEffect effect
	) {
		this.displayName = displayName;
		this.bgTop = bgTop;
		this.bgBottom = bgBottom;
		this.border = border;
		this.accent = accent;
		this.accent2 = accent2;
		this.text = text;
		this.textDim = textDim;
		this.effect = effect;
	}

	public int header() {
		return UiRender.withAlpha(UiRender.lerpColor(this.bgTop, this.border, 0.15f), 0xF0);
	}

	public int hover() {
		return UiRender.withAlpha(this.accent, 0x26);
	}

	public int rowAlt() {
		return 0x08FFFFFF;
	}

	public static GuiTheme byName(String name) {
		if (name == null || name.isBlank()) {
			return CLASSIC_GRAY;
		}
		try {
			return GuiTheme.valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ignored) {
			return CLASSIC_GRAY;
		}
	}

	public enum ThemeEffect {
		NONE,
		CHRISTMAS,
		WINTER
	}
}
