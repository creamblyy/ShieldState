// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.mixin;

import creamblyy.shieldstate.compat.ShieldVersionCompat;
import creamblyy.shieldstate.state.ShieldStateTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void shieldstate$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (this.level == null) {
            return;
        }
        byte eventId = packet.getEventId();
        if (eventId != 29 && eventId != 30) {
            return;
        }
        Entity entity = packet.getEntity(this.level);
        if (!(entity instanceof Player player)) {
            return;
        }
        if (eventId == 30) {
            ShieldStateTracker.onShieldBroken(player.getId());
        } else {
            ShieldStateTracker.onShieldBlocked(player.getId());
        }
    }

    @Inject(method = "handleSoundEvent", at = @At("TAIL"))
    private void shieldstate$onSoundEvent(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (this.level == null || !ShieldVersionCompat.isShieldBreakSound(packet.getSound())) {
            return;
        }
        ShieldStateTracker.onBreakSoundAt(this.level, packet.getX(), packet.getY(), packet.getZ());
    }

    @Inject(method = "handleSoundEntityEvent", at = @At("TAIL"))
    private void shieldstate$onSoundEntityEvent(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        if (this.level == null || !ShieldVersionCompat.isShieldBreakSound(packet.getSound())) {
            return;
        }
        Entity entity = this.level.getEntity(packet.getId());
        if (entity instanceof Player player) {
            ShieldStateTracker.onShieldBroken(player.getId());
        }
    }
}
