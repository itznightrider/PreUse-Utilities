package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
	private void preuse$blockDropSelectedItem(LocalPlayer player, boolean entireStack, CallbackInfo ci) {
		if (PreUseConfig.get().isDropBlocked(player.getMainHandItem())) {
			ci.cancel();
		}
	}

	@Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
	private void preuse$blockClickSlotDrop(int containerId, int slotId, int button, ContainerInput inputType, Player player, CallbackInfo ci) {
		AbstractContainerMenu menu = player.containerMenu;
		if (menu == null) {
			return;
		}
		PreUseConfig config = PreUseConfig.get();
		if (slotId == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE && inputType == ContainerInput.PICKUP && config.isDropBlocked(menu.getCarried())) {
			ci.cancel();
			return;
		}
		if (inputType == ContainerInput.THROW) {
			if (slotId == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE && config.isDropBlocked(menu.getCarried())) {
				ci.cancel();
				return;
			}
			if (slotId >= 0 && slotId < menu.slots.size() && config.isDropBlocked(menu.getSlot(slotId).getItem())) {
				ci.cancel();
			}
		}
	}
}
