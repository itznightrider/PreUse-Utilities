package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.click.DropProtectionSection;
import dev.preuse.preuseutilities.gui.click.ItemScaleSection;
import dev.preuse.preuseutilities.gui.click.Section;
import dev.preuse.preuseutilities.gui.click.ThemeSection;
import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import dev.preuse.preuseutilities.gui.theme.ThemeEffects;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class PreUseMenuScreen extends PreUseBaseScreen {
	private static final int SECTION_GAP = 3;
	private static final int TITLE_BAR_H = 26;
	private static final int FOOTER_H = 12;

	private static boolean itemUtilitiesExpanded = true;
	private static boolean dropTweaksExpanded = false;
	private static boolean guiDesignExpanded = false;

	private final ItemScaleSection itemScaleSection;
	private final DropProtectionSection dropProtectionSection;
	private final ThemeSection themeSection;
	private final List<Section> sections;
	private final String versionLabel;

	private float scrollOffset = 0.0f;
	private float targetScroll = 0.0f;
	private float closeHoverAnim = 0.0f;
	private long lastFrameMs = 0L;

	public PreUseMenuScreen(Screen parent) {
		super(Text.translatable("gui.preuseutilities.title"), parent);
		this.itemScaleSection = new ItemScaleSection(itemUtilitiesExpanded);
		this.dropProtectionSection = new DropProtectionSection(dropTweaksExpanded);
		this.themeSection = new ThemeSection(guiDesignExpanded);
		this.sections = List.of(this.itemScaleSection, this.dropProtectionSection, this.themeSection);
		this.versionLabel = FabricLoader.getInstance()
			.getModContainer(PreUseUtilitiesClient.MOD_ID)
			.map(c -> "v" + c.getMetadata().getVersion().getFriendlyString())
			.orElse("");
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	protected boolean isTextInputActive() {
		for (Section section : this.sections) {
			if (section.hasFocusedInput()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void removed() {
		saveSessionStates();
		super.removed();
	}

	private void saveSessionStates() {
		itemUtilitiesExpanded = this.itemScaleSection.isExpanded();
		dropTweaksExpanded = this.dropProtectionSection.isExpanded();
		guiDesignExpanded = this.themeSection.isExpanded();
	}

	public void debugPrepareThemes() {
		this.itemScaleSection.setExpanded(false, true);
		this.dropProtectionSection.setExpanded(false, true);
		this.themeSection.setExpanded(true, true);
		saveSessionStates();
		this.scrollOffset = 0.0f;
		this.targetScroll = 0.0f;
	}

	public void debugPrepareItems() {
		this.itemScaleSection.setExpanded(true, true);
		this.dropProtectionSection.setExpanded(false, true);
		this.themeSection.setExpanded(false, true);
		saveSessionStates();
		this.scrollOffset = 0.0f;
		this.targetScroll = 0.0f;
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		if (this.client != null && this.client.world != null) {
			context.fillGradient(0, 0, this.width, this.height, 0x90000000, 0xB0000000);
		} else {
			super.renderBackground(context, mouseX, mouseY, deltaTicks);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		long now = Util.getMeasuringTimeMs();
		float dt = this.lastFrameMs == 0L ? 0.016f : Math.min(0.05f, (now - this.lastFrameMs) / 1000.0f);
		this.lastFrameMs = now;
		float t = now / 1000.0f;

		GuiTheme theme = PreUseConfig.get().getTheme();

		ThemeEffects.renderBackdrop(context, this.width, this.height, theme, t);

		Layout layout = computeLayout();

		// Panel drop shadow, gradient fill, and border
		UiRender.roundRect(context, layout.panelX + 2, layout.panelY + 2, layout.panelW, layout.panelH, 0x60000000);
		UiRender.roundGradient(context, layout.panelX, layout.panelY, layout.panelW, layout.panelH, theme.bgTop, theme.bgBottom);
		UiRender.outline(context, layout.panelX, layout.panelY, layout.panelW, layout.panelH, theme.border);

		// Title bar
		context.drawText(this.textRenderer, this.title, layout.panelX + 12, layout.panelY + 9, theme.text, true);

		int closeX = layout.panelX + layout.panelW - 20;
		int closeY = layout.panelY + 6;
		boolean closeHover = mouseX >= closeX && mouseX < closeX + 14 && mouseY >= closeY && mouseY < closeY + 14;
		this.closeHoverAnim = UiRender.approach(this.closeHoverAnim, closeHover ? 1.0f : 0.0f, dt, 14.0f);
		if (this.closeHoverAnim > 0.01f) {
			UiRender.roundRect(context, closeX, closeY, 14, 14, UiRender.withAlpha(0xFFFF5555, Math.round(0x45 * this.closeHoverAnim)));
		}
		int closeColor = UiRender.lerpColor(theme.textDim, 0xFFFF5555, this.closeHoverAnim);
		context.drawText(this.textRenderer, "\u00D7", closeX + 4, closeY + 3, closeColor, false);

		if (!this.versionLabel.isEmpty()) {
			int vw = this.textRenderer.getWidth(this.versionLabel);
			ctxDrawDim(context, this.versionLabel, closeX - 8 - vw, layout.panelY + 9, theme.textDim);
		}

		// Accent underline bar
		int lineY = layout.panelY + TITLE_BAR_H - 2;
		int midX = layout.panelX + layout.panelW / 2;
		context.fill(layout.panelX + 2, lineY, midX, lineY + 2, theme.accent);
		context.fill(midX, lineY, layout.panelX + layout.panelW - 2, lineY + 2, theme.accent2);

		// Seasonal top border decoration
		ThemeEffects.renderPanelTopDecoration(context, layout.panelX, layout.panelY, layout.panelW, theme, t);

		// Scrollable body
		float maxScroll = Math.max(0.0f, layout.totalContentH - layout.bodyH);
		this.targetScroll = MathHelper.clamp(this.targetScroll, 0.0f, maxScroll);
		this.scrollOffset = UiRender.approach(this.scrollOffset, this.targetScroll, dt, 16.0f);

		// Update section animations and recompute y positions with smoothed scroll
		layout = computeLayout();

		context.enableScissor(layout.panelX + 1, layout.bodyY, layout.panelX + layout.panelW - 1, layout.bodyBottom);
		ThemeEffects.renderPanelBackground(context, layout.panelX + 1, layout.bodyY, layout.panelW - 2, layout.bodyH, theme, t);

		boolean mouseInBody = mouseX >= layout.bodyX && mouseX < layout.bodyX + layout.bodyW
			&& mouseY >= layout.bodyY && mouseY < layout.bodyBottom;

		for (SectionRect sr : layout.sectionRects) {
			boolean headerHovered = mouseInBody
				&& mouseX >= sr.x && mouseX < sr.x + sr.w
				&& mouseY >= sr.headerY && mouseY < sr.headerY + Section.HEADER_HEIGHT;
			sr.section.updateAnimations(dt, headerHovered);
			sr.section.renderHeader(context, this.textRenderer, sr.x, sr.headerY, sr.w, mouseX, mouseY, theme, dt);

			if (sr.contentH > 0) {
				int clipTop = Math.max(layout.bodyY, sr.contentY);
				int clipBottom = Math.min(layout.bodyBottom, sr.contentY + sr.contentH);
				if (clipBottom > clipTop) {
					context.enableScissor(sr.x, clipTop, sr.x + sr.w, clipBottom);
					sr.section.renderContent(context, this.textRenderer, sr.x, sr.contentY, sr.w, mouseX, mouseY, theme, t, dt);
					context.disableScissor();
				}
			}
		}
		context.disableScissor();

		if (maxScroll > 0.5f) {
			int trackH = layout.bodyH - 4;
			int thumbH = Math.max(18, Math.round(trackH * (layout.bodyH / (float) layout.totalContentH)));
			int thumbY = layout.bodyY + 2 + Math.round((trackH - thumbH) * (this.scrollOffset / maxScroll));
			int barX = layout.panelX + layout.panelW - 5;
			context.fill(barX, layout.bodyY + 2, barX + 2, layout.bodyBottom - 2, 0x25FFFFFF);
			context.fill(barX, thumbY, barX + 2, thumbY + thumbH, theme.accent);
		}

		// Footer hint
		Text hint = Text.translatable("gui.preuseutilities.footer_hint");
		int hw = this.textRenderer.getWidth(hint);
		context.drawText(this.textRenderer, hint, layout.panelX + (layout.panelW - hw) / 2, layout.panelY + layout.panelH - 10, theme.textDim, false);
	}

	private void ctxDrawDim(DrawContext context, String text, int x, int y, int color) {
		context.drawText(this.textRenderer, text, x, y, color, false);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		double mx = click.x();
		double my = click.y();
		int button = click.button();

		for (Section section : this.sections) {
			section.unfocusInputs();
		}

		Layout layout = computeLayout();

		int closeX = layout.panelX + layout.panelW - 20;
		int closeY = layout.panelY + 6;
		if (button == 0 && mx >= closeX && mx < closeX + 14 && my >= closeY && my < closeY + 14) {
			this.close();
			return true;
		}

		if (mx >= layout.bodyX && mx < layout.bodyX + layout.bodyW && my >= layout.bodyY && my < layout.bodyBottom) {
			for (SectionRect sr : layout.sectionRects) {
				if (mx >= sr.x && mx < sr.x + sr.w && my >= sr.headerY && my < sr.headerY + Section.HEADER_HEIGHT) {
					boolean handled = sr.section.mouseClickedHeader(sr.x, sr.headerY, sr.w, mx, my, button);
					if (handled) {
						saveSessionStates();
					}
					return handled;
				}
				if (sr.contentH > 0 && mx >= sr.x && mx < sr.x + sr.w && my >= sr.contentY && my < sr.contentY + sr.contentH) {
					if (sr.section.mouseClickedContent(sr.x, sr.contentY, sr.w, mx, my, button)) {
						return true;
					}
				}
			}
		}

		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		Layout layout = computeLayout();
		for (SectionRect sr : layout.sectionRects) {
			if (sr.section.mouseDragged(sr.x, sr.contentY, sr.w, click.x(), click.y(), click.button())) {
				return true;
			}
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		boolean handled = false;
		for (Section section : this.sections) {
			if (section.mouseReleased(click.x(), click.y(), click.button())) {
				handled = true;
			}
		}
		return handled || super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		Layout layout = computeLayout();
		if (mouseX >= layout.bodyX && mouseX < layout.bodyX + layout.bodyW && mouseY >= layout.bodyY && mouseY < layout.bodyBottom) {
			for (SectionRect sr : layout.sectionRects) {
				if (sr.contentH > 0 && sr.section.isExpanded()
					&& mouseX >= sr.x && mouseX < sr.x + sr.w
					&& mouseY >= sr.contentY && mouseY < sr.contentY + sr.contentH) {
					if (sr.section.mouseScrolled(sr.x, sr.contentY, sr.w, mouseX, mouseY, verticalAmount)) {
						return true;
					}
				}
			}
			float maxScroll = Math.max(0.0f, layout.totalContentH - layout.bodyH);
			if (maxScroll > 0.5f) {
				this.targetScroll = MathHelper.clamp(this.targetScroll - (float) verticalAmount * 28.0f, 0.0f, maxScroll);
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean charTyped(CharInput input) {
		for (Section section : this.sections) {
			if (section.charTyped(input)) {
				return true;
			}
		}
		return super.charTyped(input);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		for (Section section : this.sections) {
			if (section.keyPressed(input)) {
				return true;
			}
		}
		return super.keyPressed(input);
	}

	private Layout computeLayout() {
		int panelW = Math.min(380, this.width - 20);
		int panelX = (this.width - panelW) / 2;
		int panelY = 10;
		int panelBottom = this.height - 10;
		int panelH = Math.max(120, panelBottom - panelY);

		int bodyX = panelX + 8;
		int bodyY = panelY + TITLE_BAR_H + 3;
		int bodyW = panelW - 16;
		int bodyBottom = panelY + panelH - FOOTER_H;
		int bodyH = Math.max(20, bodyBottom - bodyY);

		List<SectionRect> rects = new ArrayList<>(this.sections.size());
		int curY = bodyY - Math.round(this.scrollOffset);
		int totalH = 0;
		for (int i = 0; i < this.sections.size(); i++) {
			Section section = this.sections.get(i);
			int animContentH = section.animatedContentHeight(bodyW);
			rects.add(new SectionRect(section, bodyX, curY, bodyW, curY + Section.HEADER_HEIGHT, animContentH));
			int sectionH = Section.HEADER_HEIGHT + animContentH;
			curY += sectionH + SECTION_GAP;
			totalH += sectionH + (i < this.sections.size() - 1 ? SECTION_GAP : 0);
		}

		return new Layout(panelX, panelY, panelW, panelH, bodyX, bodyY, bodyW, bodyBottom, bodyH, totalH, rects);
	}

	private record SectionRect(Section section, int x, int headerY, int w, int contentY, int contentH) {
	}

	private record Layout(
		int panelX,
		int panelY,
		int panelW,
		int panelH,
		int bodyX,
		int bodyY,
		int bodyW,
		int bodyBottom,
		int bodyH,
		int totalContentH,
		List<SectionRect> sectionRects
	) {
	}
}
