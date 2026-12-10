package dev.preuse.preuseutilities.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.sky.CustomSky;
import dev.preuse.preuseutilities.sky.CustomSkyRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@Shadow
	@Final
	private RenderTarget renderTarget;

	@Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomSky(int skyColor, CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (sky.isCustom()) {
			CustomSkyRenderer.render(sky, this.renderTarget);
			ci.cancel();
		}
	}

	@Inject(method = "renderSunriseAndSunset", at = @At("HEAD"), cancellable = true)
	private void preuse$skipGlowingSky(PoseStack poseStack, float sunAngle, int sunriseColor, CallbackInfo ci) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
	private void preuse$skipCelestialBodies(
		PoseStack poseStack, float sunAngle, float moonAngle, float starAngle, MoonPhase moonPhase, float rainLevel, float starBrightness, CallbackInfo ci
	) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderDarkDisc", at = @At("HEAD"), cancellable = true)
	private void preuse$skipSkyDark(CallbackInfo ci) {
		if (PreUseConfig.get().getCustomSky().isCustom()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderEndSky", at = @At("HEAD"), cancellable = true)
	private void preuse$renderCustomEndSky(CallbackInfo ci) {
		CustomSky sky = PreUseConfig.get().getCustomSky();
		if (sky.isCustom()) {
			CustomSkyRenderer.render(sky, this.renderTarget);
			ci.cancel();
		}
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void preuse$closeCustomSky(CallbackInfo ci) {
		CustomSkyRenderer.close();
	}
}
