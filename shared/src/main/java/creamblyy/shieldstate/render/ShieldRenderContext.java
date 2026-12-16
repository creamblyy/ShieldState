// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.render;

import creamblyy.shieldstate.state.ShieldStateTracker;

public final class ShieldRenderContext {
    private static final int MAX_DEPTH = 16;

    private static final ThreadLocal<State> CONTEXT = ThreadLocal.withInitial(State::new);

    private ShieldRenderContext() {
    }

    public static void pushPlayer(int entityId) {
        State state = CONTEXT.get();
        if (state.depth < MAX_DEPTH) {
            state.playerIds[state.depth] = entityId;
        }
        state.depth++;
    }

    public static void popPlayer() {
        State state = CONTEXT.get();
        if (state.depth > 0) {
            state.depth--;
        }
    }

    public static void beginShieldRender() {
        State state = CONTEXT.get();
        state.shieldDepth++;
        if (state.shieldDepth == 1) {
            if (state.depth > 0) {
                int idx = Math.min(state.depth - 1, MAX_DEPTH - 1);
                int playerId = state.playerIds[idx];
                state.activeTintArgb = ShieldStateTracker.resolveShieldTint(playerId);
                state.activeOverlayArgb = ShieldStateTracker.resolveShieldOverlayArgb(playerId);
            } else {
                state.activeTintArgb = 0xFFFFFFFF;
                state.activeOverlayArgb = 0;
            }
        }
    }

    public static void endShieldRender() {
        State state = CONTEXT.get();
        if (state.shieldDepth > 0) {
            state.shieldDepth--;
            if (state.shieldDepth == 0) {
                state.activeTintArgb = 0xFFFFFFFF;
                state.activeOverlayArgb = 0;
            }
        }
    }

    public static int currentTintOrWhite() {
        State state = CONTEXT.get();
        return state.shieldDepth > 0 ? state.activeTintArgb : 0xFFFFFFFF;
    }

    public static int currentOverlayOrZero() {
        State state = CONTEXT.get();
        return state.shieldDepth > 0 ? state.activeOverlayArgb : 0;
    }

    public static int multiplyIfRenderingShield(int vanillaArgb) {
        int tint = currentTintOrWhite();
        return ShieldColorUtil.multiplyArgb(vanillaArgb, tint);
    }

    private static final class State {
        final int[] playerIds = new int[MAX_DEPTH];
        int depth;
        int shieldDepth;
        int activeTintArgb = 0xFFFFFFFF;
        int activeOverlayArgb;
    }
}
