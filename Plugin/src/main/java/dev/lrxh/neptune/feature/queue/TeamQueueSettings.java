package dev.lrxh.neptune.feature.queue;

import dev.lrxh.neptune.configs.impl.SettingsLocale;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.impl.KitRule;
import dev.lrxh.neptune.utils.ServerUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class TeamQueueSettings {
    private static final Set<String> WARNED_ENTRIES = new HashSet<>();

    private TeamQueueSettings() {
    }

    public static List<Integer> getSizes(Kit kit) {
        if (!SettingsLocale.TEAM_QUEUE_ENABLED.getBoolean() || !isTeamQueueable(kit)) return List.of();

        List<Integer> sizes = parseSizes(SettingsLocale.TEAM_QUEUE_SIZES.getStringList(), "TEAM_QUEUE.SIZES");
        for (String entry : SettingsLocale.TEAM_QUEUE_KIT_SIZES.getStringList()) {
            if (entry.isBlank()) continue;
            String[] split = entry.split(":", 2);
            if (split.length != 2 || split[0].isBlank()) {
                warn(entry);
                continue;
            }
            if (split[0].equalsIgnoreCase(kit.getName())) {
                return parseSizes(List.of(split[1].split(",")), entry);
            }
        }
        return sizes;
    }

    public static boolean isAvailable(Kit kit, int size) {
        return size == 1 || getSizes(kit).contains(size);
    }

    public static boolean isTeamQueueable(Kit kit) {
        return kit != null && kit.is(KitRule.ALLOW_PARTY) && !kit.is(KitRule.HIDDEN);
    }

    private static List<Integer> parseSizes(List<String> values, String source) {
        List<Integer> sizes = new ArrayList<>();
        for (String value : values) {
            if (value.isBlank()) continue;
            try {
                int size = Integer.parseInt(value.trim());
                if (size < 2 || size > 64) throw new NumberFormatException();
                if (!sizes.contains(size)) sizes.add(size);
            } catch (NumberFormatException exception) {
                warn(source + "=" + value);
            }
        }
        return sizes;
    }

    private static void warn(String entry) {
        if (WARNED_ENTRIES.add(entry.toLowerCase(Locale.ROOT))) {
            ServerUtils.error("Invalid TEAM_QUEUE.KIT_SIZES entry: " + entry);
        }
    }
}
