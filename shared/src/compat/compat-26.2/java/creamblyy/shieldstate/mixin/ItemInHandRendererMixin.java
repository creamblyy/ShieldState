// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.shieldstate.render.ShieldRenderContext;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void shieldstate$pushFirstPersonPlayer(
        AbstractClientPlayer player,
        float partialTicks,
        float pitch,
        InteractionHand hand,
        float swingProgress,
        ItemStack stack,
        float equipProgress,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int combinedLight,
        CallbackInfo ci
    ) {
        if (player != null && stack.is(Items.SHIELD)) {
            ShieldRenderContext.pushPlayer(player.getId());
        }
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void shieldstate$popFirstPersonPlayer(
        AbstractClientPlayer player,
        float partialTicks,
        float pitch,
        InteractionHand hand,
        float swingProgress,
        ItemStack stack,
        float equipProgress,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int combinedLight,
        CallbackInfo ci
    ) {
        if (player != null && stack.is(Items.SHIELD)) {
            ShieldRenderContext.popPlayer();
        }
    }
}
