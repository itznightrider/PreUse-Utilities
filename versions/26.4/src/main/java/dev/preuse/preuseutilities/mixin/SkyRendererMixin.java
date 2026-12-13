package dev.preuse.preuseutilities.mixin;

import com.mojang.renderpearl.api.commands.RenderPass;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.sky.CustomSky;
import dev.preuse.preuseutilities.sky.CustomSkyRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomSky(SkyRenderState state, RenderPass pass, Vector4f fogColor, CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (CustomSkyRenderer.isReady(sky) && state != null && state.skybox != DimensionType.Skybox.NONE) {
			CustomSkyRenderer.render(sky, pass);
			ci.cancel();
		}
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void preuse$closeCustomSky(CallbackInfo ci) {
		CustomSkyRenderer.close();
	}
}
