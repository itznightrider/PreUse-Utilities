package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
	@Inject(
		method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void preuse$blockCreativeDrop(@Nullable SlotWidget slotWidget, int slotId, int button, ContainerInput inputType, CallbackInfo ci) {
		ItemStack carried = ((AbstractContainerScreen<?>) (Object) this).getMenu().getCarried();
		PreUseConfig config = PreUseConfig.get();
		if (slotWidget == null && slotId == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE && inputType != ContainerInput.QUICK_CRAFT && config.isDropBlocked(carried)) {
			ci.cancel();
			return;
		}
		if (inputType == ContainerInput.THROW && slotWidget != null && config.isDropBlocked(slotWidget.slot().getItem())) {
			ci.cancel();
		}
	}
}
