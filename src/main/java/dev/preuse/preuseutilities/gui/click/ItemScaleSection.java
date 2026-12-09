package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.render.UiRender;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ItemScaleSection extends ItemListSection {
	private static final int SLIDER_W = 80;

	private final Map<Item, Float> switchAnims = new HashMap<>();
	private Item draggedItem = null;
	private int draggedSliderX = 0;

	public ItemScaleSection(boolean initialExpanded) {
		super(
			"item_utilities",
			Text.translatable("gui.preuseutilities.section.item_utilities"),
			initialExpanded,
			PreUseConfig.get().isEnlargeEnabled()
		);
	}

	@Override
	protected boolean isMasterEnabled() {
		return PreUseConfig.get().isEnlargeEnabled();
	}

	@Override
	protected void toggleMasterEnabled() {
		PreUseConfig config = PreUseConfig.get();
		config.setEnlargeEnabled(!config.isEnlargeEnabled());
		config.save();
	}

	@Override
	protected boolean isItemSelected(Item item) {
		return PreUseConfig.get().isScaled(item);
	}

	@Override
	protected int getRightControlReservedWidth() {
		return 146;
	}

	@Override
	protected void renderRowControls(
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
	) {
		PreUseConfig config = PreUseConfig.get();
		Item item = entry.item();
		boolean scaled = config.isScaled(item);
		float scale = config.getConfiguredScale(item);

		int sliderX = rowX + rowW - 144;
		int trackY = rowY + 9;
		float ratio = MathHelper.clamp((scale - PreUseConfig.MIN_SCALE) / (PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE), 0.0f, 1.0f);
		int fillW = Math.round(SLIDER_W * ratio);
		int trackBg = 0x55000000;
		int trackFill = scaled ? theme.accent : UiRender.withAlpha(theme.textDim, 0x70);
		int knobColor = scaled ? 0xFFFFFFFF : UiRender.withAlpha(theme.textDim, 0xA0);

		ctx.fill(sliderX, trackY, sliderX + SLIDER_W, trackY + 2, trackBg);
		if (fillW > 0) {
			ctx.fill(sliderX, trackY, sliderX + fillW, trackY + 2, trackFill);
		}
		int knobX = sliderX + MathHelper.clamp(fillW - 3, 0, SLIDER_W - 6);
		UiRender.roundRect(ctx, knobX, rowY + 6, 6, 8, knobColor);

		String label = String.format(Locale.ROOT, "%.2fx", scale);
		int labelX = rowX + rowW - 58;
		ctx.drawText(tr, label, labelX, rowY + 6, scaled ? theme.text : theme.textDim, true);

		float anim = this.switchAnims.getOrDefault(item, scaled ? 1.0f : 0.0f);
		anim = UiRender.approach(anim, scaled ? 1.0f : 0.0f, dt, 14.0f);
		this.switchAnims.put(item, anim);
		UiRender.toggleSwitch(ctx, rowX + rowW - 26, rowY + 5, scaled, anim, theme);
	}

	@Override
	protected boolean handleRowClick(ItemEntry entry, int rowX, int rowY, int rowW, double mx, double my, int button) {
		if (button != 0) {
			return false;
		}
		PreUseConfig config = PreUseConfig.get();
		Item item = entry.item();
		int switchX = rowX + rowW - 26;
		if (mx >= switchX - 2 && mx <= rowX + rowW - 2) {
			if (config.isScaled(item)) {
				config.removeScale(item);
			} else {
				config.setScale(item, config.getConfiguredScale(item));
			}
			config.save();
			if (this.showSelectedOnly) {
				recomputeFilter();
			}
			return true;
		}

		int sliderX = rowX + rowW - 144;
		if (config.isScaled(item) && mx >= sliderX - 3 && mx <= sliderX + SLIDER_W + 3) {
			this.draggedItem = item;
			this.draggedSliderX = sliderX;
			updateScaleFromMouse(item, sliderX, mx);
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(int x, int y, int w, double mx, double my, int button) {
		if (button == 0 && this.draggedItem != null) {
			updateScaleFromMouse(this.draggedItem, this.draggedSliderX, mx);
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int button) {
		if (this.draggedItem != null) {
			this.draggedItem = null;
			PreUseConfig.get().save();
			return true;
		}
		return false;
	}

	private static void updateScaleFromMouse(Item item, int sliderX, double mx) {
		float ratio = MathHelper.clamp((float) (mx - sliderX) / SLIDER_W, 0.0f, 1.0f);
		float raw = PreUseConfig.MIN_SCALE + ratio * (PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE);
		PreUseConfig.get().setScale(item, PreUseConfig.clampScale(raw));
	}
}
