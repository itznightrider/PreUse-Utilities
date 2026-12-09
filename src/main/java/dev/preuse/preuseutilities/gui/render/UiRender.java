package dev.preuse.preuseutilities.gui.render;

import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class UiRender {
	private UiRender() {
	}

	public static int withAlpha(int argb, int alpha) {
		return (argb & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
	}

	public static int mulAlpha(int argb, float factor) {
		int a = (argb >>> 24) & 0xFF;
		int na = MathHelper.clamp(Math.round(a * MathHelper.clamp(factor, 0.0f, 1.0f)), 0, 255);
		return withAlpha(argb, na);
	}

	public static int lerpColor(int a, int b, float t) {
		float f = MathHelper.clamp(t, 0.0f, 1.0f);
		int aa = (a >>> 24) & 0xFF;
		int ar = (a >>> 16) & 0xFF;
		int ag = (a >>> 8) & 0xFF;
		int ab = a & 0xFF;

		int ba = (b >>> 24) & 0xFF;
		int br = (b >>> 16) & 0xFF;
		int bg = (b >>> 8) & 0xFF;
		int bb = b & 0xFF;

		int ca = Math.round(aa + (ba - aa) * f);
		int cr = Math.round(ar + (br - ar) * f);
		int cg = Math.round(ag + (bg - ag) * f);
		int cb = Math.round(ab + (bb - ab) * f);
		return (ca << 24) | (cr << 16) | (cg << 8) | cb;
	}

	public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int color) {
		if (w <= 0 || h <= 0) {
			return;
		}
		if (w < 4 || h < 4) {
			ctx.fill(x, y, x + w, y + h, color);
			return;
		}
		ctx.fill(x + 1, y, x + w - 1, y + h, color);
		ctx.fill(x, y + 1, x + 1, y + h - 1, color);
		ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
	}

	public static void roundGradient(DrawContext ctx, int x, int y, int w, int h, int top, int bottom) {
		if (w <= 0 || h <= 0) {
			return;
		}
		if (w < 4 || h < 4) {
			ctx.fillGradient(x, y, x + w, y + h, top, bottom);
			return;
		}
		ctx.fillGradient(x + 1, y, x + w - 1, y + h, top, bottom);
		int edgeTop = lerpColor(top, bottom, 1.0f / h);
		int edgeBottom = lerpColor(top, bottom, (float) (h - 1) / h);
		ctx.fillGradient(x, y + 1, x + 1, y + h - 1, edgeTop, edgeBottom);
		ctx.fillGradient(x + w - 1, y + 1, x + w, y + h - 1, edgeTop, edgeBottom);
	}

	public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
		if (w < 3 || h < 3) {
			if (w > 0 && h > 0) {
				ctx.drawStrokedRectangle(x, y, w, h, color);
			}
			return;
		}
		ctx.drawHorizontalLine(x + 1, x + w - 2, y, color);
		ctx.drawHorizontalLine(x + 1, x + w - 2, y + h - 1, color);
		ctx.drawVerticalLine(x, y, y + h - 1, color);
		ctx.drawVerticalLine(x + w - 1, y, y + h - 1, color);
	}

	public static void toggleSwitch(DrawContext ctx, int x, int y, boolean on, float anim, GuiTheme theme) {
		float t = MathHelper.clamp(anim, 0.0f, 1.0f);
		int trackOff = 0xFF3A3A42;
		int trackColor = lerpColor(trackOff, theme.accent, t);
		roundRect(ctx, x, y, 20, 10, trackColor);
		outline(ctx, x, y, 20, 10, withAlpha(theme.border, 0xA0));
		int knobX = x + 1 + Math.round(t * 10.0f);
		ctx.fill(knobX, y + 1, knobX + 8, y + 9, 0xFFFFFFFF);
	}

	public static void chevron(DrawContext ctx, int x, int y, float expandedAnim, int color) {
		if (expandedAnim > 0.5f) {
			// Down-pointing triangle (5px wide, 3px tall)
			ctx.fill(x, y + 1, x + 5, y + 2, color);
			ctx.fill(x + 1, y + 2, x + 4, y + 3, color);
			ctx.fill(x + 2, y + 3, x + 3, y + 4, color);
		} else {
			// Right-pointing triangle (3px wide, 5px tall)
			ctx.fill(x + 1, y, x + 2, y + 5, color);
			ctx.fill(x + 2, y + 1, x + 3, y + 4, color);
			ctx.fill(x + 3, y + 2, x + 4, y + 3, color);
		}
	}

	public static float ease(float t) {
		float f = MathHelper.clamp(t, 0.0f, 1.0f);
		float inv = 1.0f - f;
		return 1.0f - inv * inv * inv;
	}

	public static float approach(float current, float target, float dtSeconds, float speed) {
		if (dtSeconds <= 0.0f) {
			return current;
		}
		float factor = 1.0f - (float) Math.exp(-speed * dtSeconds);
		float next = current + (target - current) * factor;
		return Math.abs(target - next) < 0.001f ? target : next;
	}
}
