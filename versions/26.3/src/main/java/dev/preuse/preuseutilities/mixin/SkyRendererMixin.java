package dev.preuse.preuseutilities.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.sky.CustomSky;
import dev.preuse.preuseutilities.sky.CustomSkyRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.OptionalDouble;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@Shadow
	@Final
	private RenderTarget renderTarget;

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomSky(GpuBufferSlice fogBuffer, SkyRenderState state, CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (CustomSkyRenderer.isReady(sky) && state != null && state.skybox != DimensionType.Skybox.NONE) {
			RenderSystem.setShaderFog(fogBuffer);
			GpuTextureView colorView = this.renderTarget.getColorTextureView();
			GpuTextureView depthView = this.renderTarget.getDepthTextureView();
			try (RenderPass pass = RenderSystem.getDevice()
					.createCommandEncoder()
					.createRenderPass(() -> "PreUse custom sky pass", colorView, Optional.empty(), depthView, OptionalDouble.empty())) {
				RenderSystem.bindDefaultUniforms(pass);
				CustomSkyRenderer.render(sky, pass);
			}
			ci.cancel();
		}
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void preuse$closeCustomSky(CallbackInfo ci) {
		CustomSkyRenderer.close();
	}
}
