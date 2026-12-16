// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.fabric;

import creamblyy.shieldstate.config.ShieldStateConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class ShieldStateClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ShieldStateConfig.load(
            FabricLoader.getInstance().getConfigDir().resolve("shieldstate.json").toFile()
        );
    }
}
