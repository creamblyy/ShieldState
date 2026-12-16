// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import creamblyy.shieldstate.ShieldStateKeybinds;
import creamblyy.shieldstate.compat.ShieldVersionCompat;
import creamblyy.shieldstate.config.ShieldStateConfig;
import creamblyy.shieldstate.state.ShieldStateTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public ClientLevel level;

    @Shadow
    public LocalPlayer player;

    @Inject(method = "tick", at = @At("TAIL"))
    private void shieldstate$onClientTick(CallbackInfo ci) {
        ShieldStateTracker.onClientTick(this.level);

        while (ShieldStateKeybinds.TOGGLE_KEY.consumeClick()) {
            ShieldStateConfig config = ShieldStateConfig.getInstance();
            if (config == null) {
                continue;
            }
            config.enabled = !config.enabled;
            ShieldStateConfig.save();
            if (this.player != null) {
                ShieldVersionCompat.sendActionBar(this.player, Component.translatable(
                    config.enabled ? "message.shieldstate.enabled" : "message.shieldstate.disabled"
                ));
            }
        }
    }
}
