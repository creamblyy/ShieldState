// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Optional;

public final class ClothConfigScreenFactory {
    private ClothConfigScreenFactory() {
    }

    public static Screen create(Screen parent) {
        ShieldStateConfig config = ShieldStateConfig.getInstance();
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("text.autoconfig.shieldstate.title"))
            .setSavingRunnable(ShieldStateConfig::save);

        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("text.autoconfig.shieldstate.title"));
        ConfigEntryBuilder eb = builder.entryBuilder();

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.enabled"),
                config.enabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.enabled.@Tooltip"))
            .setSaveConsumer(val -> config.enabled = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.tintShieldModel"),
                config.tintShieldModel)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.tintShieldModel.@Tooltip"))
            .setSaveConsumer(val -> config.tintShieldModel = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.tintIdleShield"),
                config.tintIdleShield)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.tintIdleShield.@Tooltip"))
            .setSaveConsumer(val -> config.tintIdleShield = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.highlightBlocking"),
                config.highlightBlocking)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.highlightBlocking.@Tooltip"))
            .setSaveConsumer(val -> config.highlightBlocking = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.interpolateCooldown"),
                config.interpolateCooldown)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.interpolateCooldown.@Tooltip"))
            .setSaveConsumer(val -> config.interpolateCooldown = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.showCrosshairIndicator"),
                config.showCrosshairIndicator)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.showCrosshairIndicator.@Tooltip"))
            .setSaveConsumer(val -> config.showCrosshairIndicator = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                Component.translatable("text.autoconfig.shieldstate.option.showSelfCooldownHud"),
                config.showSelfCooldownHud)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.showSelfCooldownHud.@Tooltip"))
            .setSaveConsumer(val -> config.showSelfCooldownHud = val)
            .build());

        general.addEntry(eb.startIntSlider(
                Component.translatable("text.autoconfig.shieldstate.option.tintIntensityPercent"),
                config.tintIntensityPercent,
                0,
                100)
            .setDefaultValue(70)
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.tintIntensityPercent.@Tooltip"))
            .setSaveConsumer(val -> config.tintIntensityPercent = val)
            .build());

        general.addEntry(eb.startStrField(
                Component.translatable("text.autoconfig.shieldstate.option.readyColor"),
                config.readyColor)
            .setDefaultValue("#2EFF6B")
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.readyColor.@Tooltip"))
            .setErrorSupplier(ClothConfigScreenFactory::validateHex)
            .setSaveConsumer(val -> config.readyColor = val)
            .build());

        general.addEntry(eb.startStrField(
                Component.translatable("text.autoconfig.shieldstate.option.blockingColor"),
                config.blockingColor)
            .setDefaultValue("#14D8FF")
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.blockingColor.@Tooltip"))
            .setErrorSupplier(ClothConfigScreenFactory::validateHex)
            .setSaveConsumer(val -> config.blockingColor = val)
            .build());

        general.addEntry(eb.startStrField(
                Component.translatable("text.autoconfig.shieldstate.option.disabledColor"),
                config.disabledColor)
            .setDefaultValue("#FF2E2E")
            .setTooltip(Component.translatable("text.autoconfig.shieldstate.option.disabledColor.@Tooltip"))
            .setErrorSupplier(ClothConfigScreenFactory::validateHex)
            .setSaveConsumer(val -> config.disabledColor = val)
            .build());

        return builder.build();
    }

    private static Optional<Component> validateHex(String value) {
        if (ShieldStateConfig.isValidHex(value)) {
            return Optional.empty();
        }
        return Optional.of(Component.literal("Expected #RRGGBB hex color"));
    }
}
