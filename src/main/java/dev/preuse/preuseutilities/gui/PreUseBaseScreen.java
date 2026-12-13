package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.PreUseUtilitiesClient;
import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public abstract class PreUseBaseScreen extends Screen {
	protected final Screen parent;

	protected PreUseBaseScreen(Text title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	public void close() {
		if (this.client != null) {
			this.client.setScreen(this.parent);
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
	public boolean keyPressed(KeyInput input) {
		if (PreUseUtilitiesClient.openMenuKey.matchesKey(input) && !isTextInputActive()) {
			if (this.client != null) {
				this.client.setScreen(rootParent());
			}
			return true;
		}
		return super.keyPressed(input);
	}
}
