package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public abstract class PreUseBaseScreen extends Screen {
	protected final Screen parent;

	protected PreUseBaseScreen(Component title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	@Override
	public void removed() {
		PreUseConfig.get().saveIfDirty();
	}

	protected Screen rootParent() {
		Screen current = this.parent;
		while (current instanceof PreUseBaseScreen base) {
			current = base.parent;
		}
		return current;
	}

	protected boolean isTextInputActive() {
		return PreUseUtilitiesClient.hasFocusedTextInput(this);
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (PreUseUtilitiesClient.openMenuKey.matches(input) && !isTextInputActive()) {
			if (this.minecraft != null) {
				this.minecraft.gui.setScreen(rootParent());
			}
			return true;
		}
		return super.keyPressed(input);
	}
}
