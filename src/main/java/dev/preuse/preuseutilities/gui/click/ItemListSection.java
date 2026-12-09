package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public abstract class ItemListSection extends Section {
	protected static final int VISIBLE_ROWS = 6;
	protected static final int ROW_HEIGHT = 20;
	protected static final int LIST_HEIGHT = VISIBLE_ROWS * ROW_HEIGHT;
	private static final int TOOLBAR_HEIGHT = 20;
	private static final int CONTENT_HEIGHT = 4 + TOOLBAR_HEIGHT + 3 + LIST_HEIGHT + 4;

	protected record ItemEntry(Item item, String displayName, String lowerName, String lowerId) {
	}

	private static List<ItemEntry> cachedAllItems;

	protected final SearchBox searchBox;
	protected final HoverTracker hover = new HoverTracker();
	protected final List<ItemEntry> filteredItems = new ArrayList<>();
	protected boolean showSelectedOnly = false;
	protected float scrollOffset = 0.0f;
	protected float targetScroll = 0.0f;
	protected float masterSwitchAnim;

	protected ItemListSection(String id, Text title, boolean initialExpanded, boolean initialMasterEnabled) {
		super(id, title, initialExpanded);
		this.masterSwitchAnim = initialMasterEnabled ? 1.0f : 0.0f;
		this.searchBox = new SearchBox(query -> {
			this.targetScroll = 0.0f;
			this.scrollOffset = 0.0f;
			recomputeFilter();
		});
		recomputeFilter();
	}

	private static List<ItemEntry> getAllItems() {
		if (cachedAllItems == null) {
			List<ItemEntry> list = new ArrayList<>();
			for (Item item : Registries.ITEM) {
				if (item != Items.AIR) {
					String name = item.getName().getString();
					String idStr = Registries.ITEM.getId(item).toString();
					list.add(new ItemEntry(item, name, name.toLowerCase(Locale.ROOT), idStr.toLowerCase(Locale.ROOT)));
				}
			}
			list.sort(Comparator.comparing(ItemEntry::displayName, String.CASE_INSENSITIVE_ORDER));
			cachedAllItems = List.copyOf(list);
		}
		return cachedAllItems;
	}

	protected abstract boolean isMasterEnabled();

	protected abstract void toggleMasterEnabled();

	protected abstract boolean isItemSelected(Item item);

	protected abstract int getRightControlReservedWidth();

	protected abstract void renderRowControls(
		DrawContext ctx,
		TextRenderer tr,
		ItemEntry entry,
		int rowX,
		int rowY,
		int rowW,
		int mouseX,
		int mouseY,
		GuiTheme theme,
		float dt
	);

	protected abstract boolean handleRowClick(ItemEntry entry, int rowX, int rowY, int rowW, double mx, double my, int button);

	protected void recomputeFilter() {
		this.filteredItems.clear();
		String q = this.searchBox.getQuery().trim().toLowerCase(Locale.ROOT);
		for (ItemEntry entry : getAllItems()) {
			if (this.showSelectedOnly && !isItemSelected(entry.item())) {
				continue;
			}
			if (!q.isEmpty() && !entry.lowerName().contains(q) && !entry.lowerId().contains(q)) {
				continue;
			}
			this.filteredItems.add(entry);
		}
		float maxScroll = Math.max(0.0f, this.filteredItems.size() * ROW_HEIGHT - LIST_HEIGHT);
		this.targetScroll = MathHelper.clamp(this.targetScroll, 0.0f, maxScroll);
		this.scrollOffset = MathHelper.clamp(this.scrollOffset, 0.0f, maxScroll);
	}

	@Override
	public int contentHeight(int width) {
		return CONTENT_HEIGHT;
	}

	@Override
	protected void renderHeaderExtra(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float dt) {
		boolean enabled = isMasterEnabled();
		this.masterSwitchAnim = UiRender.approach(this.masterSwitchAnim, enabled ? 1.0f : 0.0f, dt, 14.0f);
		UiRender.toggleSwitch(ctx, x + w - 26, y + 5, enabled, this.masterSwitchAnim, theme);
	}

	@Override
	public boolean mouseClickedHeader(int x, int y, int w, double mx, double my, int button) {
		int switchX = x + w - 26;
		if (button == 0 && mx >= switchX - 4 && mx <= x + w - 2 && my >= y + 2 && my <= y + HEADER_HEIGHT - 2) {
			toggleMasterEnabled();
			return true;
		}
		return super.mouseClickedHeader(x, y, w, mx, my, button);
	}

	@Override
	public void renderContent(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, GuiTheme theme, float t, float dt) {
		int toolbarY = y + 4;
		int filterW = 54;
		int searchW = Math.max(60, w - filterW - 12);
		this.searchBox.render(ctx, tr, x + 4, toolbarY, searchW, TOOLBAR_HEIGHT - 3, theme);

		int filterX = x + w - filterW - 4;
		boolean filterHover = mouseX >= filterX && mouseX < filterX + filterW
			&& mouseY >= toolbarY && mouseY < toolbarY + TOOLBAR_HEIGHT - 3;
		float filterAnim = this.hover.update("filter", filterHover, dt);
		int filterBg = this.showSelectedOnly
			? UiRender.lerpColor(theme.accent, theme.accent2, filterAnim * 0.3f)
			: UiRender.lerpColor(0x45000000, UiRender.withAlpha(theme.accent, 0x35), filterAnim);
		UiRender.roundRect(ctx, filterX, toolbarY, filterW, TOOLBAR_HEIGHT - 3, filterBg);
		UiRender.outline(ctx, filterX, toolbarY, filterW, TOOLBAR_HEIGHT - 3,
			this.showSelectedOnly ? theme.accent : UiRender.withAlpha(theme.border, 0x80));
		Text filterLabel = Text.translatable(this.showSelectedOnly ? "gui.preuseutilities.filter.selected_short" : "gui.preuseutilities.filter.all_short");
		int filterTextColor = this.showSelectedOnly ? 0xFF101014 : theme.text;
		int labelW = tr.getWidth(filterLabel);
		ctx.drawText(tr, filterLabel, filterX + (filterW - labelW) / 2, toolbarY + 4, filterTextColor, !this.showSelectedOnly);

		int listX = x + 4;
		int listY = toolbarY + TOOLBAR_HEIGHT;
		int listW = w - 8;
		float maxScroll = Math.max(0.0f, this.filteredItems.size() * ROW_HEIGHT - LIST_HEIGHT);
		this.targetScroll = MathHelper.clamp(this.targetScroll, 0.0f, maxScroll);
		this.scrollOffset = UiRender.approach(this.scrollOffset, this.targetScroll, dt, 16.0f);

		UiRender.roundRect(ctx, listX, listY, listW, LIST_HEIGHT, 0x30000000);
		UiRender.outline(ctx, listX, listY, listW, LIST_HEIGHT, UiRender.withAlpha(theme.border, 0x55));

		boolean hasScrollbar = maxScroll > 0.5f;
		int rowW = hasScrollbar ? listW - 5 : listW - 2;
		int maxNameW = Math.max(24, rowW - 25 - getRightControlReservedWidth());

		ctx.enableScissor(listX + 1, listY + 1, listX + listW - 1, listY + LIST_HEIGHT - 1);
		int scrollInt = Math.round(this.scrollOffset);
		int firstIdx = Math.max(0, scrollInt / ROW_HEIGHT);
		int lastIdx = Math.min(this.filteredItems.size(), (scrollInt + LIST_HEIGHT) / ROW_HEIGHT + 2);
		for (int i = firstIdx; i < lastIdx; i++) {
			ItemEntry entry = this.filteredItems.get(i);
			int rowX = listX + 1;
			int rowY = listY + i * ROW_HEIGHT - scrollInt;
			if (rowY + ROW_HEIGHT <= listY || rowY >= listY + LIST_HEIGHT) {
				continue;
			}
			if ((i & 1) == 1) {
				ctx.fill(rowX, rowY, rowX + rowW, rowY + ROW_HEIGHT, theme.rowAlt());
			}
			boolean rowHovered = mouseX >= rowX && mouseX < rowX + rowW
				&& mouseY >= Math.max(rowY, listY) && mouseY < Math.min(rowY + ROW_HEIGHT, listY + LIST_HEIGHT);
			float rHover = this.hover.update("row:" + i, rowHovered, dt);
			if (rHover > 0.01f) {
				ctx.fill(rowX, rowY, rowX + rowW, rowY + ROW_HEIGHT, UiRender.mulAlpha(theme.hover(), rHover));
			}

			ctx.drawItem(new ItemStack(entry.item()), rowX + 3, rowY + 2);
			String name = tr.trimToWidth(entry.displayName(), maxNameW);
			ctx.drawText(tr, name, rowX + 23, rowY + 6, theme.text, true);
			renderRowControls(ctx, tr, entry, rowX, rowY, rowW, mouseX, mouseY, theme, dt);
		}
		ctx.disableScissor();

		if (hasScrollbar) {
			int trackH = LIST_HEIGHT - 4;
			int thumbH = Math.max(16, Math.round(trackH * (LIST_HEIGHT / (float) (this.filteredItems.size() * ROW_HEIGHT))));
			int thumbY = listY + 2 + Math.round((trackH - thumbH) * (this.scrollOffset / maxScroll));
			int barX = listX + listW - 3;
			ctx.fill(barX, listY + 2, barX + 2, listY + LIST_HEIGHT - 2, 0x30FFFFFF);
			ctx.fill(barX, thumbY, barX + 2, thumbY + thumbH, theme.accent);
		}
	}

	@Override
	public boolean mouseClickedContent(int x, int y, int w, double mx, double my, int button) {
		if (this.searchBox.mouseClicked(mx, my, button)) {
			return true;
		}
		int toolbarY = y + 4;
		int filterW = 54;
		int filterX = x + w - filterW - 4;
		if (button == 0 && mx >= filterX && mx < filterX + filterW && my >= toolbarY && my < toolbarY + TOOLBAR_HEIGHT - 4) {
			this.showSelectedOnly = !this.showSelectedOnly;
			this.targetScroll = 0.0f;
			this.scrollOffset = 0.0f;
			recomputeFilter();
			return true;
		}

		int listX = x + 4;
		int listY = toolbarY + TOOLBAR_HEIGHT;
		int listW = w - 8;
		if (mx >= listX && mx < listX + listW && my >= listY && my < listY + LIST_HEIGHT) {
			float maxScroll = Math.max(0.0f, this.filteredItems.size() * ROW_HEIGHT - LIST_HEIGHT);
			boolean hasScrollbar = maxScroll > 0.5f;
			int rowW = hasScrollbar ? listW - 5 : listW - 2;
			int scrollInt = Math.round(this.scrollOffset);
			int rowX = listX + 1;
			int idx = (int) Math.floor((my - listY + scrollInt) / ROW_HEIGHT);
			if (idx >= 0 && idx < this.filteredItems.size()) {
				int rowY = listY + idx * ROW_HEIGHT - scrollInt;
				return handleRowClick(this.filteredItems.get(idx), rowX, rowY, rowW, mx, my, button);
			}
		}
		return false;
	}

	@Override
	public boolean isMouseOverInnerScroll(int contentX, int contentY, int contentW, double mx, double my) {
		int listX = contentX + 4;
		int listY = contentY + 4 + TOOLBAR_HEIGHT;
		int listW = contentW - 8;
		return mx >= listX && mx < listX + listW && my >= listY && my < listY + LIST_HEIGHT;
	}

	@Override
	public boolean mouseScrolled(int contentX, int contentY, int contentW, double mx, double my, double verticalAmount) {
		if (!isMouseOverInnerScroll(contentX, contentY, contentW, mx, my)) {
			return false;
		}
		float maxScroll = Math.max(0.0f, this.filteredItems.size() * ROW_HEIGHT - LIST_HEIGHT);
		if (maxScroll <= 0.5f) {
			return false;
		}
		this.targetScroll = MathHelper.clamp(this.targetScroll - (float) verticalAmount * (ROW_HEIGHT * 2.0f), 0.0f, maxScroll);
		return true;
	}

	@Override
	public boolean charTyped(CharInput input) {
		return this.searchBox.charTyped(input);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		return this.searchBox.keyPressed(input);
	}

	@Override
	public void unfocusInputs() {
		this.searchBox.unfocus();
	}

	@Override
	public boolean hasFocusedInput() {
		return this.searchBox.isFocused();
	}
}
