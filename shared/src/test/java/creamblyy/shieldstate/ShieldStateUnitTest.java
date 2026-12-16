// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate;

import creamblyy.shieldstate.config.ShieldStateConfig;
import creamblyy.shieldstate.render.ShieldColorUtil;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ShieldStateUnitTest {
    public static void main(String[] args) throws Exception {
        testColorUtil();
        testConfigSanitizeAndRoundtrip();
        System.out.println("ShieldStateUnitTest: all assertions passed.");
    }

    private static void testColorUtil() {
        assertEquals(0x000000, ShieldColorUtil.lerpRgb(0x000000, 0xFFFFFF, -0.5f), "clamp low");
        assertEquals(0xFFFFFF, ShieldColorUtil.lerpRgb(0x000000, 0xFFFFFF, 1.5f), "clamp high");
        assertEquals(0xFF0000, ShieldColorUtil.lerpRgb(0xFF0000, 0x00FF00, 0.0f), "lerp start");
        assertEquals(0x00FF00, ShieldColorUtil.lerpRgb(0xFF0000, 0x00FF00, 1.0f), "lerp end");
        assertEquals(0x808000, ShieldColorUtil.lerpRgb(0xFF0000, 0x00FF00, 0.5f), "lerp mid");

        assertEquals(0xFFFFFF, ShieldColorUtil.blendWithWhite(0xFF0000, 0.0f), "zero intensity");
        assertEquals(0xFF0000, ShieldColorUtil.blendWithWhite(0xFF0000, 1.0f), "full intensity");

        assertEquals(0x80FF0000, ShieldColorUtil.withAlpha(0xFF0000, 0x80), "withAlpha");
        assertEquals(0xFF800040, ShieldColorUtil.multiplyArgb(0xFFFF0080, 0xFF808080), "multiplyArgb");
    }

    private static void testConfigSanitizeAndRoundtrip() throws Exception {
        assertEquals(0x12AB34, ShieldStateConfig.parseHex("#12ab34", 0), "parse #hex");
        assertEquals(0x12AB34, ShieldStateConfig.parseHex("0x12AB34", 0), "parse 0xhex");
        assertEquals(0xABCDEF, ShieldStateConfig.parseHex("bad", 0xABCDEF), "fallback invalid");

        Path tempDir = Files.createTempDirectory("shieldstate-test");
        Path cfgPath = tempDir.resolve("shieldstate.json");

        ShieldStateConfig.load(cfgPath.toFile());
        ShieldStateConfig cfg = ShieldStateConfig.getInstance();
        cfg.tintIntensityPercent = 140;
        cfg.readyColor = "not-a-color";
        cfg.setDisabledRgb(0xAA1122);
        ShieldStateConfig.save();

        ShieldStateConfig.load(cfgPath.toFile());
        ShieldStateConfig reloaded = ShieldStateConfig.getInstance();
        assertEquals(100, reloaded.tintIntensityPercent, "intensity clamped");
        assertEquals("#2EFF6B", reloaded.readyColor, "invalid hex restored to default");
        assertEquals("#AA1122", reloaded.disabledColor, "saved disabledColor");
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected=" + expected + " actual=" + actual);
        }
    }
}
