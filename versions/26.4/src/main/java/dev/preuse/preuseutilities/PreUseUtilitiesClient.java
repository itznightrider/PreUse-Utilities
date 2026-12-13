package dev.preuse.preuseutilities;

import com.mojang.blaze3d.platform.InputConstants;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.PreUseBaseScreen;
import dev.preuse.preuseutilities.gui.PreUseMenuScreen;
import dev.preuse.preuseutilities.mixin.CreativeModeInventoryScreenAccessor;
import dev.preuse.preuseutilities.sky.CustomSkyRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PreUseUtilitiesClient implements ClientModInitializer {
	public static final String MOD_ID = "preuseutilities";
	public static final Logger LOGGER = LoggerFactory.getLogger("PreUseUtilities");

	public static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		PreUseConfig.get().load();

		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.preuseutilities.open_menu",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_RSHIFT,
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"))
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			CustomSkyRenderer.prepare(PreUseConfig.get().getCustomSky());
			while (openMenuKey.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new PreUseMenuScreen(null));
				}
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
			ScreenKeyboardEvents.allowKeyPress(screen).register((s, input) -> {
				if (openMenuKey.matches(input) && canOpenFrom(s)) {
					client.gui.setScreen(new PreUseMenuScreen(s));
					return false;
				}
				return true;
			})
		);

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PreUseConfig.get().saveIfDirty());
	}

	private static boolean canOpenFrom(Screen screen) {
		if (screen instanceof PreUseBaseScreen
			|| screen instanceof ChatScreen
			|| screen instanceof AbstractSignEditScreen
			|| screen instanceof BookEditScreen
			|| screen instanceof KeyBindsScreen) {
			return false;
		}
		if (hasFocusedTextInput(screen)) {
			return false;
		}
		if (screen instanceof CreativeModeInventoryScreen creativeScreen) {
			EditBox searchBox = ((CreativeModeInventoryScreenAccessor) creativeScreen).preuse$getSearchBox();
			if (searchBox != null && searchBox.isFocused()) {
				return false;
			}
		}
		return true;
	}

	public static boolean hasFocusedTextInput(Screen screen) {
		GuiEventListener focused = screen.getFocused();
		return (focused instanceof EditBox editBox && editBox.isFocused())
			|| (focused instanceof MultiLineEditBox multiBox && multiBox.isFocused());
	}
}
