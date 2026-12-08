package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ItemUtilitiesScreen extends ItemListScreen {
	public ItemUtilitiesScreen(Screen parent) {
		super(Text.translatable("gui.preuseutilities.item_utilities.title"), parent);
	}

	@Override
	protected boolean isConfigured(Item item) {
		return PreUseConfig.get().isScaled(item);
	}

	@Override
	protected int getNameMaxWidth() {
		return 134;
	}

	@Override
	protected void addRowWidgets(Item item, int rowX, int rowY, int rowWidth) {
		PreUseConfig config = PreUseConfig.get();
		boolean enabled = config.isScaled(item);
		float currentScale = config.getConfiguredScale(item);

		ScaleSlider slider = new ScaleSlider(
			rowX + rowWidth - 158,
			rowY + 1,
			110,
			20,
			currentScale,
			newScale -> {
				if (config.isScaled(item)) {
					config.setScale(item, newScale);
				}
			}
		);
		slider.active = enabled;
		addRowWidget(slider);

		addRowWidget(ButtonWidget.builder(
			toggleLabel(enabled),
			button -> {
				if (config.isScaled(item)) {
					config.removeScale(item);
				} else {
					config.setScale(item, slider.getScaleValue());
				}
				rebuildRows();
			}
		).dimensions(rowX + rowWidth - 44, rowY + 1, 44, 20).build());
	}

	private static Text toggleLabel(boolean enabled) {
		return Text.translatable(enabled ? "gui.preuseutilities.on" : "gui.preuseutilities.off")
			.formatted(enabled ? Formatting.GREEN : Formatting.GRAY);
	}
}
