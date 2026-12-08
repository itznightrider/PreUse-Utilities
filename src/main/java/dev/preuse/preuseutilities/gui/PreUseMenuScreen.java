package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class PreUseMenuScreen extends PreUseBaseScreen {
	private int itemHeaderY;
	private int dropHeaderY;

	public PreUseMenuScreen(Screen parent) {
		super(Text.translatable("gui.preuseutilities.title"), parent);
	}

	@Override
	protected void init() {
		PreUseConfig config = PreUseConfig.get();
		int centerX = this.width / 2;
		int buttonWidth = 200;
		int buttonX = centerX - buttonWidth / 2;
		int startY = Math.max(48, this.height / 2 - 76);

		this.itemHeaderY = startY;
		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.menu.edit_items"),
			button -> {
				if (this.client != null) {
					this.client.setScreen(new ItemUtilitiesScreen(this));
				}
			}
		).dimensions(buttonX, startY + 14, buttonWidth, 20).build());

		this.addDrawableChild(ButtonWidget.builder(
			toggleText("gui.preuseutilities.menu.enlarge_toggle", config.isEnlargeEnabled()),
			button -> {
				boolean next = !config.isEnlargeEnabled();
				config.setEnlargeEnabled(next);
				button.setMessage(toggleText("gui.preuseutilities.menu.enlarge_toggle", next));
			}
		).dimensions(buttonX, startY + 38, buttonWidth, 20).build());

		this.dropHeaderY = startY + 70;
		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.menu.edit_drops"),
			button -> {
				if (this.client != null) {
					this.client.setScreen(new DropTweaksScreen(this));
				}
			}
		).dimensions(buttonX, startY + 84, buttonWidth, 20).build());

		this.addDrawableChild(ButtonWidget.builder(
			toggleText("gui.preuseutilities.menu.drop_toggle", config.isDropProtectionEnabled()),
			button -> {
				boolean next = !config.isDropProtectionEnabled();
				config.setDropProtectionEnabled(next);
				button.setMessage(toggleText("gui.preuseutilities.menu.drop_toggle", next));
			}
		).dimensions(buttonX, startY + 108, buttonWidth, 20).build());

		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.preuseutilities.done"),
			button -> this.close()
		).dimensions(buttonX, startY + 142, buttonWidth, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		super.render(context, mouseX, mouseY, deltaTicks);
		int centerX = this.width / 2;
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 20, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(
			this.textRenderer,
			Text.translatable("gui.preuseutilities.section.item_utilities"),
			centerX,
			this.itemHeaderY,
			0xFFFFFF55
		);
		context.drawCenteredTextWithShadow(
			this.textRenderer,
			Text.translatable("gui.preuseutilities.section.drop_tweaks"),
			centerX,
			this.dropHeaderY,
			0xFFFFFF55
		);
	}

	private static Text toggleText(String key, boolean enabled) {
		Text state = Text.translatable(enabled ? "gui.preuseutilities.on" : "gui.preuseutilities.off")
			.formatted(enabled ? Formatting.GREEN : Formatting.RED);
		return Text.translatable(key, state);
	}
}
