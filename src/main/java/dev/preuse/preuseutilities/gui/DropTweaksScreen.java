package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class DropTweaksScreen extends ItemListScreen {
	public DropTweaksScreen(Screen parent) {
		super(Text.translatable("gui.preuseutilities.drop_tweaks.title"), parent);
	}

	@Override
	protected boolean isConfigured(Item item) {
		return PreUseConfig.get().isBlocked(item);
	}

	@Override
	protected int getNameMaxWidth() {
		return 196;
	}

	@Override
	protected void addRowWidgets(Item item, int rowX, int rowY, int rowWidth) {
		PreUseConfig config = PreUseConfig.get();
		boolean blocked = config.isBlocked(item);

		addRowWidget(ButtonWidget.builder(
			stateText(blocked),
			button -> {
				boolean next = !config.isBlocked(item);
				config.setBlocked(item, next);
				button.setMessage(stateText(next));
				if (!next) {
					// Keep filtered list consistent when viewing only selected items
					rebuildRows();
				}
			}
		).dimensions(rowX + rowWidth - 92, rowY + 1, 90, 20).build());
	}

	private static Text stateText(boolean blocked) {
		return Text.translatable(blocked ? "gui.preuseutilities.blocked" : "gui.preuseutilities.allowed")
			.formatted(blocked ? Formatting.RED : Formatting.GREEN);
	}
}
