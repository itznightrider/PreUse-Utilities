package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	@Inject(method = "drop", at = @At("HEAD"), cancellable = true)
	private void preuse$blockDropSelectedItem(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (PreUseConfig.get().isDropBlocked(self.getMainHandItem())) {
			cir.setReturnValue(false);
		}
	}
}
