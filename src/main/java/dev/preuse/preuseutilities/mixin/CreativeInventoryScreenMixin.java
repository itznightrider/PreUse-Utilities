package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeInventoryScreen.class)
public class CreativeInventoryScreenMixin {
	@Inject(
		method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void preuse$blockCreativeDrop(@Nullable Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
		ItemStack cursor = ((HandledScreen<?>) (Object) this).getScreenHandler().getCursorStack();
		PreUseConfig config = PreUseConfig.get();
		if (slot == null && slotId == ScreenHandler.EMPTY_SPACE_SLOT_INDEX && actionType != SlotActionType.QUICK_CRAFT && config.isDropBlocked(cursor)) {
			ci.cancel();
			return;
		}
		if (actionType == SlotActionType.THROW && slot != null && config.isDropBlocked(slot.getStack())) {
			ci.cancel();
		}
	}
}
