package dev.preuse.preuseutilities.mixin;

import dev.preuse.preuseutilities.config.PreUseConfig;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
	@Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
	private void preuse$blockClickSlotDrop(int syncId, int slotId, int button, SlotActionType actionType, PlayerEntity player, CallbackInfo ci) {
		ScreenHandler handler = player.currentScreenHandler;
		if (handler == null) {
			return;
		}
		PreUseConfig config = PreUseConfig.get();
		if (slotId == ScreenHandler.EMPTY_SPACE_SLOT_INDEX && actionType == SlotActionType.PICKUP && config.isDropBlocked(handler.getCursorStack())) {
			ci.cancel();
			return;
		}
		if (actionType == SlotActionType.THROW) {
			if (slotId == ScreenHandler.EMPTY_SPACE_SLOT_INDEX && config.isDropBlocked(handler.getCursorStack())) {
				ci.cancel();
				return;
			}
			if (slotId >= 0 && slotId < handler.slots.size() && config.isDropBlocked(handler.getSlot(slotId).getStack())) {
				ci.cancel();
			}
		}
	}
}
