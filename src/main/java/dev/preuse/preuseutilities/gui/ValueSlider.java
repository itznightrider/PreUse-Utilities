package dev.preuse.preuseutilities.gui;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.function.Consumer;
import java.util.function.Function;

public class ValueSlider extends SliderWidget {
	private final Function<Double, Text> labelProvider;
	private final Consumer<Double> valueConsumer;

	public ValueSlider(
		int x,
		int y,
		int width,
		int height,
		double initialNormalized,
		Function<Double, Text> labelProvider,
		Consumer<Double> valueConsumer
	) {
		super(x, y, width, height, Text.empty(), MathHelper.clamp(initialNormalized, 0.0, 1.0));
		this.labelProvider = labelProvider;
		this.valueConsumer = valueConsumer;
		this.updateMessage();
	}

	public double getNormalizedValue() {
		return this.value;
	}

	public void setNormalizedValue(double normalized) {
		this.value = MathHelper.clamp(normalized, 0.0, 1.0);
		this.updateMessage();
	}

	@Override
	protected void updateMessage() {
		this.setMessage(this.labelProvider.apply(this.value));
	}

	@Override
	protected void applyValue() {
		this.valueConsumer.accept(this.value);
	}
}
