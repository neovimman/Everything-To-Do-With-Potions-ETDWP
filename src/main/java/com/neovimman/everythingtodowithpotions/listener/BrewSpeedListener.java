/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.listener;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BrewingStartEvent;

import java.util.function.Supplier;

public final class BrewSpeedListener implements Listener {

    public static final int VANILLA_BREW_TICKS = 400;

    private final Supplier<PotionConfig> configSource;

    public BrewSpeedListener(Supplier<PotionConfig> configSource) {
        this.configSource = configSource;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBrewingStart(BrewingStartEvent event) {
        PotionConfig config = configSource.get();
        if (!config.behavior5Enabled()) {
            return;
        }
        double multiplier = config.brewSpeedMultiplier();
        if (multiplier == 1.0) {
            return;
        }
        event.setBrewingTime(scaleTicks(event.getBrewingTime(), multiplier));
        event.setRecipeBrewTime(scaleTicks(event.getRecipeBrewTime(), multiplier));
    }

    public static int scaleTicks(int ticks, double multiplier) {
        if (ticks <= 0 || multiplier <= 0 || !Double.isFinite(multiplier)) {
            return Math.max(1, ticks);
        }
        return Math.max(1, (int) Math.round(ticks / multiplier));
    }
}
