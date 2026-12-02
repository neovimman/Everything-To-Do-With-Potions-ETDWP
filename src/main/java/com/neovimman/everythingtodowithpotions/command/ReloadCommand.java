/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.command;

import com.neovimman.everythingtodowithpotions.EverythingToDoWithPotions;
import com.neovimman.everythingtodowithpotions.config.PotionConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ReloadCommand implements CommandExecutor, TabCompleter {

    private static final NamedTextColor LABEL = NamedTextColor.GRAY;
    private static final NamedTextColor VALUE = NamedTextColor.WHITE;
    private static final NamedTextColor HEADER = NamedTextColor.GOLD;
    private static final NamedTextColor OK = NamedTextColor.GREEN;

    private final EverythingToDoWithPotions plugin;

    public ReloadCommand(EverythingToDoWithPotions plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {
        if (!sender.hasPermission("etdwp.admin")) {
            sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadEverything();
            sender.sendMessage(Component.text("Configuration reloaded.", OK));
            List<String> changes = plugin.configManager().lastChanges();
            if (changes.isEmpty()) {
                sender.sendMessage(Component.text("No settings changed.", LABEL));
            } else {
                sender.sendMessage(Component.text("Changes:", LABEL).decorate(TextDecoration.BOLD));
                for (String change : changes) {
                    sender.sendMessage(Component.text("  - " + change, VALUE));
                }
            }
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
            sender.sendMessage(buildInfo(plugin.configManager().potionConfig()));
            return true;
        }
        sender.sendMessage(Component.text("Usage: /etdwp reload | /etdwp info", NamedTextColor.YELLOW));
        return true;
    }

    private Component buildInfo(PotionConfig config) {
        Component title = Component.text("=== Everything To Do With Potions ===", HEADER)
                .decorate(TextDecoration.BOLD)
                .appendNewline();

        Component line1 = Component.text("  Behavior 1 - Extend Potent Durations: ", LABEL)
                .append(status(config.behavior1Enabled()))
                .append(Component.text("  duration: ", LABEL))
                .append(Component.text((config.potentDurationTicks() / 20) + "s", VALUE))
                .appendNewline()
                .append(Component.text("    potions: ", LABEL))
                .append(Component.text(formatList(config.extendedPotions()), VALUE))
                .appendNewline();

        Component line2 = Component.text("  Behavior 2 - Potion Disabler: ", LABEL)
                .append(status(config.behavior2Enabled()))
                .appendNewline()
                .append(Component.text("    disabled: ", LABEL))
                .append(Component.text(formatList(config.disabledPotions()), VALUE))
                .appendNewline();

        Component line3 = Component.text("  Behavior 3 - Potion Potency Disabler: ", LABEL)
                .append(status(config.behavior3Enabled()))
                .appendNewline()
                .append(Component.text("    disabled potent: ", LABEL))
                .append(Component.text(formatList(config.disabledPotentPotions()), VALUE))
                .appendNewline();

        Component line4 = Component.text("  Behavior 4 - Potion Stacker: ", LABEL)
                .append(status(config.behavior4Enabled()))
                .appendNewline()
                .append(Component.text("    stack sizes: ", LABEL))
                .append(Component.text(formatMap(config.stackSizes()), VALUE))
                .appendNewline();

        Component line5 = Component.text("  Behavior 5 - Brew Speed: ", LABEL)
                .append(status(config.behavior5Enabled()))
                .append(Component.text("  multiplier: ", LABEL))
                .append(Component.text(String.valueOf(config.brewSpeedMultiplier()), VALUE))
                .appendNewline();

        return title.append(line1).append(line2).append(line3).append(line4).append(line5);
    }

    private Component status(boolean enabled) {
        return enabled
                ? Component.text("enabled", OK)
                : Component.text("disabled", NamedTextColor.RED);
    }

    private String formatList(java.util.Set<String> values) {
        return values.isEmpty() ? "(none)" : String.join(", ", values);
    }

    private String formatMap(Map<String, Integer> values) {
        if (values.isEmpty()) {
            return "(none)";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : values.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender,
                                      @NotNull Command command,
                                      @NotNull String alias,
                                      @NotNull String[] args) {
        return tabOptions(sender, args);
    }

    static List<String> tabOptions(CommandSender sender, String[] args) {
        if (!sender.hasPermission("etdwp.admin") || args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return List.of("reload", "info").stream()
                .filter(option -> option.startsWith(prefix))
                .toList();
    }
}
