package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.ClientClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientClockManager.ClientClockInstance.class)
public class ClientClockInstanceMixin {
	@Inject(method = "totalTicks", at = @At("HEAD"), cancellable = true)
	private void preuse$overrideTotalTicks(CallbackInfoReturnable<Long> cir) {
		if (PreUseConfig.get().isTimeOverrideEnabled()) {
			cir.setReturnValue(PreUseConfig.get().getTimeOverrideTicks());
		}
	}

	@Inject(method = "partialTick", at = @At("HEAD"), cancellable = true)
	private void preuse$overridePartialTick(CallbackInfoReturnable<Float> cir) {
		if (PreUseConfig.get().isTimeOverrideEnabled()) {
			cir.setReturnValue(0.0F);
		}
	}
}
