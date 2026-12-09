package dev.preuse.preuseutilities.gui.theme;

import dev.preuse.preuseutilities.gui.render.UiRender;
import net.minecraft.client.gui.DrawContext;

public final class ThemeEffects {
	private static final int[] LIGHT_COLORS = {
		0xFFFF3040,
		0xFF30E060,
		0xFFFFD040,
		0xFF40A0FF
	};

	private ThemeEffects() {
	}

	public static void renderBackdrop(DrawContext ctx, int screenW, int screenH, GuiTheme theme, float t) {
		if (theme.effect == GuiTheme.ThemeEffect.CHRISTMAS) {
			snow(ctx, 0, 0, screenW, screenH, t, 90, 0xC0);
		} else if (theme.effect == GuiTheme.ThemeEffect.WINTER) {
			sparkles(ctx, 0, 0, screenW, screenH, t, 50);
			snow(ctx, 0, 0, screenW, screenH, t, 60, 0x90);
		}
	}

	public static void renderPanelBackground(DrawContext ctx, int x, int y, int w, int h, GuiTheme theme, float t) {
		if (w <= 0 || h <= 0) {
			return;
		}
		if (theme.effect == GuiTheme.ThemeEffect.CHRISTMAS) {
			snow(ctx, x, y, w, h, t, 25, 0x50);
		} else if (theme.effect == GuiTheme.ThemeEffect.WINTER) {
			sparkles(ctx, x, y, w, h, t, 20);
			snow(ctx, x, y, w, h, t, 15, 0x40);
		}
	}

	public static void renderPanelTopDecoration(DrawContext ctx, int x, int y, int w, GuiTheme theme, float t) {
		if (w <= 4) {
			return;
		}
		if (theme.effect == GuiTheme.ThemeEffect.CHRISTMAS) {
			christmasLights(ctx, x + 2, y, w - 4, t, 1.0f);
		} else if (theme.effect == GuiTheme.ThemeEffect.WINTER) {
			icicles(ctx, x + 2, y, w - 4, t, 1.0f);
		}
	}

	public static void renderPreview(DrawContext ctx, int x, int y, int w, int h, GuiTheme theme, float t) {
		if (w <= 2 || h <= 2) {
			return;
		}
		if (theme.effect == GuiTheme.ThemeEffect.CHRISTMAS) {
			snow(ctx, x + 1, y + 1, w - 2, h - 2, t, 8, 0x90);
			christmasLights(ctx, x + 2, y + 1, w - 4, t, 0.5f);
		} else if (theme.effect == GuiTheme.ThemeEffect.WINTER) {
			sparkles(ctx, x + 1, y + 1, w - 2, h - 2, t, 5);
			snow(ctx, x + 1, y + 1, w - 2, h - 2, t, 6, 0x80);
			icicles(ctx, x + 2, y + 1, w - 4, t, 0.5f);
		}
	}

	public static void snow(DrawContext ctx, int x, int y, int w, int h, float t, int count, int alpha) {
		if (w <= 0 || h <= 0) {
			return;
		}
		int color = UiRender.withAlpha(0xFFFFFFFF, alpha);
		float heightNorm = 60.0f / Math.max(12, h);
		for (int i = 0; i < count; i++) {
			float sway = (float) Math.sin(t * 0.6f + hash(i, 2) * 6.28318f) * 0.02f;
			float px = x + frac(hash(i, 1) + sway) * w;
			float speed = (0.05f + 0.08f * hash(i, 4)) * heightNorm;
			float py = y + frac(hash(i, 3) + t * speed) * h;
			int size = hash(i, 5) > 0.65f ? 2 : 1;
			int ix = Math.round(px);
			int iy = Math.round(py);
			if (ix >= x && ix + size <= x + w && iy >= y && iy + size <= y + h) {
				ctx.fill(ix, iy, ix + size, iy + size, color);
			}
		}
	}

	public static void christmasLights(DrawContext ctx, int x, int y, int w, float t, float scale) {
		float seg = Math.max(8.0f, 28.0f * scale);
		float sag = Math.max(1.5f, 3.0f * scale);
		int wireColor = 0xFF2A3A2A;
		for (int col = 0; col < w; col++) {
			float phase = (col % seg) / seg;
			int yy = y + Math.round(2.0f * scale + sag * (float) Math.sin(Math.PI * phase));
			ctx.fill(x + col, yy, x + col + 1, yy + 1, wireColor);
		}

		int bulbSize = scale < 0.75f ? 2 : 3;
		int glowSize = scale < 0.75f ? 3 : 5;
		float step = seg / 2.0f;
		int bulbIdx = 0;
		for (float fx = step * 0.5f; fx < w - bulbSize; fx += step) {
			int col = Math.round(fx);
			float phase = (col % seg) / seg;
			int yy = y + Math.round(2.0f * scale + sag * (float) Math.sin(Math.PI * phase));
			int baseColor = LIGHT_COLORS[bulbIdx % LIGHT_COLORS.length];
			float pulse = 0.55f + 0.45f * (float) Math.sin(t * 3.0f + bulbIdx * 1.7f);
			int bulbColor = UiRender.mulAlpha(baseColor, pulse);
			int glowColor = UiRender.withAlpha(baseColor, Math.round(0x40 * pulse));

			int bx = x + col - bulbSize / 2;
			int by = yy + 1;
			int gx = bx - (glowSize - bulbSize) / 2;
			int gy = by - (glowSize - bulbSize) / 2;
			ctx.fill(gx, gy, gx + glowSize, gy + glowSize, glowColor);
			ctx.fill(bx, by, bx + bulbSize, by + bulbSize, bulbColor);
			bulbIdx++;
		}
	}

	public static void icicles(DrawContext ctx, int x, int y, int w, float t, float scale) {
		int step = Math.max(4, Math.round(6.0f * scale));
		int idx = 0;
		for (int offset = 2; offset < w - 3; offset += step) {
			int len = Math.max(2, Math.round((3.0f + 7.0f * hash(idx, 11)) * scale));
			int cx = x + offset;
			for (int row = 0; row < len; row++) {
				float p = (float) row / Math.max(1, len - 1);
				int width = p < 0.35f ? 3 : (p < 0.75f ? 2 : 1);
				int rowX = cx - width / 2;
				int color = UiRender.lerpColor(0xFFE8F6FF, 0x80BFE6FF, p);
				ctx.fill(rowX, y + row, rowX + width, y + row + 1, color);
			}
			if (scale >= 0.9f && hash(idx, 13) > 0.72f) {
				float dripProgress = frac(hash(idx, 17) + t * 0.45f);
				if (dripProgress < 0.6f) {
					int dy = y + len + Math.round(dripProgress * 12.0f);
					int dripAlpha = Math.round(0xC0 * (1.0f - dripProgress / 0.6f));
					ctx.fill(cx, dy, cx + 1, dy + 1, UiRender.withAlpha(0xFFDFF4FF, dripAlpha));
				}
			}
			idx++;
		}
	}

	public static void sparkles(DrawContext ctx, int x, int y, int w, int h, float t, int count) {
		if (w <= 4 || h <= 4) {
			return;
		}
		for (int i = 0; i < count; i++) {
			int sx = x + 2 + Math.round(hash(i, 21) * (w - 4));
			int sy = y + 2 + Math.round(hash(i, 22) * (h - 4));
			float wave = Math.max(0.0f, (float) Math.sin(t * 2.0f + hash(i, 23) * 6.28318f));
			float intensity = wave * wave * wave;
			if (intensity < 0.08f) {
				continue;
			}
			int base = (i & 1) == 0 ? 0xFFFFFFFF : 0xFFBFE6FF;
			int centerColor = UiRender.mulAlpha(base, intensity);
			int armColor = UiRender.mulAlpha(base, intensity * 0.55f);
			ctx.fill(sx, sy, sx + 1, sy + 1, centerColor);
			ctx.fill(sx - 1, sy, sx, sy + 1, armColor);
			ctx.fill(sx + 1, sy, sx + 2, sy + 1, armColor);
			ctx.fill(sx, sy - 1, sx + 1, sy, armColor);
			ctx.fill(sx, sy + 1, sx + 1, sy + 2, armColor);
		}
	}

	private static float hash(int index, int salt) {
		int n = index * 374761393 + salt * 668265263;
		n = (n ^ (n >>> 13)) * 1274126177;
		n = n ^ (n >>> 16);
		return (n & 0x00FFFFFF) / (float) 0x01000000;
	}

	private static float frac(float v) {
		float f = v - (float) Math.floor(v);
		return f < 0.0f ? f + 1.0f : f;
	}
}
