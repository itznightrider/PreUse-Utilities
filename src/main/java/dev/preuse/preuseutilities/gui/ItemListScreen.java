package dev.preuse.preuseutilities.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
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

public abstract class ItemListScreen extends PreUseBaseScreen {
	private static final int ROW_START_Y = 50;
	private static final int ROW_HEIGHT = 24;
	private static final int ROW_WIDTH = 320;
	private static final int BOTTOM_MARGIN = 36;

	protected final List<Item> allItems;
	private final List<ClickableWidget> rowWidgets = new ArrayList<>();
	private final List<RowEntry> visibleRows = new ArrayList<>();

	private TextFieldWidget searchField;
	private ButtonWidget filterButton;
	private ButtonWidget prevButton;
	private ButtonWidget nextButton;

	private String query = "";
	private boolean showConfiguredOnly = false;
	private int page = 0;
	private int totalPages = 1;

	protected ItemListScreen(Text title, Screen parent) {
		super(title, parent);
		List<Item> items = new ArrayList<>();
		for (Item item : Registries.ITEM) {
			if (item != Items.AIR) {
				items.add(item);
			}
		}
		items.sort(Comparator.comparing(item -> item.getName().getString(), String.CASE_INSENSITIVE_ORDER));
		this.allItems = List.copyOf(items);
	}

	protected abstract boolean isConfigured(Item item);

	protected abstract void addRowWidgets(Item item, int rowX, int rowY, int rowWidth);

	protected abstract int getNameMaxWidth();

	@Override
	protected void init() {
		this.rowWidgets.clear();
		this.visibleRows.clear();

		int centerX = this.width / 2;

		this.searchField = new TextFieldWidget(
			this.textRenderer,
			centerX - 100,
			22,
			200,
			20,
			Text.translatable("gui.preuseutilities.search_placeholder")
		);
		this.searchField.setPlaceholder(Text.translatable("gui.preuseutilities.search_placeholder"));
		this.searchField.setMaxLength(100);
		this.searchField.setText(this.query);
		this.searchField.setChangedListener(newQuery -> {
			this.query = newQuery;
			this.page = 0;
			this.rebuildRows();
		});
		this.addDrawableChild(this.searchField);

		this.filterButton = ButtonWidget.builder(
			filterText(),
			button -> {
				this.showConfiguredOnly = !this.showConfiguredOnly;
				this.page = 0;
				button.setMessage(filterText());
				this.rebuildRows();
			}
		).dimensions(centerX + 104, 22, 86, 20).build();
		this.addDrawableChild(this.filterButton);

		int bottomY = this.height - 28;
		this.prevButton = ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.prev_page"),
			button -> {
				if (this.page > 0) {
					this.page--;
					this.rebuildRows();
				}
			}
		).dimensions(centerX - 150, bottomY, 20, 20).build();
		this.addDrawableChild(this.prevButton);

		this.nextButton = ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.next_page"),
			button -> {
				if (this.page < this.totalPages - 1) {
					this.page++;
					this.rebuildRows();
				}
			}
		).dimensions(centerX - 50, bottomY, 20, 20).build();
		this.addDrawableChild(this.nextButton);

		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.done"),
			button -> this.close()
		).dimensions(centerX + 30, bottomY, 120, 20).build());

		this.rebuildRows();
	}

	protected void rebuildRows() {
		for (ClickableWidget widget : this.rowWidgets) {
			this.remove(widget);
		}
		this.rowWidgets.clear();
		this.visibleRows.clear();

		String normalizedQuery = this.query.trim().toLowerCase(Locale.ROOT);
		List<Item> filtered = new ArrayList<>();
		for (Item item : this.allItems) {
			if (this.showConfiguredOnly && !isConfigured(item)) {
				continue;
			}
			if (!normalizedQuery.isEmpty()) {
				String displayName = item.getName().getString().toLowerCase(Locale.ROOT);
				String id = Registries.ITEM.getId(item).toString().toLowerCase(Locale.ROOT);
				if (!displayName.contains(normalizedQuery) && !id.contains(normalizedQuery)) {
					continue;
				}
			}
			filtered.add(item);
		}

		int rowsPerPage = Math.max(1, (this.height - ROW_START_Y - BOTTOM_MARGIN) / ROW_HEIGHT);
		this.totalPages = Math.max(1, (filtered.size() + rowsPerPage - 1) / rowsPerPage);
		this.page = MathHelper.clamp(this.page, 0, this.totalPages - 1);

		this.prevButton.active = this.page > 0;
		this.nextButton.active = this.page < this.totalPages - 1;

		int rowX = this.width / 2 - ROW_WIDTH / 2;
		int startIndex = this.page * rowsPerPage;
		int endIndex = Math.min(filtered.size(), startIndex + rowsPerPage);
		for (int i = startIndex; i < endIndex; i++) {
			Item item = filtered.get(i);
			int rowY = ROW_START_Y + (i - startIndex) * ROW_HEIGHT;
			this.visibleRows.add(new RowEntry(item, rowX, rowY));
			addRowWidgets(item, rowX, rowY, ROW_WIDTH);
		}
	}

	protected <T extends ClickableWidget> T addRowWidget(T widget) {
		this.addDrawableChild(widget);
		this.rowWidgets.add(widget);
		return widget;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		super.render(context, mouseX, mouseY, deltaTicks);
		int centerX = this.width / 2;

		context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 8, 0xFFFFFFFF);

		int maxNameWidth = getNameMaxWidth();
		for (RowEntry row : this.visibleRows) {
			context.fill(row.x(), row.y(), row.x() + ROW_WIDTH, row.y() + 22, 0x40000000);
			context.drawItem(new ItemStack(row.item()), row.x() + 2, row.y() + 3);
			String name = this.textRenderer.trimToWidth(row.item().getName().getString(), maxNameWidth);
			context.drawTextWithShadow(this.textRenderer, name, row.x() + 24, row.y() + 7, 0xFFFFFFFF);
		}

		context.drawCenteredTextWithShadow(
			this.textRenderer,
			Text.translatable("gui.preuseutilities.page", this.page + 1, this.totalPages),
			centerX - 90,
			this.height - 22,
			0xFFCCCCCC
		);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (verticalAmount > 0 && this.page > 0) {
			this.page--;
			this.rebuildRows();
			return true;
		}
		if (verticalAmount < 0 && this.page < this.totalPages - 1) {
			this.page++;
			this.rebuildRows();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private Text filterText() {
		return Text.translatable(this.showConfiguredOnly ? "gui.preuseutilities.filter.selected" : "gui.preuseutilities.filter.all");
	}

	private record RowEntry(Item item, int x, int y) {
	}
}
