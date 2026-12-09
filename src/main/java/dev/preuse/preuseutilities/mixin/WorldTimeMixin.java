package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldTimeMixin {
	@Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
	private void preuse$overrideTimeOfDay(CallbackInfoReturnable<Long> cir) {
		if ((Object) this instanceof ClientWorld && PreUseConfig.get().isTimeOverrideEnabled()) {
			cir.setReturnValue(PreUseConfig.get().getTimeOverrideTicks());
		}
	}
}
