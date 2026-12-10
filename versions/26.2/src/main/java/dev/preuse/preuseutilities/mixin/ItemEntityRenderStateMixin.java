package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.render.ItemScaleHolder;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements ItemScaleHolder {
	@Unique
	private float preuse$scale = 1.0F;

	@Override
	public float preuse$getScale() {
		return this.preuse$scale;
	}

	@Override
	public void preuse$setScale(float scale) {
		this.preuse$scale = scale;
	}
}
