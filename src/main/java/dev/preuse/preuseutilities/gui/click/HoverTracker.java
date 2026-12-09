package dev.preuse.preuseutilities.gui.click;

import dev.preuse.preuseutilities.gui.render.UiRender;

import java.util.HashMap;
import java.util.Map;

public final class HoverTracker {
	private final Map<String, Float> states = new HashMap<>();

	public float update(String key, boolean hovered, float dt) {
		float current = this.states.getOrDefault(key, 0.0f);
		float next = UiRender.approach(current, hovered ? 1.0f : 0.0f, dt, 14.0f);
		this.states.put(key, next);
		return next;
	}

	public float get(String key) {
		return this.states.getOrDefault(key, 0.0f);
	}
}
