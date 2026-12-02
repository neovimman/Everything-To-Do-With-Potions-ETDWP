/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions;

import com.neovimman.everythingtodowithpotions.command.ReloadCommand;
import com.neovimman.everythingtodowithpotions.config.ConfigManager;
import com.neovimman.everythingtodowithpotions.listener.BrewListener;
import com.neovimman.everythingtodowithpotions.listener.BrewSpeedListener;
import com.neovimman.everythingtodowithpotions.listener.PotionUseListener;
import com.neovimman.everythingtodowithpotions.listener.StackListener;
import com.neovimman.everythingtodowithpotions.task.PotionSweepTask;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class EverythingToDoWithPotions extends JavaPlugin {

    private ConfigManager configManager;
    private StackListener stackListener;
    private PotionSweepTask sweepTask;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.stackListener = new StackListener(this, configManager);
        this.sweepTask = new PotionSweepTask(this, configManager);

        getServer().getPluginManager().registerEvents(new BrewListener(configManager), this);
        getServer().getPluginManager().registerEvents(new PotionUseListener(configManager), this);
        getServer().getPluginManager().registerEvents(new BrewSpeedListener(configManager), this);
        getServer().getPluginManager().registerEvents(stackListener, this);

        PluginCommand command = getCommand("etdwp");
        if (command == null) {
            throw new IllegalStateException("etdwp command is missing from plugin.yml");
        }
        ReloadCommand reloadCommand = new ReloadCommand(this);
        command.setExecutor(reloadCommand);
        command.setTabCompleter(reloadCommand);

        sweepTask.start();

        getLogger().info("Everything To Do With Potions enabled.");
    }

    @Override
    public void onDisable() {
        if (sweepTask != null) {

            sweepTask.shutdownCleanup();
            sweepTask.stop();
        }

        getServer().getScheduler().cancelTasks(this);
        getLogger().info("Everything To Do With Potions disabled.");
    }

    public void reloadEverything() {
        configManager.reload();
        if (sweepTask != null) {
            sweepTask.sweepAll();
        }
    }

    public ConfigManager configManager() {
        return configManager;
    }
}
