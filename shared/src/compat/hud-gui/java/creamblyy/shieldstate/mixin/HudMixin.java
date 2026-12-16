// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import creamblyy.shieldstate.config.ShieldStateConfig;
import creamblyy.shieldstate.render.ShieldColorUtil;
import creamblyy.shieldstate.state.ShieldStateSnapshot;
import creamblyy.shieldstate.state.ShieldStateTracker;
import creamblyy.shieldstate.state.ShieldStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "render", at = @At("TAIL"))
    private void shieldstate$renderHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ShieldStateConfig config = ShieldStateConfig.getInstance();
        if (config == null || !config.enabled) {
            return;
        }
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.options.hideGui) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        int cx = graphics.guiWidth() / 2;
        int cy = graphics.guiHeight() / 2;

        if (config.showCrosshairIndicator
            && this.minecraft.crosshairPickEntity instanceof Player target
            && ShieldStateTracker.isHoldingShield(target)) {
            ShieldStateSnapshot snap = ShieldStateTracker.getSnapshot(target, partialTick);
            int colorRgb = ShieldStateTracker.resolveColorRgb(snap, config);
            int barW = 20;
            int x = cx - barW / 2;
            int y = cy + 12;
            float fillFrac = snap.status() == ShieldStatus.DISABLED
                ? (1.0f - snap.cooldownFractionRemaining())
                : 1.0f;
            int fillW = Math.max(1, Math.round(barW * ShieldColorUtil.clamp01(fillFrac)));

            graphics.fill(x - 1, y - 1, x + barW + 1, y + 3, 0xAA000000);
            graphics.fill(x, y, x + fillW, y + 2, ShieldColorUtil.withAlpha(colorRgb, 0xEE));
        }

        if (config.showSelfCooldownHud) {
            ShieldStateSnapshot selfSnap = ShieldStateTracker.getSnapshot(this.minecraft.player, partialTick);
            if (selfSnap.status() == ShieldStatus.DISABLED) {
                String secText = String.format(Locale.ROOT, "%.1f", selfSnap.remainingSeconds());
                Component label = Component.translatable("hud.shieldstate.cooldown", secText);
                int textW = this.minecraft.font.width(label);
                int colorRgb = ShieldStateTracker.resolveColorRgb(selfSnap, config);
                graphics.drawString(
                    this.minecraft.font,
                    label,
                    cx - textW / 2,
                    cy + 19,
                    ShieldColorUtil.withAlpha(colorRgb, 0xFF),
                    true
                );
            }
        }
    }
}
