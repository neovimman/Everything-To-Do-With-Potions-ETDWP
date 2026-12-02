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
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.Map;
import java.util.function.Supplier;

public final class PotionUseListener implements Listener {

    private final Supplier<PotionConfig> configSource;

    public PotionUseListener(Supplier<PotionConfig> configSource) {
        this.configSource = configSource;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrink(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        String key = PotionUtil.getPotionKey(item);
        if (key == null) {
            return;
        }
        PotionConfig config = configSource.get();

        if (PotionRules.isDisabled(config, key)) {
            event.setCancelled(true);
            return;
        }

        if (config.behavior1Enabled()
                && config.extendedPotions().contains(key)
                && PotionUtil.getBaseDurationTicks(item) > 0) {
            event.setCancelled(true);
            applyExtendedDrink(event, config);
        }
    }

    private void applyExtendedDrink(PlayerItemConsumeEvent event, PotionConfig config) {
        Player player = event.getPlayer();
        ItemStack consumed = event.getItem();

        int vanillaTicks = PotionUtil.getBaseDurationTicks(consumed);
        float scale = (float) config.potentDurationTicks() / vanillaTicks;
        for (PotionEffect effect : PotionUtil.getEffects(consumed)) {
            int duration = effect.getType().isInstant()
                    ? effect.getDuration()
                    : Math.max(1, Math.round(effect.getDuration() * scale));
            player.addPotionEffect(new PotionEffect(
                    effect.getType(),
                    duration,
                    effect.getAmplifier(),
                    effect.isAmbient(),
                    effect.hasParticles(),
                    effect.hasIcon()), true);
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            consumeOne(player, event.getHand());
            giveGlassBottle(player);
        }
    }

    private static void consumeOne(Player player, EquipmentSlot hand) {
        ItemStack handItem = hand == EquipmentSlot.OFF_HAND
                ? player.getInventory().getItemInOffHand()
                : player.getInventory().getItemInMainHand();
        if (handItem == null || handItem.getType() == Material.AIR) {
            return;
        }
        int remaining = handItem.getAmount() - 1;
        ItemStack updated = remaining <= 0 ? new ItemStack(Material.AIR) : handItem.clone();
        if (remaining > 0) {
            updated.setAmount(remaining);
        }
        if (hand == EquipmentSlot.OFF_HAND) {
            player.getInventory().setItemInOffHand(updated);
        } else {
            player.getInventory().setItemInMainHand(updated);
        }
    }

    private static void giveGlassBottle(Player player) {
        Map<Integer, ItemStack> leftovers = player.getInventory()
                .addItem(new ItemStack(Material.GLASS_BOTTLE));
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof ThrownPotion potion)) {
            return;
        }
        ItemStack item = potion.getItem();
        String key = PotionUtil.getPotionKey(item);
        if (key == null) {
            return;
        }
        PotionConfig config = configSource.get();

        if (PotionRules.isDisabled(config, key)) {
            event.setCancelled(true);
            return;
        }

        potion.setItem(extendedThrowItem(config, item));
    }

    public static ItemStack extendedThrowItem(PotionConfig config, ItemStack item) {
        String key = PotionUtil.getPotionKey(item);
        if (key != null && config.behavior1Enabled() && config.extendedPotions().contains(key)) {
            return PotionUtil.withDurationScale(item, config.potentDurationTicks());
        }
        return item;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSplash(PotionSplashEvent event) {
        if (isDisabled(event.getPotion().getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onLingering(LingeringPotionSplashEvent event) {
        if (event.getEntity() instanceof ThrownPotion potion && isDisabled(potion.getItem())) {
            event.setCancelled(true);
        }
    }

    private boolean isDisabled(ItemStack item) {
        return PotionRules.isDisabled(configSource.get(), PotionUtil.getPotionKey(item));
    }
}
