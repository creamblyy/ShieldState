// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import creamblyy.shieldstate.render.ShieldRenderContext;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShieldSpecialRenderer.class)
public abstract class ShieldSpecialRendererMixin {
    @Unique
    private static final ResourceLocation SHIELDSTATE_OVERLAY =
        ResourceLocation.fromNamespaceAndPath("shieldstate", "textures/misc/shield_overlay.png");

    @Shadow
    @Final
    private ShieldModel model;

    @Inject(
        method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
        at = @At("HEAD")
    )
    private void shieldstate$onRenderStart(
        DataComponentMap components,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        CallbackInfo ci
    ) {
        if (displayContext != ItemDisplayContext.GUI) {
            ShieldRenderContext.beginShieldRender();
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V")
    )
    private void shieldstate$renderOverlay(
        DataComponentMap components,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        CallbackInfo ci
    ) {
        if (displayContext == ItemDisplayContext.GUI) {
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
        this.model.plate().render(poseStack, vc, 0x00F000F0, packedOverlay, overlayArgb);
        poseStack.popPose();
    }

    @Inject(
        method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
        at = @At("RETURN")
    )
    private void shieldstate$onRenderEnd(
        DataComponentMap components,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        CallbackInfo ci
    ) {
        if (displayContext != ItemDisplayContext.GUI) {
            ShieldRenderContext.endShieldRender();
        }
    }
}
