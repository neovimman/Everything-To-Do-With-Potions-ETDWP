/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.config;

import com.neovimman.everythingtodowithpotions.potion.PotionUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.logging.Logger;

public final class PotionConfig {

    private static final String DEFAULT_DURATION = "8:00";

    private final boolean behavior1Enabled;
    private final int potentDurationTicks;
    private final Set<String> extendedPotions;
    private final boolean behavior2Enabled;
    private final Set<String> disabledPotions;
    private final boolean behavior3Enabled;
    private final Set<String> disabledPotentPotions;
    private final boolean behavior4Enabled;
    private final Map<String, Integer> stackSizes;
    private final boolean behavior5Enabled;
    private final double brewSpeedMultiplier;

    private PotionConfig(boolean behavior1Enabled,
                         int potentDurationTicks,
                         Set<String> extendedPotions,
                         boolean behavior2Enabled,
                         Set<String> disabledPotions,
                         boolean behavior3Enabled,
                         Set<String> disabledPotentPotions,
                         boolean behavior4Enabled,
                         Map<String, Integer> stackSizes,
                         boolean behavior5Enabled,
                         double brewSpeedMultiplier) {
        this.behavior1Enabled = behavior1Enabled;
        this.potentDurationTicks = potentDurationTicks;
        this.extendedPotions = Collections.unmodifiableSet(extendedPotions);
        this.behavior2Enabled = behavior2Enabled;
        this.disabledPotions = Collections.unmodifiableSet(disabledPotions);
        this.behavior3Enabled = behavior3Enabled;
        this.disabledPotentPotions = Collections.unmodifiableSet(disabledPotentPotions);
        this.behavior4Enabled = behavior4Enabled;
        this.stackSizes = Collections.unmodifiableMap(stackSizes);
        this.behavior5Enabled = behavior5Enabled;
        this.brewSpeedMultiplier = brewSpeedMultiplier;
    }

    public static PotionConfig from(FileConfiguration config, Logger logger) {
        boolean behavior1 = config.getBoolean("behavior-1-extend-potent-durations.enabled", true);
        String rawDuration = stringValue(
                config.get("behavior-1-extend-potent-durations.potent-potion-duration"), DEFAULT_DURATION);
        int potentTicks = DurationParser.parseTicks(rawDuration);
        if (potentTicks <= 0) {
            logger.warning("Invalid potent-potion-duration in config.yml ('" + rawDuration
                    + "'); expected a positive time up to 24:00:00. Falling back to 8:00.");
            potentTicks = DurationParser.parseTicks(DEFAULT_DURATION);
        }
        Set<String> extended = readPotionList(config,
                "behavior-1-extend-potent-durations.extended-potions", logger,
                key -> true, "a vanilla potion key");
        extended.removeIf(key -> {
            if (hasTimedBaseEffect(key)) {
                return false;
            }
            logger.warning("behavior-1-extend-potent-durations.extended-potions: '" + key
                    + "' has no timed effect (instant-only or effectless potion); ignored.");
            return true;
        });

        boolean behavior2 = config.getBoolean("behavior-2-potion-disabler.enabled", true);
        Set<String> disabled = readPotionList(config,
                "behavior-2-potion-disabler.disabled-potions", logger,
                key -> true, "a vanilla potion key");

        boolean behavior3 = config.getBoolean("behavior-3-potion-potency-disabler.enabled", true);
        Set<String> disabledPotent = readPotionList(config,
                "behavior-3-potion-potency-disabler.disabled-potent-potions", logger,
                key -> key.startsWith("strong_"), "a potent (strong_*) potion key");

        boolean behavior4 = config.getBoolean("behavior-4-potion-stacker.enabled", true);
        Map<String, Integer> stackSizes = readStackSizes(config,
                "behavior-4-potion-stacker.stack-sizes", logger);

        boolean behavior5 = config.getBoolean("behavior-5-brew-speed.enabled", true);
        double multiplier = config.getDouble("behavior-5-brew-speed.brew-speed-multiplier", 1.0);
        if (!Double.isFinite(multiplier) || multiplier <= 0 || multiplier > 100) {
            logger.warning("Invalid brew-speed-multiplier in config.yml (" + multiplier
                    + "); expected a number greater than 0 and at most 100. Falling back to 1.0.");
            multiplier = 1.0;
        }

        return new PotionConfig(behavior1, potentTicks, extended,
                behavior2, disabled,
                behavior3, disabledPotent,
                behavior4, stackSizes,
                behavior5, multiplier);
    }

    private static String stringValue(Object raw, String fallback) {
        return raw == null ? fallback : String.valueOf(raw);
    }

    private static Set<String> readPotionList(FileConfiguration config,
                                              String path,
                                              Logger logger,
                                              Predicate<String> acceptedKey,
                                              String requirement) {
        Set<String> result = new HashSet<>();
        Object raw = config.get(path);
        if (raw == null) {
            return result;
        }

        List<String> values = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object entry : list) {
                if (entry instanceof String text) {
                    values.add(text);
                } else {
                    logger.warning(path + ": ignoring non-text entry '" + entry + "'.");
                }
            }
        } else if (raw instanceof String text) {
            logger.warning(path + " should be a YAML list; reading '" + text
                    + "' as a single entry. Add a '-' before it in config.yml.");
            values.add(text);
        } else {
            logger.warning(path + " should be a YAML list of potion keys; ignoring value '" + raw + "'.");
            return result;
        }

        for (String value : values) {
            Set<String> expanded = expandPotionKey(value);
            if (expanded.isEmpty()) {
                logger.warning(path + ": '" + value + "' matched no potion keys (ignored).");
                continue;
            }
            boolean added = false;
            for (String key : expanded) {
                if (!isKnownPotionKey(key)) {
                    logger.warning(path + ": unknown potion key '" + key + "' from '"
                            + value + "' (ignored).");
                    continue;
                }
                if (!acceptedKey.test(key)) {
                    continue;
                }
                result.add(key);
                added = true;
            }
            if (!added && expanded.stream().anyMatch(PotionConfig::isKnownPotionKey)) {
                logger.warning(path + ": '" + value + "' does not match " + requirement + " (ignored).");
            }
        }
        return result;
    }

    private static Map<String, Integer> readStackSizes(FileConfiguration config,
                                                       String path,
                                                       Logger logger) {
        Map<String, Integer> result = new HashMap<>();
        Object raw = config.get(path);
        if (raw == null) {
            return result;
        }
        if (!(raw instanceof ConfigurationSection) && !(raw instanceof Map<?, ?>)) {
            logger.warning(path + " should be a mapping of potion key -> stack size; ignoring value '"
                    + raw + "'.");
            return result;
        }
        ConfigurationSection section = config.getConfigurationSection(path);
        if (section == null) {
            logger.warning(path + " is not a valid mapping of potion key -> stack size; ignoring it.");
            return result;
        }

        for (String key : section.getKeys(false)) {
            Integer value = asInteger(section.get(key));
            if (value == null) {
                logger.warning(path + ": stack size for '" + key + "' must be a whole number (ignored).");
                continue;
            }
            if (value < 1) {
                logger.warning(path + ": stack size for '" + key + "' must be at least 1 (ignored).");
                continue;
            }
            if (value > PotionUtil.MAX_STACK_LIMIT) {
                logger.warning(path + ": stack size for '" + key + "' is " + value
                        + "; clamping to " + PotionUtil.MAX_STACK_LIMIT + ".");
                value = PotionUtil.MAX_STACK_LIMIT;
            }
            Set<String> expanded = expandPotionKey(key);
            if (expanded.isEmpty()) {
                logger.warning(path + ": '" + key + "' matched no potion keys (ignored).");
                continue;
            }
            for (String expandedKey : expanded) {
                if (!isKnownPotionKey(expandedKey)) {
                    logger.warning(path + ": unknown potion key '" + expandedKey + "' from '"
                            + key + "' (ignored).");
                    continue;
                }
                result.put(expandedKey, value);
            }
        }
        return result;
    }

    private static Integer asInteger(Object raw) {
        if (raw instanceof Number number) {
            return number.intValue();
        }
        if (raw instanceof String text) {
            try {
                return Integer.parseInt(text.trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    static Set<String> expandPotionKey(String raw) {
        if (raw == null) {
            return Set.of();
        }
        String cleaned = clean(raw);
        if (cleaned.startsWith("all_")) {
            String effect = alias(cleaned.substring("all_".length()));
            Set<String> result = new HashSet<>();
            for (PotionType type : PotionType.values()) {
                String key = type.getKey().getKey();
                if (key.equals(effect) || key.equals("long_" + effect) || key.equals("strong_" + effect)) {
                    result.add(key);
                }
            }
            return result;
        }
        String canonical = normalizePotionKey(raw);
        return canonical.isEmpty() ? Set.of() : Set.of(canonical);
    }

    static String normalizePotionKey(String raw) {
        if (raw == null) {
            return "";
        }
        String s = clean(raw);
        if (isKnownPotionKey(s)) {
            return s;
        }
        String[] parts = s.split("_");
        if (parts.length == 2) {
            String effect = alias(parts[0]);
            String level = parts[1];
            if (level.equals("ii") || level.equals("2") || level.equals("two")) {
                String strong = "strong_" + effect;
                if (isKnownPotionKey(strong)) {
                    return strong;
                }
            }
        }
        return s;
    }

    private static String clean(String raw) {
        return raw.trim().toLowerCase(Locale.ROOT)
                .replace("minecraft:", "")
                .replace('-', '_')
                .replace(' ', '_')
                .replace(':', '_');
    }

    private static String alias(String effect) {
        return switch (effect) {
            case "speed" -> "swiftness";
            case "jump", "jump_boost", "leap" -> "leaping";
            case "health", "instant_health", "heal" -> "healing";
            case "damage", "instant_damage", "harm" -> "harming";
            default -> effect;
        };
    }

    private static boolean isKnownPotionKey(String key) {
        for (PotionType type : PotionType.values()) {
            if (type.getKey().getKey().equals(key)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTimedBaseEffect(String key) {
        for (PotionType type : PotionType.values()) {
            if (type.getKey().getKey().equals(key)) {
                return PotionUtil.getBaseDurationTicks(type) > 0;
            }
        }
        return false;
    }

    public String summary() {
        return "extend[enabled=" + behavior1Enabled
                + " duration=" + (potentDurationTicks / 20) + "s potions=" + extendedPotions + "]"
                + " disabler[enabled=" + behavior2Enabled + " disabled=" + disabledPotions + "]"
                + " potencyDisabler[enabled=" + behavior3Enabled
                + " disabled=" + disabledPotentPotions + "]"
                + " stacker[enabled=" + behavior4Enabled + " sizes=" + stackSizes + "]"
                + " brewSpeed[enabled=" + behavior5Enabled + " multiplier=" + brewSpeedMultiplier + "]";
    }

    public List<String> diff(PotionConfig previous) {
        List<String> changes = new ArrayList<>();
        if (previous.behavior1Enabled != behavior1Enabled) {
            changes.add("Behavior 1 (extend): enabled " + previous.behavior1Enabled + " -> " + behavior1Enabled);
        }
        if (previous.potentDurationTicks != potentDurationTicks) {
            changes.add("Behavior 1 (extend): duration "
                    + (previous.potentDurationTicks / 20) + "s -> " + (potentDurationTicks / 20) + "s");
        }
        diffSet("Behavior 1 (extend)", "extended potions", previous.extendedPotions, extendedPotions, changes);
        if (previous.behavior2Enabled != behavior2Enabled) {
            changes.add("Behavior 2 (disabler): enabled " + previous.behavior2Enabled + " -> " + behavior2Enabled);
        }
        diffSet("Behavior 2 (disabler)", "disabled potions", previous.disabledPotions, disabledPotions, changes);
        if (previous.behavior3Enabled != behavior3Enabled) {
            changes.add("Behavior 3 (potency disabler): enabled "
                    + previous.behavior3Enabled + " -> " + behavior3Enabled);
        }
        diffSet("Behavior 3 (potency disabler)", "disabled potent potions",
                previous.disabledPotentPotions, disabledPotentPotions, changes);
        if (previous.behavior4Enabled != behavior4Enabled) {
            changes.add("Behavior 4 (stacker): enabled " + previous.behavior4Enabled + " -> " + behavior4Enabled);
        }
        diffMap("Behavior 4 (stacker)", "stack sizes", previous.stackSizes, stackSizes, changes);
        if (previous.behavior5Enabled != behavior5Enabled) {
            changes.add("Behavior 5 (brew speed): enabled " + previous.behavior5Enabled + " -> " + behavior5Enabled);
        }
        if (previous.brewSpeedMultiplier != brewSpeedMultiplier) {
            changes.add("Behavior 5 (brew speed): multiplier "
                    + previous.brewSpeedMultiplier + " -> " + brewSpeedMultiplier);
        }
        return changes;
    }

    private static void diffSet(String behavior, String label,
                                Set<String> oldValues, Set<String> newValues, List<String> out) {
        Set<String> added = new HashSet<>(newValues);
        added.removeAll(oldValues);
        Set<String> removed = new HashSet<>(oldValues);
        removed.removeAll(newValues);
        if (!added.isEmpty()) {
            out.add(behavior + ": added to " + label + " -> " + added);
        }
        if (!removed.isEmpty()) {
            out.add(behavior + ": removed from " + label + " -> " + removed);
        }
    }

    private static void diffMap(String behavior, String label,
                                Map<String, Integer> oldValues, Map<String, Integer> newValues, List<String> out) {
        Set<String> keys = new HashSet<>();
        keys.addAll(oldValues.keySet());
        keys.addAll(newValues.keySet());
        for (String key : keys) {
            Integer oldV = oldValues.get(key);
            Integer newV = newValues.get(key);
            if (oldV == null) {
                out.add(behavior + ": added " + label + " entry " + key + " = " + newV);
            } else if (newV == null) {
                out.add(behavior + ": removed " + label + " entry " + key);
            } else if (!oldV.equals(newV)) {
                out.add(behavior + ": " + label + " entry " + key + " " + oldV + " -> " + newV);
            }
        }
    }

    public boolean behavior1Enabled() {
        return behavior1Enabled;
    }

    public int potentDurationTicks() {
        return potentDurationTicks;
    }

    public Set<String> extendedPotions() {
        return extendedPotions;
    }

    public boolean behavior2Enabled() {
        return behavior2Enabled;
    }

    public Set<String> disabledPotions() {
        return disabledPotions;
    }

    public boolean behavior3Enabled() {
        return behavior3Enabled;
    }

    public Set<String> disabledPotentPotions() {
        return disabledPotentPotions;
    }

    public boolean behavior4Enabled() {
        return behavior4Enabled;
    }

    public Map<String, Integer> stackSizes() {
        return stackSizes;
    }

    public boolean behavior5Enabled() {
        return behavior5Enabled;
    }

    public double brewSpeedMultiplier() {
        return brewSpeedMultiplier;
    }
}
