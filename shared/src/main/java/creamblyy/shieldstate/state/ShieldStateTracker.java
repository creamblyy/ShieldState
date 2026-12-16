// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.state;

import creamblyy.shieldstate.compat.ShieldVersionCompat;
import creamblyy.shieldstate.config.ShieldStateConfig;
import creamblyy.shieldstate.render.ShieldColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ShieldStateTracker {
    public static final int VANILLA_SHIELD_COOLDOWN_TICKS = 100;
    private static final double SOUND_MATCH_MAX_DIST_SQ = 6.25;

    private static final Map<Integer, CooldownEntry> REMOTE_COOLDOWNS = new ConcurrentHashMap<>();
    private static volatile long clientTick;
    private static volatile ClientLevel lastLevel;

    private ShieldStateTracker() {
    }

    public static void onClientTick(ClientLevel level) {
        if (level == null) {
            if (!REMOTE_COOLDOWNS.isEmpty()) {
                REMOTE_COOLDOWNS.clear();
            }
            lastLevel = null;
            return;
        }
        if (level != lastLevel) {
            REMOTE_COOLDOWNS.clear();
            lastLevel = level;
        }
        clientTick++;
        if (!REMOTE_COOLDOWNS.isEmpty()) {
            Iterator<Map.Entry<Integer, CooldownEntry>> it = REMOTE_COOLDOWNS.entrySet().iterator();
            while (it.hasNext()) {
                CooldownEntry entry = it.next().getValue();
                if (clientTick - entry.startTick >= entry.durationTicks) {
                    it.remove();
                }
            }
        }
    }

    public static void onShieldBroken(int entityId) {
        REMOTE_COOLDOWNS.put(entityId, new CooldownEntry(clientTick, VANILLA_SHIELD_COOLDOWN_TICKS));
    }

    public static void onShieldBlocked(int entityId) {
        REMOTE_COOLDOWNS.remove(entityId);
    }

    public static void onBreakSoundAt(ClientLevel level, double x, double y, double z) {
        if (level == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player localPlayer = mc != null ? mc.player : null;
        Player nearest = null;
        double bestDistSq = SOUND_MATCH_MAX_DIST_SQ;

        for (Player candidate : level.players()) {
            if (candidate == localPlayer) {
                continue;
            }
            if (!isHoldingShield(candidate)) {
                continue;
            }
            double distSq = candidate.distanceToSqr(x, y, z);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                nearest = candidate;
            }
        }

        if (nearest != null) {
            CooldownEntry existing = REMOTE_COOLDOWNS.get(nearest.getId());
            if (existing == null || (clientTick - existing.startTick) > 2) {
                onShieldBroken(nearest.getId());
            }
        }
    }

    public static boolean isHoldingShield(Player player) {
        if (player == null) {
            return false;
        }
        return player.getMainHandItem().is(Items.SHIELD) || player.getOffhandItem().is(Items.SHIELD);
    }

    public static ItemStack findHeldShield(Player player) {
        if (player == null) {
            return ItemStack.EMPTY;
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(Items.SHIELD)) {
            return offhand;
        }
        ItemStack mainhand = player.getMainHandItem();
        if (mainhand.is(Items.SHIELD)) {
            return mainhand;
        }
        return ItemStack.EMPTY;
    }

    public static ShieldStateSnapshot getSnapshot(Player player, float partialTick) {
        if (player == null) {
            return ShieldStateSnapshot.READY;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && player == mc.player) {
            ItemStack shieldStack = findHeldShield(player);
            float fraction = ShieldVersionCompat.getLocalShieldCooldown(player, shieldStack, partialTick);
            if (fraction > 0.0f) {
                float clamped = ShieldColorUtil.clamp01(fraction);
                return new ShieldStateSnapshot(
                    ShieldStatus.DISABLED,
                    clamped,
                    clamped * (VANILLA_SHIELD_COOLDOWN_TICKS / 20.0f)
                );
            }
        } else {
            CooldownEntry entry = REMOTE_COOLDOWNS.get(player.getId());
            if (entry != null) {
                float elapsed = (float) (clientTick - entry.startTick) + Math.max(0.0f, partialTick);
                float remainingTicks = entry.durationTicks - elapsed;
                if (remainingTicks > 0.0f) {
                    float fraction = ShieldColorUtil.clamp01(remainingTicks / (float) entry.durationTicks);
                    return new ShieldStateSnapshot(
                        ShieldStatus.DISABLED,
                        fraction,
                        remainingTicks / 20.0f
                    );
                }
            }
        }

        if (player.isBlocking() || (player.isUsingItem() && player.getUseItem().is(Items.SHIELD))) {
            return ShieldStateSnapshot.BLOCKING;
        }
        return ShieldStateSnapshot.READY;
    }

    public static int resolveColorRgb(ShieldStateSnapshot snapshot, ShieldStateConfig config) {
        if (snapshot.status() == ShieldStatus.DISABLED) {
            if (config.interpolateCooldown) {
                float recovery = 1.0f - snapshot.cooldownFractionRemaining();
                return ShieldColorUtil.lerpRgb(config.getDisabledRgb(), config.getReadyRgb(), recovery);
            }
            return config.getDisabledRgb();
        }
        if (snapshot.status() == ShieldStatus.BLOCKING && config.highlightBlocking) {
            return config.getBlockingRgb();
        }
        return config.getReadyRgb();
    }

    public static int resolveShieldTint(int entityId) {
        ShieldStateConfig config = ShieldStateConfig.getInstance();
        TargetColor resolved = resolveTargetColor(entityId, config);
        if (resolved == null) {
            return 0xFFFFFFFF;
        }
        int blendedRgb = ShieldColorUtil.blendWithWhite(resolved.rgb, resolved.intensity * 0.45f);
        return ShieldColorUtil.withAlpha(blendedRgb, 0xFF);
    }

    public static int resolveShieldOverlayArgb(int entityId) {
        ShieldStateConfig config = ShieldStateConfig.getInstance();
        TargetColor resolved = resolveTargetColor(entityId, config);
        if (resolved == null || resolved.intensity <= 0.0f) {
            return 0;
        }
        int alpha = Math.min(255, Math.round(resolved.intensity * 235.0f));
        return alpha <= 0 ? 0 : ShieldColorUtil.withAlpha(resolved.rgb, alpha);
    }

    private static TargetColor resolveTargetColor(int entityId, ShieldStateConfig config) {
        if (config == null || !config.enabled || !config.tintShieldModel) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return null;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (!(entity instanceof Player player)) {
            return null;
        }
        ShieldStateSnapshot snapshot = getSnapshot(player, 0.0f);
        if (snapshot.status() == ShieldStatus.READY && !config.tintIdleShield) {
            return null;
        }
        int targetRgb = resolveColorRgb(snapshot, config);
        float intensity = ShieldColorUtil.clamp01(config.tintIntensityPercent / 100.0f);
        return new TargetColor(targetRgb, intensity);
    }

    private record TargetColor(int rgb, float intensity) {
    }

    private record CooldownEntry(long startTick, int durationTicks) {
    }
}
