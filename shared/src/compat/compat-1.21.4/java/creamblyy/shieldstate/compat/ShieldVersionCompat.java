// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.compat;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ShieldVersionCompat {
    private static final ItemStack DEFAULT_SHIELD_STACK = new ItemStack(Items.SHIELD);

    private ShieldVersionCompat() {
    }

    public static float getLocalShieldCooldown(Player player, ItemStack shieldStack, float partialTick) {
        ItemStack query = (shieldStack == null || shieldStack.isEmpty()) ? DEFAULT_SHIELD_STACK : shieldStack;
        return player.getCooldowns().getCooldownPercent(query, partialTick);
    }

    public static boolean isShieldBreakSound(Holder<SoundEvent> sound) {
        return sound != null && sound.value() == SoundEvents.SHIELD_BREAK;
    }

    public static void sendActionBar(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
