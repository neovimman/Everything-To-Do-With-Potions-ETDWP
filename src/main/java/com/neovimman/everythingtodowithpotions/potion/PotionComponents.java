/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.potion;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import org.bukkit.inventory.ItemStack;

public final class PotionComponents {

    public enum Result {

        UNCHANGED,

        CHANGED,

        REMOVED;

        public boolean modified() {
            return this != UNCHANGED;
        }
    }

    private PotionComponents() {
    }

    public static Result sync(ItemStack item, PotionConfig config) {
        if (!PotionUtil.isPotionItem(item)) {
            return Result.UNCHANGED;
        }
        String key = PotionUtil.getPotionKey(item);
        if (key == null) {
            return Result.UNCHANGED;
        }

        Result duration = syncDuration(item, config, key);
        Result stackSize = syncStackSize(item, config, key);
        if (duration == Result.REMOVED || stackSize == Result.REMOVED) {
            return Result.REMOVED;
        }
        if (duration == Result.CHANGED || stackSize == Result.CHANGED) {
            return Result.CHANGED;
        }
        return Result.UNCHANGED;
    }

    public static Result clear(ItemStack item) {
        if (!PotionUtil.isPotionItem(item)) {
            return Result.UNCHANGED;
        }
        boolean removed = PotionUtil.clearDurationScale(item);
        removed |= PotionUtil.clearMaxStackSize(item);
        return removed ? Result.REMOVED : Result.UNCHANGED;
    }

    private static Result syncDuration(ItemStack item, PotionConfig config, String key) {
        if (config.behavior1Enabled() && config.extendedPotions().contains(key)) {
            return PotionUtil.applyDurationScale(item, config.potentDurationTicks())
                    ? Result.CHANGED
                    : Result.UNCHANGED;
        }

        return PotionUtil.clearDurationScale(item) ? Result.REMOVED : Result.UNCHANGED;
    }

    private static Result syncStackSize(ItemStack item, PotionConfig config, String key) {
        Integer max = config.behavior4Enabled() ? config.stackSizes().get(key) : null;
        if (max != null) {
            return PotionUtil.applyMaxStackSize(item, max) ? Result.CHANGED : Result.UNCHANGED;
        }
        return PotionUtil.clearMaxStackSize(item) ? Result.REMOVED : Result.UNCHANGED;
    }
}
