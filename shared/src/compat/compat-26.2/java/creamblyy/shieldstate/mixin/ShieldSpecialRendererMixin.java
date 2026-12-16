// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.shieldstate.render.ShieldRenderContext;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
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
    private static final Identifier SHIELDSTATE_OVERLAY =
        Identifier.fromNamespaceAndPath("shieldstate", "textures/misc/shield_overlay.png");

    @Shadow
    @Final
    private ShieldModel model;

    @Inject(
        method = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
        at = @At("HEAD")
    )
    private void shieldstate$onSubmitStart(
        DataComponentMap components,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        int outlineColor,
        CallbackInfo ci
    ) {
        ShieldRenderContext.beginShieldRender();
    }

    @Inject(
        method = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
        at = @At("RETURN")
    )
    private void shieldstate$onSubmitEnd(
        DataComponentMap components,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        int outlineColor,
        CallbackInfo ci
    ) {
        try {
            int overlayArgb = ShieldRenderContext.currentOverlayOrZero();
            if (overlayArgb != 0) {
                poseStack.pushPose();
                poseStack.translate(0.0f, 0.0f, -0.09375f);
                poseStack.scale(1.0005f, 1.0005f, 1.01f);
                poseStack.translate(0.0f, 0.0f, 0.09375f);
                collector.order(20).submitModelPart(
                    this.model.plate(),
                    poseStack,
                    RenderTypes.entityTranslucentEmissive(SHIELDSTATE_OVERLAY, false),
                    0x00F000F0,
                    packedOverlay,
                    null,
                    overlayArgb,
                    null,
                    outlineColor
                );
                poseStack.popPose();
            }
        } finally {
            ShieldRenderContext.endShieldRender();
        }
    }
}
