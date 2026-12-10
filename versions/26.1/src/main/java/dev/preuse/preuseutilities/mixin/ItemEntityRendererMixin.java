package dev.preuse.preuseutilities.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.preuse.preuseutilities.config.PreUseConfig;
import dev.preuse.preuseutilities.render.ItemScaleHolder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
		at = @At("TAIL")
	)
	private void preuse$captureItemScale(ItemEntity itemEntity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
		float scale = PreUseConfig.get().getScale(itemEntity.getItem());
		((ItemScaleHolder) state).preuse$setScale(scale);
	}

	@Inject(
		method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V",
			shift = At.Shift.BEFORE
		)
	)
	private void preuse$applyVisualScale(
		ItemEntityRenderState state,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		CameraRenderState cameraRenderState,
		CallbackInfo ci
	) {
		float scale = ((ItemScaleHolder) state).preuse$getScale();
		if (scale != 1.0F) {
			AABB box = state.item.getModelBoundingBox();
			poseStack.translate(0.0, -box.minY * (scale - 1.0F), 0.0);
			poseStack.scale(scale, scale, scale);
		}
	}
}
