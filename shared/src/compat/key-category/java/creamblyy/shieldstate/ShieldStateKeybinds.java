// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.shieldstate;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class ShieldStateKeybinds {
    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
        "key.shieldstate.toggle",
        InputConstants.UNKNOWN.getValue(),
        KeyMapping.Category.GAMEPLAY
    );

    private ShieldStateKeybinds() {
    }
}
