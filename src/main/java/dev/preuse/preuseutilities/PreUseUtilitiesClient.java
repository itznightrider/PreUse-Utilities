package dev.preuse.preuseutilities;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.gui.PreUseBaseScreen;
import dev.preuse.preuseutilities.gui.PreUseMenuScreen;
import dev.preuse.preuseutilities.gui.theme.GuiTheme;
import dev.preuse.preuseutilities.mixin.CreativeInventoryScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class PreUseUtilitiesClient implements ClientModInitializer {
	public static final String MOD_ID = "preuseutilities";
	public static final Logger LOGGER = LoggerFactory.getLogger("PreUseUtilities");

	public static KeyBinding openMenuKey;

	private static boolean debugStarted = false;
	private static boolean debugDone = false;
	private static int debugTicks = 0;
	private static GuiTheme debugOriginalTheme = null;
	private static PreUseMenuScreen debugScreen = null;

	@Override
	public void onInitializeClient() {
		PreUseConfig.get().load();

		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.preuseutilities.open_menu",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_SHIFT,
			KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new PreUseMenuScreen(null));
				}
			}
			tickDebugScreenshots(client);
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
			ScreenKeyboardEvents.allowKeyPress(screen).register((s, input) -> {
				if (openMenuKey.matchesKey(input) && canOpenFrom(s)) {
					client.setScreen(new PreUseMenuScreen(s));
					return false;
				}
				return true;
			})
		);

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PreUseConfig.get().save());
	}

	private static boolean canOpenFrom(Screen screen) {
		if (screen instanceof PreUseBaseScreen
			|| screen instanceof ChatScreen
			|| screen instanceof AbstractSignEditScreen
			|| screen instanceof BookEditScreen
			|| screen instanceof KeybindsScreen) {
			return false;
		}
		if (hasFocusedTextInput(screen)) {
			return false;
		}
		if (screen instanceof CreativeInventoryScreen creativeScreen) {
			TextFieldWidget searchBox = ((CreativeInventoryScreenAccessor) creativeScreen).preuse$getSearchBox();
			if (searchBox != null && searchBox.isFocused()) {
				return false;
			}
		}
		return true;
	}

	public static boolean hasFocusedTextInput(Screen screen) {
		Element focused = screen.getFocused();
		return (focused instanceof TextFieldWidget textField && textField.isFocused())
			|| (focused instanceof EditBoxWidget editBox && editBox.isFocused());
	}

	private static void tickDebugScreenshots(MinecraftClient client) {
		if (debugDone) {
			return;
		}
		if (!"1".equals(System.getenv("PREUSE_DEBUG_SCREENSHOTS")) && !"1".equals(System.getProperty("preuse.debugScreenshots"))) {
			debugDone = true;
			return;
		}
		if (!debugStarted) {
			if (client.getOverlay() == null && (client.currentScreen instanceof TitleScreen || client.currentScreen instanceof AccessibilityOnboardingScreen)) {
				debugTicks++;
				if (debugTicks >= 40) {
					LOGGER.info("PreUse debug screenshot harness starting on {}", client.currentScreen.getClass().getSimpleName());
					debugStarted = true;
					debugTicks = 0;
					debugOriginalTheme = PreUseConfig.get().getTheme();
					debugScreen = new PreUseMenuScreen(client.currentScreen);
					client.setScreen(debugScreen);
					debugScreen.debugPrepareThemes();
				}
			}
			return;
		}

		GuiTheme[] themes = GuiTheme.values();
		int totalThemeTicks = themes.length * 20;
		if (debugTicks < totalThemeTicks) {
			int idx = debugTicks / 20;
			int rem = debugTicks % 20;
			if (rem == 0) {
				PreUseConfig.get().setTheme(themes[idx]);
			} else if (rem == 12) {
				String file = "preuse_theme_" + themes[idx].name().toLowerCase(Locale.ROOT) + ".png";
				ScreenshotRecorder.saveScreenshot(client.runDirectory, file, client.getFramebuffer(), 1, msg -> {});
			}
		} else if (debugTicks == totalThemeTicks) {
			PreUseConfig.get().setTheme(GuiTheme.WINTER);
			debugScreen.debugPrepareItems();
		} else if (debugTicks == totalThemeTicks + 12) {
			ScreenshotRecorder.saveScreenshot(client.runDirectory, "preuse_items_winter.png", client.getFramebuffer(), 1, msg -> {});
		} else if (debugTicks >= totalThemeTicks + 20) {
			PreUseConfig.get().setTheme(debugOriginalTheme);
			PreUseConfig.get().save();
			debugDone = true;
			LOGGER.info("PreUse debug screenshots completed.");
		}
		debugTicks++;
	}
}
