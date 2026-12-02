/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.listener;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import com.neovimman.everythingtodowithpotions.potion.PotionComponents;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.function.Supplier;

public final class StackListener implements Listener {

    private final Plugin plugin;
    private final Supplier<PotionConfig> configSource;

    public StackListener(Plugin plugin, Supplier<PotionConfig> configSource) {
        this.plugin = plugin;
        this.configSource = configSource;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        PotionConfig config = configSource.get();
        List<ItemStack> results = event.getResults();
        for (int i = 0; i < results.size(); i++) {
            ItemStack item = results.get(i);
            if (item != null && PotionComponents.sync(item, config).modified()) {
                results.set(i, item);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(ItemSpawnEvent event) {
        ItemStack item = event.getEntity().getItemStack();
        if (PotionComponents.sync(item, configSource.get()).modified()) {
            event.getEntity().setItemStack(item);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(InventoryPickupItemEvent event) {
        ItemStack item = event.getItem().getItemStack();
        if (PotionComponents.sync(item, configSource.get()).modified()) {
            event.getItem().setItemStack(item);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkLoad(ChunkLoadEvent event) {
        PotionConfig config = configSource.get();
        for (BlockState state : event.getChunk().getTileEntities()) {
            if (state instanceof Container container && syncInventory(container.getInventory(), config)) {

                container.update();
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {

        plugin.getServer().getScheduler().runTask(plugin,
                () -> applyToPlayer(event.getPlayer()));
    }

    public void applyToPlayer(Player player) {
        PotionConfig config = configSource.get();
        syncInventory(player.getInventory(), config);
        syncInventory(player.getEnderChest(), config);
    }

    public static boolean syncInventory(Inventory inventory, PotionConfig config) {
        boolean changed = false;
        for (ItemStack item : inventory.getContents()) {
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            if (PotionComponents.sync(item, config).modified()) {
                changed = true;
            }
        }
        return changed;
    }
}
