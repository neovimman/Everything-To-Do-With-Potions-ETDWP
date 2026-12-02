/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.listener;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import com.neovimman.everythingtodowithpotions.potion.PotionRules;
import com.neovimman.everythingtodowithpotions.potion.PotionUtil;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public final class BrewListener implements Listener {

    public static final int BREW_SLOTS = 3;

    private final Supplier<PotionConfig> configSource;

    public BrewListener(Supplier<PotionConfig> configSource) {
        this.configSource = configSource;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        PotionConfig config = configSource.get();
        if (processResults(config, event.getResults(), event.getContents()::getItem)) {
            event.setCancelled(true);
        }
    }

    public static boolean processResults(PotionConfig config,
                                         List<ItemStack> results,
                                         IntFunction<ItemStack> inputs) {
        if ((config.behavior2Enabled() || config.behavior3Enabled())
                && handleDisablers(config, results, inputs)) {
            return true;
        }
        if (config.behavior1Enabled()) {
            extendDurations(config, results);
        }
        return false;
    }

    private static boolean handleDisablers(PotionConfig config,
                                           List<ItemStack> results,
                                           IntFunction<ItemStack> inputs) {
        boolean anyDisabled = false;
        boolean anyKept = false;
        for (int i = 0; i < results.size(); i++) {
            ItemStack result = results.get(i);
            if (result == null || result.getType() == Material.AIR) {
                continue;
            }
            String key = PotionUtil.getPotionKey(result);
            if (PotionRules.isDisabled(config, key)) {
                anyDisabled = true;
                ItemStack input = inputs.apply(i);
                results.set(i, input == null || input.getType() == Material.AIR
                        ? new ItemStack(Material.AIR)
                        : input.clone());
            } else {
                anyKept = true;
            }
        }
        return anyDisabled && !anyKept;
    }

    private static void extendDurations(PotionConfig config, List<ItemStack> results) {
        for (int i = 0; i < results.size(); i++) {
            ItemStack result = results.get(i);
            if (result == null || result.getType() == Material.AIR) {
                continue;
            }
            String key = PotionUtil.getPotionKey(result);
            if (key != null && config.extendedPotions().contains(key)) {
                results.set(i, PotionUtil.withDurationScale(result, config.potentDurationTicks()));
            }
        }
    }
}
