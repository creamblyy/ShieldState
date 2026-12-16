// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import creamblyy.shieldstate.render.ShieldRenderContext;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityWithoutLevelRenderer.class)
public abstract class BlockEntityWithoutLevelRendererMixin {
    @Unique
    private static final ResourceLocation SHIELDSTATE_OVERLAY =
        ResourceLocation.fromNamespaceAndPath("shieldstate", "textures/misc/shield_overlay.png");

    @Shadow
    private ShieldModel shieldModel;

    @Inject(method = "renderByItem", at = @At("HEAD"))
    private void shieldstate$onRenderStart(
        ItemStack stack,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        CallbackInfo ci
    ) {
        if (stack.is(Items.SHIELD) && displayContext != ItemDisplayContext.GUI) {
            ShieldRenderContext.beginShieldRender();
        }
    }

    @Inject(
        method = "renderByItem",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V")
    )
    private void shieldstate$renderOverlay(
        ItemStack stack,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        CallbackInfo ci
    ) {
        if (!stack.is(Items.SHIELD) || displayContext == ItemDisplayContext.GUI || this.shieldModel == null) {
            return;
        }
        int overlayArgb = ShieldRenderContext.currentOverlayOrZero();
        if (overlayArgb == 0) {
            return;
        }
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(SHIELDSTATE_OVERLAY, false));
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.0f, -0.09375f);
        poseStack.scale(1.0005f, 1.0005f, 1.01f);
        poseStack.translate(0.0f, 0.0f, 0.09375f);
        this.shieldModel.plate().render(poseStack, vc, 0x00F000F0, packedOverlay, overlayArgb);
        poseStack.popPose();
    }

    @Inject(method = "renderByItem", at = @At("RETURN"))
    private void shieldstate$onRenderEnd(
        ItemStack stack,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        CallbackInfo ci
    ) {
        if (stack.is(Items.SHIELD) && displayContext != ItemDisplayContext.GUI) {
            ShieldRenderContext.endShieldRender();
        }
    }
}
