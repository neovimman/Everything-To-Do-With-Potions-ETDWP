/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.potion;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;

public final class PotionRules {

    private PotionRules() {
    }

    public static boolean isDisabled(PotionConfig config, String potionKey) {
        if (potionKey == null) {
            return false;
        }
        if (config.behavior2Enabled() && config.disabledPotions().contains(potionKey)) {
            return true;
        }
        return config.behavior3Enabled() && config.disabledPotentPotions().contains(potionKey);
    }
}
