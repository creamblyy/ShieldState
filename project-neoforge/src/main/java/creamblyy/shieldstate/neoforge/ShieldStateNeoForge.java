// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate.neoforge;

import creamblyy.shieldstate.config.ClothConfigScreenFactory;
import creamblyy.shieldstate.config.ShieldStateConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "shieldstate", dist = Dist.CLIENT)
public class ShieldStateNeoForge {
    public ShieldStateNeoForge(ModContainer container) {
        ShieldStateConfig.load(FMLPaths.CONFIGDIR.get().resolve("shieldstate.json").toFile());
        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parent) -> ClothConfigScreenFactory.create(parent)
            );
        }
    }
}
