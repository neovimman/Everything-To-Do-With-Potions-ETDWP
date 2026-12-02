/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.task;

import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import com.neovimman.everythingtodowithpotions.listener.BrewListener;
import com.neovimman.everythingtodowithpotions.listener.StackListener;
import com.neovimman.everythingtodowithpotions.potion.PotionComponents;
import com.neovimman.everythingtodowithpotions.potion.PotionRules;
import com.neovimman.everythingtodowithpotions.potion.PotionUtil;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.BrewingStand;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Supplier;

public final class PotionSweepTask extends BukkitRunnable {

    public static final int STAND_INTERVAL_TICKS = 40;
    public static final int FULL_INTERVAL_TICKS = 600;

    private static final int PERIOD_TICKS = 2;

    private final Plugin plugin;
    private final Supplier<PotionConfig> configSource;
    private long elapsed;

    public PotionSweepTask(Plugin plugin, Supplier<PotionConfig> configSource) {
        this.plugin = plugin;
        this.configSource = configSource;
    }

    public void start() {
        runTaskTimer(plugin, 0L, PERIOD_TICKS);
    }

    public void stop() {
        try {
            cancel();
        } catch (IllegalStateException ignored) {

        }
    }

    @Override
    public void run() {
        elapsed += PERIOD_TICKS;
        PotionConfig config = configSource.get();
        if (elapsed % STAND_INTERVAL_TICKS == 0) {
            sweepStands(config);
        }
        if (elapsed == STAND_INTERVAL_TICKS || elapsed % FULL_INTERVAL_TICKS == 0) {
            sweepAll(config);
        }
    }

    public void sweepAll() {
        sweepAll(configSource.get());
    }

    public void shutdownCleanup() {
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Container container) {
                        if (clearInventory(container.getInventory())) {
                            update(container);
                        }
                    }
                }
            }
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            clearInventory(player.getInventory());
            clearInventory(player.getEnderChest());
        }
    }

    private void sweepAll(PotionConfig config) {
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state instanceof Container container
                            && StackListener.syncInventory(container.getInventory(), config)) {
                        update(container);
                    }
                }
            }
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            StackListener.syncInventory(player.getInventory(), config);
            StackListener.syncInventory(player.getEnderChest(), config);
        }
    }

    private void sweepStands(PotionConfig config) {
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (!(state instanceof BrewingStand stand)) {
                        continue;
                    }
                    Inventory inventory = stand.getInventory();
                    boolean changed = StackListener.syncInventory(inventory, config);
                    changed |= removeDisabledPotions(inventory, config);
                    if (changed) {
                        update(stand);
                    }
                }
            }
        }
    }

    private static boolean removeDisabledPotions(Inventory inventory, PotionConfig config) {
        if (!config.behavior2Enabled() && !config.behavior3Enabled()) {
            return false;
        }
        boolean changed = false;
        for (int slot = 0; slot < BrewListener.BREW_SLOTS && slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            if (PotionRules.isDisabled(config, PotionUtil.getPotionKey(item))) {
                inventory.setItem(slot, new ItemStack(Material.AIR));
                changed = true;
            }
        }
        return changed;
    }

    private static boolean clearInventory(Inventory inventory) {
        boolean changed = false;
        for (ItemStack item : inventory.getContents()) {
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            if (PotionComponents.clear(item).modified()) {
                changed = true;
            }
        }
        return changed;
    }

    private static void update(BlockState state) {
        try {
            state.update();
        } catch (IllegalStateException ignored) {

        }
    }
}
