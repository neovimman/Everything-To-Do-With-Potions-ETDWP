/*
 * Everything To Do With Potions
 * Copyright (c) 2026 neovimMan
 *
 * Licensed under the MIT License.
 * All Rights Reserved.
 */

package com.neovimman.everythingtodowithpotions.config;

import java.util.Locale;

public final class DurationParser {

    public static final int TICKS_PER_SECOND = 20;

    public static final int MAX_SECONDS = 24 * 60 * 60;

    private DurationParser() {
    }

    public static int parseSeconds(String value) {
        if (value == null) {
            return -1;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return -1;
        }
        if (trimmed.contains(":")) {
            return parseColonTime(trimmed);
        }
        try {
            long seconds = Long.parseLong(trimmed);
            return validSeconds(seconds);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static int parseTicks(String value) {
        int seconds = parseSeconds(value);
        return seconds < 0 ? -1 : seconds * TICKS_PER_SECOND;
    }

    private static int parseColonTime(String value) {
        String[] parts = value.split(":", -1);
        long seconds = 0;
        for (String part : parts) {
            if (part.isEmpty()) {
                return -1;
            }
            long component;
            try {
                component = Long.parseLong(part.trim());
            } catch (NumberFormatException e) {
                return -1;
            }
            if (component < 0) {
                return -1;
            }

            if (seconds > (MAX_SECONDS + 59L) / 60L) {
                return -1;
            }
            seconds = seconds * 60 + component;
            if (seconds > MAX_SECONDS) {
                return -1;
            }
        }
        return validSeconds(seconds);
    }

    private static int validSeconds(long seconds) {
        if (seconds < 0 || seconds > MAX_SECONDS) {
            return -1;
        }
        return (int) seconds;
    }
}
