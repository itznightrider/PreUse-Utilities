package dev.preuse.preuseutilities.gui;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.Locale;
import java.util.function.Consumer;

public class ScaleSlider extends SliderWidget {
	private static final int STEPS = Math.round((PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE) / PreUseConfig.SCALE_STEP);

	private final Consumer<Float> onScaleChanged;

	public ScaleSlider(int x, int y, int width, int height, float initialScale, Consumer<Float> onScaleChanged) {
		super(x, y, width, height, Text.empty(), toSliderValue(initialScale));
		this.onScaleChanged = onScaleChanged;
		this.updateMessage();
	}

	public float getScaleValue() {
		return toScale(this.value);
	}

	@Override
	protected void updateMessage() {
		String formatted = String.format(Locale.ROOT, "%.2f", toScale(this.value));
		this.setMessage(Text.translatable("gui.preuseutilities.scale", formatted));
	}

	@Override
	protected void applyValue() {
		this.onScaleChanged.accept(toScale(this.value));
	}

	private static double toSliderValue(float scale) {
		float clamped = PreUseConfig.clampScale(scale);
		return MathHelper.clamp((clamped - PreUseConfig.MIN_SCALE) / (PreUseConfig.MAX_SCALE - PreUseConfig.MIN_SCALE), 0.0, 1.0);
	}

	private static float toScale(double sliderValue) {
		int stepIndex = (int) Math.round(MathHelper.clamp(sliderValue, 0.0, 1.0) * STEPS);
		return PreUseConfig.MIN_SCALE + stepIndex * PreUseConfig.SCALE_STEP;
	}
}
