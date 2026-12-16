// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.render;

public final class ShieldColorUtil {
    private ShieldColorUtil() {
    }

    public static float clamp01(float value) {
        if (value < 0.0f) {
            return 0.0f;
        }
        if (value > 1.0f) {
            return 1.0f;
        }
        return value;
    }

    public static int lerpRgb(int fromRgb, int toRgb, float t) {
        float k = clamp01(t);
        int r1 = (fromRgb >> 16) & 0xFF;
        int g1 = (fromRgb >> 8) & 0xFF;
        int b1 = fromRgb & 0xFF;

        int r2 = (toRgb >> 16) & 0xFF;
        int g2 = (toRgb >> 8) & 0xFF;
        int b2 = toRgb & 0xFF;

        int r = Math.round(r1 + (r2 - r1) * k);
        int g = Math.round(g1 + (g2 - g1) * k);
        int b = Math.round(b1 + (b2 - b1) * k);
        return (r << 16) | (g << 8) | b;
    }

    public static int blendWithWhite(int targetRgb, float intensity) {
        return lerpRgb(0xFFFFFF, targetRgb, intensity);
    }

    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    public static int multiplyArgb(int argbA, int argbB) {
        if (argbA == 0xFFFFFFFF) {
            return argbB;
        }
        if (argbB == 0xFFFFFFFF) {
            return argbA;
        }
        int a = (((argbA >>> 24) & 0xFF) * ((argbB >>> 24) & 0xFF)) / 255;
        int r = (((argbA >>> 16) & 0xFF) * ((argbB >>> 16) & 0xFF)) / 255;
        int g = (((argbA >>> 8) & 0xFF) * ((argbB >>> 8) & 0xFF)) / 255;
        int b = ((argbA & 0xFF) * (argbB & 0xFF)) / 255;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
