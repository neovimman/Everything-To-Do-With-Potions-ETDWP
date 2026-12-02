/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.config;

import com.neovimman.everythingtodowithpotions.EverythingToDoWithPotions;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ConfigManager implements Supplier<PotionConfig> {

    private final EverythingToDoWithPotions plugin;
    private PotionConfig potionConfig;
    private List<String> lastChanges = new ArrayList<>();

    public ConfigManager(EverythingToDoWithPotions plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        PotionConfig previous = this.potionConfig;
        this.potionConfig = PotionConfig.from(plugin.getConfig(), plugin.getLogger());
        this.lastChanges = previous == null ? List.of("Configuration loaded for the first time.")
                : potionConfig.diff(previous);
        plugin.getLogger().info("Configuration loaded: " + potionConfig.summary());
        for (String change : lastChanges) {
            plugin.getLogger().info("  - " + change);
        }
    }

    @Override
    public PotionConfig get() {
        return potionConfig;
    }

    public PotionConfig potionConfig() {
        return potionConfig;
    }

    public List<String> lastChanges() {
        return lastChanges;
    }
}
