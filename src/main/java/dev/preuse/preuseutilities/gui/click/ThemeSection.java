package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import dev.preuse.preuseutilities.gui.theme.ThemeEffects;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class ThemeSection extends Section {
	private static final int COLS = 5;
	private static final int ROWS = 2;
	private static final int GAP = 5;
	private static final int PAD_X = 6;
	private static final int PAD_Y = 4;
	private static final int PREVIEW_H = 31;
	private static final int LABEL_H = 10;
	private static final int CELL_H = PREVIEW_H + LABEL_H;
	private static final int CONTENT_H = PAD_Y + ROWS * CELL_H + GAP + PAD_Y;

	private final HoverTracker hover = new HoverTracker();

	public ThemeSection(boolean initialExpanded) {
		super("gui_design", Text.translatable("gui.preuseutilities.section.gui_design"), initialExpanded);
	}

	@Override
	public int contentHeight(int width) {
		return CONTENT_H;
	}

	@Override
	protected void renderHeaderExtra(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float dt) {
		String name = theme.displayName;
		int nw = tr.getWidth(name);
		ctx.drawText(tr, name, x + w - 8 - nw, y + 6, theme.accent, true);
	}

	@Override
	public void renderContent(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme activeTheme, float t, float dt) {
		GuiTheme[] themes = GuiTheme.values();
		int cardW = Math.max(30, (w - PAD_X * 2 - (COLS - 1) * GAP) / COLS);
		int gridWidth = COLS * cardW + (COLS - 1) * GAP;
		int startX = x + (w - gridWidth) / 2;

		for (int i = 0; i < themes.length; i++) {
			GuiTheme cardTheme = themes[i];
			int col = i % COLS;
			int row = i / COLS;
			int cx = startX + col * (cardW + GAP);
			int cy = y + PAD_Y + row * (CELL_H + GAP);

			boolean isHovered = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + CELL_H;
			float h = this.hover.update(cardTheme.name(), isHovered, dt);
			boolean isActive = cardTheme == activeTheme;

			int lift = Math.round(h);
			int py = cy - lift;

			UiRender.roundGradient(ctx, cx, py, cardW, PREVIEW_H, cardTheme.bgTop, cardTheme.bgBottom);

			// Mini accent bars and simulated row lines inside preview card
			ctx.fill(cx + 4, py + 4, cx + cardW - 4, py + 7, cardTheme.accent);
			ctx.fill(cx + 4, py + 10, cx + Math.max(12, cardW - 18), py + 12, cardTheme.accent2);
			ctx.fill(cx + 4, py + 15, cx + cardW - 10, py + 16, UiRender.withAlpha(cardTheme.textDim, 0x80));
			ctx.fill(cx + 4, py + 19, cx + Math.max(10, cardW - 22), py + 20, UiRender.withAlpha(cardTheme.textDim, 0x50));

			ThemeEffects.renderPreview(ctx, cx, py, cardW, PREVIEW_H, cardTheme, t);

			if (isActive) {
				UiRender.outline(ctx, cx, py, cardW, PREVIEW_H, cardTheme.accent);
				UiRender.outline(ctx, cx + 1, py + 1, cardW - 2, PREVIEW_H - 2, cardTheme.accent);
				// Small check mark badge top-right
				ctx.fill(cx + cardW - 10, py + 2, cx + cardW - 2, py + 10, UiRender.withAlpha(cardTheme.bgBottom, 0xC0));
				ctx.drawText(tr, "\u2714", cx + cardW - 9, py + 2, cardTheme.accent, false);
			} else {
				int border = UiRender.lerpColor(cardTheme.border, 0xFFFFFFFF, h * 0.45f);
				UiRender.outline(ctx, cx, py, cardW, PREVIEW_H, border);
			}

			String label = tr.trimToWidth(cardTheme.displayName, cardW + 4);
			int lw = tr.getWidth(label);
			int labelColor = isActive ? activeTheme.accent : activeTheme.textDim;
			ctx.drawText(tr, label, cx + (cardW - lw) / 2, cy + PREVIEW_H + 2, labelColor, false);
		}
	}

	@Override
	public boolean mouseClickedContent(int x, int y, int w, double mx, double my, int button) {
		if (button != 0) {
			return false;
		}
		GuiTheme[] themes = GuiTheme.values();
		int cardW = Math.max(30, (w - PAD_X * 2 - (COLS - 1) * GAP) / COLS);
		int gridWidth = COLS * cardW + (COLS - 1) * GAP;
		int startX = x + (w - gridWidth) / 2;

		for (int i = 0; i < themes.length; i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cx = startX + col * (cardW + GAP);
			int cy = y + PAD_Y + row * (CELL_H + GAP);
			if (mx >= cx && mx < cx + cardW && my >= cy && my < cy + CELL_H) {
				PreUseConfig config = PreUseConfig.get();
				config.setTheme(themes[i]);
				config.save();
				return true;
			}
		}
		return false;
	}
}
