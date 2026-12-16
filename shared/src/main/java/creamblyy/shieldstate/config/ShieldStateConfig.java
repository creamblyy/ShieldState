// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public class ShieldStateConfig {
    public static final int DEFAULT_READY_RGB = 0x2EFF6B;
    public static final int DEFAULT_BLOCKING_RGB = 0x14D8FF;
    public static final int DEFAULT_DISABLED_RGB = 0xFF2E2E;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile ShieldStateConfig instance = new ShieldStateConfig();
    private static volatile File configFile;

    public boolean enabled = true;
    public boolean tintShieldModel = true;
    public boolean tintIdleShield = true;
    public boolean highlightBlocking = false;
    public boolean interpolateCooldown = true;
    public boolean showCrosshairIndicator = true;
    public boolean showSelfCooldownHud = true;
    public int tintIntensityPercent = 70;
    public String readyColor = "#2EFF6B";
    public String blockingColor = "#14D8FF";
    public String disabledColor = "#FF2E2E";

    public static ShieldStateConfig getInstance() {
        return instance;
    }

    public static void load(File file) {
        configFile = file;
        if (file != null && file.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                ShieldStateConfig loaded = GSON.fromJson(reader, ShieldStateConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    instance = loaded;
                }
            } catch (Exception ignored) {
            }
        }
        save();
    }

    public static void save() {
        File file = configFile;
        if (file == null) {
            return;
        }
        instance.sanitize();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(instance, writer);
        } catch (Exception ignored) {
        }
    }

    public void sanitize() {
        if (tintIntensityPercent < 0) {
            tintIntensityPercent = 0;
        } else if (tintIntensityPercent > 100) {
            tintIntensityPercent = 100;
        }
        readyColor = formatHex(parseHex(readyColor, DEFAULT_READY_RGB));
        blockingColor = formatHex(parseHex(blockingColor, DEFAULT_BLOCKING_RGB));
        disabledColor = formatHex(parseHex(disabledColor, DEFAULT_DISABLED_RGB));
    }

    public int getReadyRgb() {
        return parseHex(readyColor, DEFAULT_READY_RGB);
    }

    public void setReadyRgb(int rgb) {
        readyColor = formatHex(rgb);
    }

    public int getBlockingRgb() {
        return parseHex(blockingColor, DEFAULT_BLOCKING_RGB);
    }

    public void setBlockingRgb(int rgb) {
        blockingColor = formatHex(rgb);
    }

    public int getDisabledRgb() {
        return parseHex(disabledColor, DEFAULT_DISABLED_RGB);
    }

    public void setDisabledRgb(int rgb) {
        disabledColor = formatHex(rgb);
    }

    public static int parseHex(String value, int fallback) {
        if (value == null) {
            return fallback & 0xFFFFFF;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        } else if (trimmed.startsWith("0x") || trimmed.startsWith("0X")) {
            trimmed = trimmed.substring(2);
        }
        if (trimmed.length() != 6) {
            return fallback & 0xFFFFFF;
        }
        try {
            return Integer.parseInt(trimmed, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback & 0xFFFFFF;
        }
    }

    public static String formatHex(int rgb) {
        return String.format("#%06X", rgb & 0xFFFFFF);
    }

    public static boolean isValidHex(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        } else if (trimmed.startsWith("0x") || trimmed.startsWith("0X")) {
            trimmed = trimmed.substring(2);
        }
        if (trimmed.length() != 6) {
            return false;
        }
        try {
            Integer.parseInt(trimmed, 16);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
