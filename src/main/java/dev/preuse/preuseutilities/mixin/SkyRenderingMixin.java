package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.sky.CustomSky;
import dev.preuse.preuseutilities.sky.CustomSkyRenderer;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.world.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyRenderingMixin {
	@Inject(method = "renderTopSky", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomSky(int color, CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (sky.isCustom()) {
			CustomSkyRenderer.render(sky);
			ci.cancel();
		}
	}

	@Inject(method = "renderGlowingSky", at = @At("HEAD"), cancellable = true)
	private void preuse$skipGlowingSky(MatrixStack matrices, float solarAngle, int color, CallbackInfo ci) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderCelestialBodies", at = @At("HEAD"), cancellable = true)
	private void preuse$skipCelestialBodies(
		MatrixStack matrices, float sunAngle, float moonAngle, float starAngle, MoonPhase moonPhase, float alpha, float starBrightness, CallbackInfo ci
	) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderSkyDark", at = @At("HEAD"), cancellable = true)
	private void preuse$skipSkyDark(CallbackInfo ci) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderEndSky", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomEndSky(CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (sky.isCustom()) {
			CustomSkyRenderer.render(sky);
			ci.cancel();
		}
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void preuse$closeCustomSky(CallbackInfo ci) {
		CustomSkyRenderer.close();
	}
}
