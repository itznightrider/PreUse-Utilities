package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.sky.CustomSky;
import net.minecraft.client.MinecraftClient;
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
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class PreUseMenuScreen extends PreUseBaseScreen {
	private enum Tab {
		ITEM_UTILITIES("gui.preuseutilities.tab.item_utilities"),
		DROP_TWEAKS("gui.preuseutilities.tab.drop_tweaks"),
		CUSTOM_SKIES("gui.preuseutilities.tab.custom_skies");

		final String key;

		Tab(String key) {
			this.key = key;
		}
	}

	/** Per-item data computed once (per language) instead of on every keystroke or frame. */
	private record ItemEntry(Item item, String name, String searchName, String searchId) {
	}

	/** A visible row; the icon stack is created when the page is built, not every frame. */
	private record RowEntry(ItemEntry entry, ItemStack stack, String displayName, int x, int y, int width) {
	}

	private static final int ROW_HEIGHT = 22;
	private static final int SCALE_STEPS = Math.round((PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE) / PreUseConfig.SCALE_STEP);
	private static final int TIME_STEPS = 96; // 24000 / 250

	private static Tab activeTab = Tab.ITEM_UTILITIES;

	private static List<ItemEntry> cachedEntries;
	private static String cachedLanguage;

	private final List<ItemEntry> allItems;
	private final List<ClickableWidget> rowWidgets = new ArrayList<>();
	private final List<RowEntry> visibleRows = new ArrayList<>();

	private String query = "";
	private boolean showSelectedOnly = false;
	private int page = 0;
	private int totalPages = 1;
	private Text pageLabel = Text.empty();
	private Text skyHeader = Text.empty();

	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int contentX;
	private int contentY;
	private int contentW;
	private int contentBottom;

	private ButtonWidget activeTabButton;
	private ButtonWidget prevButton;
	private ButtonWidget nextButton;
	private ButtonWidget selectedSkyButton;
	private ValueSlider timeSlider;
	private final List<ButtonWidget> presetButtons = new ArrayList<>();

	public PreUseMenuScreen(Screen parent) {
		super(Text.translatable("gui.preuseutilities.title"), parent);
		this.allItems = getItemEntries();
	}

	private static List<ItemEntry> getItemEntries() {
		String language = MinecraftClient.getInstance().getLanguageManager().getLanguage();
		if (cachedEntries != null && Objects.equals(language, cachedLanguage)) {
			return cachedEntries;
		}
		List<ItemEntry> entries = new ArrayList<>();
		for (Item item : Registries.ITEM) {
			if (item == Items.AIR) {
				continue;
			}
			String name = item.getName().getString();
			String id = Registries.ITEM.getId(item).toString();
			entries.add(new ItemEntry(item, name, name.toLowerCase(Locale.ROOT), id.toLowerCase(Locale.ROOT)));
		}
		entries.sort(Comparator.comparing(ItemEntry::name, String.CASE_INSENSITIVE_ORDER));
		cachedEntries = List.copyOf(entries);
		cachedLanguage = language;
		return cachedEntries;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	protected void init() {
		this.rowWidgets.clear();
		this.visibleRows.clear();
		this.presetButtons.clear();
		this.activeTabButton = null;
		this.prevButton = null;
		this.nextButton = null;
		this.selectedSkyButton = null;
		this.timeSlider = null;

		this.panelW = Math.min(360, this.width - 20);
		this.panelH = Math.min(226, this.height - 16);
		this.panelX = (this.width - this.panelW) / 2;
		this.panelY = (this.height - this.panelH) / 2;

		this.contentX = this.panelX + 8;
		this.contentY = this.panelY + 50;
		this.contentW = this.panelW - 16;
		this.contentBottom = this.panelY + this.panelH - 8;

		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.done"),
			button -> this.close()
		).dimensions(this.panelX + this.panelW - 50, this.panelY + 4, 44, 16).build());

		// 3 static tab buttons
		Tab[] tabs = Tab.values();
		int tabGap = 4;
		int tabW = (this.contentW - (tabs.length - 1) * tabGap) / tabs.length;
		int tabY = this.panelY + 24;
		for (int i = 0; i < tabs.length; i++) {
			Tab tab = tabs[i];
			int tx = this.contentX + i * (tabW + tabGap);
			ButtonWidget tabBtn = ButtonWidget.builder(
				Text.translatable(tab.key),
				button -> {
					activeTab = tab;
					this.page = 0;
					this.clearAndInit();
				}
			).dimensions(tx, tabY, tabW, 18).build();
			if (tab == activeTab) {
				tabBtn.active = false;
				this.activeTabButton = tabBtn;
			}
			this.addDrawableChild(tabBtn);
		}

		if (activeTab == Tab.CUSTOM_SKIES) {
			initCustomSkiesTab();
		} else {
			initItemListTab();
		}
	}

	private void initItemListTab() {
		PreUseConfig config = PreUseConfig.get();
		boolean isScaleTab = activeTab == Tab.ITEM_UTILITIES;

		String masterKey = isScaleTab ? "gui.preuseutilities.master.enlarge" : "gui.preuseutilities.master.drop";
		boolean masterState = isScaleTab ? config.isEnlargeEnabled() : config.isDropProtectionEnabled();
		this.addDrawableChild(ButtonWidget.builder(
			toggleText(masterKey, masterState),
			button -> {
				boolean next = isScaleTab ? !config.isEnlargeEnabled() : !config.isDropProtectionEnabled();
				if (isScaleTab) {
					config.setEnlargeEnabled(next);
				} else {
					config.setDropProtectionEnabled(next);
				}
				button.setMessage(toggleText(masterKey, next));
			}
		).dimensions(this.contentX, this.contentY, 134, 18).build());

		int searchX = this.contentX + 138;
		int filterW = 64;
		int searchW = Math.max(50, this.contentW - 138 - filterW - 4);
		TextFieldWidget searchField = new TextFieldWidget(
			this.textRenderer,
			searchX,
			this.contentY,
			searchW,
			18,
			Text.translatable("gui.preuseutilities.search_placeholder")
		);
		searchField.setPlaceholder(Text.translatable("gui.preuseutilities.search_placeholder"));
		searchField.setMaxLength(80);
		searchField.setText(this.query);
		searchField.setChangedListener(newQuery -> {
			if (newQuery.equals(this.query)) {
				return;
			}
			this.query = newQuery;
			this.page = 0;
			rebuildItemRows();
		});
		this.addDrawableChild(searchField);

		this.addDrawableChild(ButtonWidget.builder(
			filterText(),
			button -> {
				this.showSelectedOnly = !this.showSelectedOnly;
				this.page = 0;
				button.setMessage(filterText());
				rebuildItemRows();
			}
		).dimensions(this.contentX + this.contentW - filterW, this.contentY, filterW, 18).build());

		int bottomY = this.contentBottom - 18;
		this.prevButton = this.addDrawableChild(ButtonWidget.builder(
			Text.literal("<"),
			button -> {
				if (this.page > 0) {
					this.page--;
					rebuildItemRows();
				}
			}
		).dimensions(this.contentX, bottomY, 22, 18).build());

		this.nextButton = this.addDrawableChild(ButtonWidget.builder(
			Text.literal(">"),
			button -> {
				if (this.page < this.totalPages - 1) {
					this.page++;
					rebuildItemRows();
				}
			}
		).dimensions(this.contentX + this.contentW - 22, bottomY, 22, 18).build());

		rebuildItemRows();
	}

	private void rebuildItemRows() {
		for (ClickableWidget w : this.rowWidgets) {
			this.remove(w);
		}
		this.rowWidgets.clear();
		this.visibleRows.clear();

		PreUseConfig config = PreUseConfig.get();
		boolean isScaleTab = activeTab == Tab.ITEM_UTILITIES;
		String q = this.query.trim().toLowerCase(Locale.ROOT);

		List<ItemEntry> filtered = new ArrayList<>();
		for (ItemEntry entry : this.allItems) {
			if (this.showSelectedOnly && !(isScaleTab ? config.isScaled(entry.item()) : config.isBlocked(entry.item()))) {
				continue;
			}
			if (!q.isEmpty() && !entry.searchName().contains(q) && !entry.searchId().contains(q)) {
				continue;
			}
			filtered.add(entry);
		}

		int rowsStartY = this.contentY + 23;
		int rowsEndY = this.contentBottom - 22;
		int rowsPerPage = Math.max(1, (rowsEndY - rowsStartY) / ROW_HEIGHT);
		this.totalPages = Math.max(1, (filtered.size() + rowsPerPage - 1) / rowsPerPage);
		this.page = MathHelper.clamp(this.page, 0, this.totalPages - 1);
		this.pageLabel = Text.translatable("gui.preuseutilities.page", this.page + 1, this.totalPages);

		if (this.prevButton != null) {
			this.prevButton.active = this.page > 0;
		}
		if (this.nextButton != null) {
			this.nextButton.active = this.page < this.totalPages - 1;
		}

		int maxNameW = Math.max(24, isScaleTab ? this.contentW - 166 : this.contentW - 104);
		int startIdx = this.page * rowsPerPage;
		int endIdx = Math.min(filtered.size(), startIdx + rowsPerPage);
		for (int i = startIdx; i < endIdx; i++) {
			ItemEntry entry = filtered.get(i);
			int rowY = rowsStartY + (i - startIdx) * ROW_HEIGHT;
			String displayName = this.textRenderer.trimToWidth(entry.name(), maxNameW);
			this.visibleRows.add(new RowEntry(entry, new ItemStack(entry.item()), displayName, this.contentX, rowY, this.contentW));
			if (isScaleTab) {
				addScaleRowWidgets(entry.item(), this.contentX, rowY, this.contentW);
			} else {
				addDropRowWidgets(entry.item(), this.contentX, rowY, this.contentW);
			}
		}
	}

	private void addScaleRowWidgets(Item item, int rowX, int rowY, int rowW) {
		PreUseConfig config = PreUseConfig.get();
		boolean enabled = config.isScaled(item);
		float scale = config.getConfiguredScale(item);

		int toggleW = 36;
		int sliderW = 98;
		int sliderX = rowX + rowW - toggleW - sliderW - 6;

		ValueSlider slider = new ValueSlider(
			sliderX,
			rowY + 2,
			sliderW,
			18,
			scaleToNorm(scale),
			norm -> Text.translatable("gui.preuseutilities.scale", String.format(Locale.ROOT, "%.2f", normToScale(norm))),
			norm -> {
				if (config.isScaled(item)) {
					config.setScale(item, normToScale(norm));
				}
			}
		);
		slider.active = enabled;
		addRowWidget(slider);

		addRowWidget(ButtonWidget.builder(
			onOffText(enabled),
			button -> {
				if (config.isScaled(item)) {
					config.removeScale(item);
				} else {
					config.setScale(item, normToScale(slider.getNormalizedValue()));
				}
				rebuildItemRows();
			}
		).dimensions(rowX + rowW - toggleW - 2, rowY + 2, toggleW, 18).build());
	}

	private void addDropRowWidgets(Item item, int rowX, int rowY, int rowW) {
		PreUseConfig config = PreUseConfig.get();
		boolean blocked = config.isBlocked(item);
		int btnW = 74;

		addRowWidget(ButtonWidget.builder(
			blockedText(blocked),
			button -> {
				boolean next = !config.isBlocked(item);
				config.setBlocked(item, next);
				button.setMessage(blockedText(next));
				if (this.showSelectedOnly && !next) {
					rebuildItemRows();
				}
			}
		).dimensions(rowX + rowW - btnW - 2, rowY + 2, btnW, 18).build());
	}

	private void initCustomSkiesTab() {
		PreUseConfig config = PreUseConfig.get();
		CustomSky[] skies = CustomSky.values();
		CustomSky activeSky = config.getCustomSky();
		this.skyHeader = Text.translatable("gui.preuseutilities.sky.selected", activeSky.getDisplayName());

		int cols = 3;
		int gap = 4;
		int btnW = (this.contentW - (cols - 1) * gap) / cols;
		int btnH = 18;
		int gridY = this.contentY + 14;

		for (int i = 0; i < skies.length; i++) {
			CustomSky sky = skies[i];
			int col = i % cols;
			int row = i / cols;
			int bx = this.contentX + col * (btnW + gap);
			int by = gridY + row * (btnH + 3);
			boolean selected = sky == activeSky;

			ButtonWidget btn = ButtonWidget.builder(
				skyButtonText(sky, selected),
				b -> {
					config.setCustomSky(sky);
					this.clearAndInit();
				}
			).dimensions(bx, by, btnW, btnH).build();
			if (selected) {
				this.selectedSkyButton = btn;
			}
			this.addDrawableChild(btn);
		}

		// Time Override section
		int timeY = this.contentY + 88;
		boolean overrideOn = config.isTimeOverrideEnabled();
		long overrideTicks = config.getTimeOverrideTicks();

		this.addDrawableChild(ButtonWidget.builder(
			toggleText("gui.preuseutilities.time_override", overrideOn),
			button -> {
				boolean next = !config.isTimeOverrideEnabled();
				config.setTimeOverrideEnabled(next);
				button.setMessage(toggleText("gui.preuseutilities.time_override", next));
				if (this.timeSlider != null) {
					this.timeSlider.active = next;
				}
				for (ButtonWidget preset : this.presetButtons) {
					preset.active = next;
				}
			}
		).dimensions(this.contentX, timeY, 134, 18).build());

		this.timeSlider = this.addDrawableChild(new ValueSlider(
			this.contentX + 138,
			timeY,
			this.contentW - 138,
			18,
			ticksToNorm(overrideTicks),
			norm -> formatTimeLabel(normToTicks(norm)),
			norm -> config.setTimeOverrideTicks(normToTicks(norm))
		));
		this.timeSlider.active = overrideOn;

		int presetY = timeY + 22;
		int presetW = (this.contentW - 3 * gap) / 4;
		addTimePreset(this.contentX, presetY, presetW, "gui.preuseutilities.preset.sunrise", 0L, overrideOn);
		addTimePreset(this.contentX + presetW + gap, presetY, presetW, "gui.preuseutilities.preset.noon", 6000L, overrideOn);
		addTimePreset(this.contentX + 2 * (presetW + gap), presetY, presetW, "gui.preuseutilities.preset.sunset", 12500L, overrideOn);
		addTimePreset(this.contentX + 3 * (presetW + gap), presetY, presetW, "gui.preuseutilities.preset.night", 18000L, overrideOn);
	}

	private void addTimePreset(int x, int y, int w, String key, long ticks, boolean enabled) {
		ButtonWidget btn = ButtonWidget.builder(
			Text.translatable(key),
			button -> {
				PreUseConfig.get().setTimeOverrideTicks(ticks);
				if (this.timeSlider != null) {
					this.timeSlider.setNormalizedValue(ticksToNorm(ticks));
				}
			}
		).dimensions(x, y, w, 18).build();
		btn.active = enabled;
		this.presetButtons.add(this.addDrawableChild(btn));
	}

	private <T extends ClickableWidget> T addRowWidget(T widget) {
		this.addDrawableChild(widget);
		this.rowWidgets.add(widget);
		return widget;
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		if (this.client != null && this.client.world != null) {
			context.fill(0, 0, this.width, this.height, 0x90000000);
		} else {
			super.renderBackground(context, mouseX, mouseY, deltaTicks);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		// Static dark translucent panel with crisp 1px border
		context.fill(this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 0xCC121216);
		context.drawStrokedRectangle(this.panelX, this.panelY, this.panelW, this.panelH, 0xFF5A5A60);
		context.drawHorizontalLine(this.panelX + 6, this.panelX + this.panelW - 7, this.panelY + 45, 0xFF45454B);

		if (activeTab != Tab.CUSTOM_SKIES) {
			for (RowEntry row : this.visibleRows) {
				context.fill(row.x, row.y, row.x + row.width, row.y + ROW_HEIGHT - 1, 0x45000000);
			}
		} else {
			context.drawHorizontalLine(this.contentX, this.contentX + this.contentW - 1, this.contentY + 81, 0xFF45454B);
		}

		super.render(context, mouseX, mouseY, deltaTicks);

		context.drawTextWithShadow(this.textRenderer, this.title, this.panelX + 10, this.panelY + 8, 0xFFFFFFFF);

		if (this.activeTabButton != null) {
			int ax = this.activeTabButton.getX();
			int ay = this.activeTabButton.getY() + this.activeTabButton.getHeight();
			context.drawHorizontalLine(ax, ax + this.activeTabButton.getWidth() - 1, ay - 1, 0xFFFFFFFF);
		}

		if (activeTab == Tab.CUSTOM_SKIES) {
			context.drawTextWithShadow(this.textRenderer, this.skyHeader, this.contentX, this.contentY + 2, 0xFFCCCCCC);

			if (this.selectedSkyButton != null) {
				context.drawStrokedRectangle(
					this.selectedSkyButton.getX() - 1,
					this.selectedSkyButton.getY() - 1,
					this.selectedSkyButton.getWidth() + 2,
					this.selectedSkyButton.getHeight() + 2,
					0xFFFFFFFF
				);
			}
		} else {
			for (RowEntry row : this.visibleRows) {
				context.drawItem(row.stack, row.x + 2, row.y + 3);
				context.drawTextWithShadow(this.textRenderer, row.displayName, row.x + 22, row.y + 7, 0xFFFFFFFF);
			}
			context.drawCenteredTextWithShadow(this.textRenderer, this.pageLabel, this.panelX + this.panelW / 2, this.contentBottom - 13, 0xFFCCCCCC);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (activeTab != Tab.CUSTOM_SKIES) {
			if (verticalAmount > 0 && this.page > 0) {
				this.page--;
				rebuildItemRows();
				return true;
			}
			if (verticalAmount < 0 && this.page < this.totalPages - 1) {
				this.page++;
				rebuildItemRows();
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private Text filterText() {
		return Text.translatable(this.showSelectedOnly ? "gui.preuseutilities.filter.selected" : "gui.preuseutilities.filter.all");
	}

	private static Text toggleText(String key, boolean enabled) {
		Text state = onOffText(enabled);
		return Text.translatable(key, state);
	}

	private static Text onOffText(boolean enabled) {
		return Text.translatable(enabled ? "gui.preuseutilities.on" : "gui.preuseutilities.off")
			.formatted(enabled ? Formatting.GREEN : Formatting.RED);
	}

	private static Text blockedText(boolean blocked) {
		return Text.translatable(blocked ? "gui.preuseutilities.blocked" : "gui.preuseutilities.allowed")
			.formatted(blocked ? Formatting.RED : Formatting.GREEN);
	}

	private static Text skyButtonText(CustomSky sky, boolean selected) {
		return selected
			? sky.getDisplayName().copy().formatted(Formatting.GREEN)
			: sky.getDisplayName();
	}

	private static double scaleToNorm(float scale) {
		return MathHelper.clamp((PreUseConfig.clampScale(scale) - PreUseConfig.MIN_SCALE) / (PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE), 0.0, 1.0);
	}

	private static float normToScale(double norm) {
		int step = (int) Math.round(MathHelper.clamp(norm, 0.0, 1.0) * SCALE_STEPS);
		return PreUseConfig.MIN_SCALE + step * PreUseConfig.SCALE_STEP;
	}

	private static double ticksToNorm(long ticks) {
		return MathHelper.clamp(ticks / 24000.0, 0.0, 1.0);
	}

	private static long normToTicks(double norm) {
		int step = (int) Math.round(MathHelper.clamp(norm, 0.0, 1.0) * TIME_STEPS);
		return step * 250L;
	}

	private static Text formatTimeLabel(long ticks) {
		String phaseKey;
		if (ticks < 2000 || ticks >= 23000) {
			phaseKey = "gui.preuseutilities.phase.sunrise";
		} else if (ticks < 11000) {
			phaseKey = "gui.preuseutilities.phase.day";
		} else if (ticks < 14000) {
			phaseKey = "gui.preuseutilities.phase.sunset";
		} else {
			phaseKey = "gui.preuseutilities.phase.night";
		}
		return Text.translatable("gui.preuseutilities.time_value", ticks, Text.translatable(phaseKey));
	}
}
