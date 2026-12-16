// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.state;

public record ShieldStateSnapshot(
    ShieldStatus status,
    float cooldownFractionRemaining,
    float remainingSeconds
) {
    public static final ShieldStateSnapshot READY = new ShieldStateSnapshot(ShieldStatus.READY, 0.0f, 0.0f);
    public static final ShieldStateSnapshot BLOCKING = new ShieldStateSnapshot(ShieldStatus.BLOCKING, 0.0f, 0.0f);
}
