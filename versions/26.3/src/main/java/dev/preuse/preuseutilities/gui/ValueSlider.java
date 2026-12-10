package dev.preuse.preuseutilities.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;
import java.util.function.Function;

public class ValueSlider extends AbstractSliderButton {
	private final Function<Double, Component> labelProvider;
	private final Consumer<Double> valueConsumer;

	public ValueSlider(
		int x,
		int y,
		int width,
		int height,
		double initialNormalized,
		Function<Double, Component> labelProvider,
		Consumer<Double> valueConsumer
	) {
		super(x, y, width, height, Component.empty(), Mth.clamp(initialNormalized, 0.0, 1.0));
		this.labelProvider = labelProvider;
		this.valueConsumer = valueConsumer;
		this.updateMessage();
	}

	public double getNormalizedValue() {
		return this.value;
	}

	public void setNormalizedValue(double normalized) {
		this.value = Mth.clamp(normalized, 0.0, 1.0);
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
