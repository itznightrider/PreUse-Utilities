package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public final class SearchBox {
	private static final int MAX_LENGTH = 50;

	private String query = "";
	private boolean focused = false;
	private int lastX;
	private int lastY;
	private int lastW;
	private int lastH;
	private final Consumer<String> onChanged;

	public SearchBox(Consumer<String> onChanged) {
		this.onChanged = onChanged;
	}

	public String getQuery() {
		return this.query;
	}

	public boolean isFocused() {
		return this.focused;
	}

	public void unfocus() {
		this.focused = false;
	}

	public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, GuiTheme theme) {
		this.lastX = x;
		this.lastY = y;
		this.lastW = w;
		this.lastH = h;

		UiRender.roundRect(ctx, x, y, w, h, 0x60000000);
		int borderColor = this.focused ? theme.accent : UiRender.withAlpha(theme.border, 0x80);
		UiRender.outline(ctx, x, y, w, h, borderColor);

		int textY = y + (h - tr.fontHeight) / 2 + 1;
		ctx.enableScissor(x + 4, y + 1, x + w - 4, y + h - 1);
		if (this.query.isEmpty() && !this.focused) {
			ctx.drawText(tr, Text.translatable("gui.preuseutilities.search_placeholder"), x + 6, textY, theme.textDim, false);
		} else {
			String shown = this.query;
			int avail = Math.max(8, w - 14);
			if (tr.getWidth(shown) > avail) {
				shown = tr.trimToWidth(shown, avail, true);
			}
			ctx.drawText(tr, shown, x + 6, textY, theme.text, true);
			if (this.focused && ((Util.getMeasuringTimeMs() / 500L) & 1L) == 0L) {
				int caretX = x + 6 + tr.getWidth(shown);
				ctx.drawText(tr, "_", caretX, textY, theme.accent, true);
			}
		}
		ctx.disableScissor();
	}

	public boolean mouseClicked(double mx, double my, int button) {
		boolean inside = mx >= this.lastX && mx < this.lastX + this.lastW
			&& my >= this.lastY && my < this.lastY + this.lastH;
		if (inside && button == 0) {
			this.focused = true;
			return true;
		}
		this.focused = false;
		return false;
	}

	public boolean charTyped(CharInput input) {
		if (!this.focused || !input.isValidChar() || this.query.length() >= MAX_LENGTH) {
			return false;
		}
		this.query += input.asString();
		this.onChanged.accept(this.query);
		return true;
	}

	public boolean keyPressed(KeyInput input) {
		if (!this.focused) {
			return false;
		}
		if (input.isEscape()) {
			this.focused = false;
			return true;
		}
		if (input.key() == GLFW.GLFW_KEY_BACKSPACE) {
			if (!this.query.isEmpty()) {
				this.query = input.hasCtrl() ? "" : this.query.substring(0, this.query.length() - 1);
				this.onChanged.accept(this.query);
			}
			return true;
		}
		return false;
	}
}
