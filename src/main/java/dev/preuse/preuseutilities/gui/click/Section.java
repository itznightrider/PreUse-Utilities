package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public abstract class Section {
	public static final int HEADER_HEIGHT = 19;

	protected final String id;
	protected final Text title;
	protected boolean expanded;
	protected float expandAnim;
	protected float headerHoverAnim;

	protected Section(String id, Text title, boolean initialExpanded) {
		this.id = id;
		this.title = title;
		this.expanded = initialExpanded;
		this.expandAnim = initialExpanded ? 1.0f : 0.0f;
	}

	public boolean isExpanded() {
		return this.expanded;
	}

	public void setExpanded(boolean expanded, boolean snap) {
		this.expanded = expanded;
		if (snap) {
			this.expandAnim = expanded ? 1.0f : 0.0f;
		}
	}

	public abstract int contentHeight(int width);

	public int animatedContentHeight(int width) {
		return Math.round(contentHeight(width) * UiRender.ease(this.expandAnim));
	}

	public int totalHeight(int width) {
		return HEADER_HEIGHT + animatedContentHeight(width);
	}

	public void updateAnimations(float dt, boolean headerHovered) {
		this.expandAnim = UiRender.approach(this.expandAnim, this.expanded ? 1.0f : 0.0f, dt, 12.0f);
		this.headerHoverAnim = UiRender.approach(this.headerHoverAnim, headerHovered ? 1.0f : 0.0f, dt, 14.0f);
	}

	public void renderHeader(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float dt) {
		UiRender.roundRect(ctx, x, y, w, HEADER_HEIGHT, theme.header());
		if (this.headerHoverAnim > 0.01f) {
			UiRender.roundRect(ctx, x, y, w, HEADER_HEIGHT, UiRender.mulAlpha(theme.hover(), this.headerHoverAnim));
		}
		if (this.expandAnim > 0.01f) {
			ctx.fill(x, y + 2, x + 2, y + HEADER_HEIGHT - 2, UiRender.mulAlpha(theme.accent, this.expandAnim));
		}
		UiRender.outline(ctx, x, y, w, HEADER_HEIGHT, UiRender.withAlpha(theme.border, 0x70));
		UiRender.chevron(ctx, x + 7, y + 7, this.expandAnim, theme.text);
		ctx.drawText(tr, this.title, x + 17, y + 6, theme.text, true);
		renderHeaderExtra(ctx, tr, x, y, w, mouseX, mouseY, theme, dt);
	}

	protected void renderHeaderExtra(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float dt) {
	}

	public abstract void renderContent(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float t, float dt);

	public boolean mouseClickedHeader(int x, int y, int w, double mx, double my, int button) {
		if (button == 0) {
			this.expanded = !this.expanded;
			onExpandToggled(this.expanded);
			return true;
		}
		return false;
	}

	protected void onExpandToggled(boolean expanded) {
	}

	public boolean mouseClickedContent(int x, int y, int w, double mx, double my, int button) {
		return false;
	}

	public boolean mouseDragged(int x, int y, int w, double mx, double my, int button) {
		return false;
	}

	public boolean mouseReleased(double mx, double my, int button) {
		return false;
	}

	public boolean mouseScrolled(int contentX, int contentY, int contentW, double mx, double my, double verticalAmount) {
		return false;
	}

	public boolean charTyped(CharInput input) {
		return false;
	}

	public boolean keyPressed(KeyInput input) {
		return false;
	}

	public void unfocusInputs() {
	}

	public boolean hasFocusedInput() {
		return false;
	}

	public boolean isMouseOverInnerScroll(int contentX, int contentY, int contentW, double mx, double my) {
		return false;
	}
}
