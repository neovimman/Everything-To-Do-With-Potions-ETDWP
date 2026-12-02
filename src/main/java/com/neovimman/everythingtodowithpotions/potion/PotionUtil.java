/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.potion;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PotionUtil {

    public static final int MAX_STACK_LIMIT = 99;

    private PotionUtil() {
    }

    public static boolean isPotionItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        Material type = item.getType();
        return type == Material.POTION
                || type == Material.SPLASH_POTION
                || type == Material.LINGERING_POTION;
    }

    public static String getPotionKey(ItemStack item) {
        PotionType base = getBasePotionType(item);
        return base == null ? null : base.getKey().getKey().toLowerCase(Locale.ROOT);
    }

    public static PotionType getBasePotionType(ItemStack item) {
        if (!isPotionItem(item)) {
            return null;
        }
        if (!(item.getItemMeta() instanceof PotionMeta meta)) {
            return null;
        }
        return meta.getBasePotionType();
    }

    public static List<PotionEffect> getEffects(ItemStack item) {
        if (!isPotionItem(item)) {
            return List.of();
        }
        if (!(item.getItemMeta() instanceof PotionMeta meta)) {
            return List.of();
        }
        List<PotionEffect> effects = new ArrayList<>();
        PotionType base = meta.getBasePotionType();
        if (base != null) {
            effects.addAll(base.getPotionEffects());
        }
        effects.addAll(meta.getCustomEffects());
        return effects;
    }

    public static int getBaseDurationTicks(ItemStack item) {
        PotionType base = getBasePotionType(item);
        return base == null ? -1 : getBaseDurationTicks(base);
    }

    public static int getBaseDurationTicks(PotionType base) {
        if (base == null) {
            return -1;
        }
        for (PotionEffect effect : base.getPotionEffects()) {
            if (!effect.getType().isInstant() && effect.getDuration() > 0) {
                return effect.getDuration();
            }
        }
        return -1;
    }

    public static ItemStack withDurationScale(ItemStack item, int durationTicks) {
        ItemStack copy = item == null ? null : item.clone();
        return copy != null && applyDurationScale(copy, durationTicks) ? copy : item;
    }

    public static boolean applyDurationScale(ItemStack item, int durationTicks) {
        int vanillaTicks = getBaseDurationTicks(item);
        if (vanillaTicks <= 0 || durationTicks <= 0) {
            return false;
        }
        float scale = (float) durationTicks / vanillaTicks;
        Float current = item.getData(DataComponentTypes.POTION_DURATION_SCALE);
        if (current != null && Math.abs(current - scale) < 0.001f) {
            return false;
        }
        item.setData(DataComponentTypes.POTION_DURATION_SCALE, scale);
        return true;
    }

    public static boolean clearDurationScale(ItemStack item) {
        if (!isPotionItem(item) || !item.isDataOverridden(DataComponentTypes.POTION_DURATION_SCALE)) {
            return false;
        }

        item.unsetData(DataComponentTypes.POTION_DURATION_SCALE);
        return true;
    }

    public static boolean applyMaxStackSize(ItemStack item, int maxStackSize) {
        if (!isPotionItem(item)) {
            return false;
        }
        int clamped = Math.max(1, Math.min(MAX_STACK_LIMIT, maxStackSize));
        Integer current = item.getData(DataComponentTypes.MAX_STACK_SIZE);
        if (current != null && current == clamped) {
            return false;
        }
        item.setData(DataComponentTypes.MAX_STACK_SIZE, clamped);
        return true;
    }

    public static boolean clearMaxStackSize(ItemStack item) {
        if (!isPotionItem(item) || !item.isDataOverridden(DataComponentTypes.MAX_STACK_SIZE)) {
            return false;
        }

        item.unsetData(DataComponentTypes.MAX_STACK_SIZE);
        return true;
    }
}
