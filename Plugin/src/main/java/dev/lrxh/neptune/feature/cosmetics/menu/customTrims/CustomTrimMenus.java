package dev.lrxh.neptune.feature.cosmetics.menu.customTrims;

import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MessagesLocale;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.profile.data.CustomTrim;
import org.bukkit.entity.Player;

public final class CustomTrimMenus {
    private CustomTrimMenus() {
    }

    public static void setTrim(Player player, Kit kit, CustomTrim trim) {
        if (kit == null) API.getProfile(player).getSettingData().setCustomTrim(trim);
        else API.getProfile(player).getGameData().get(kit).setCustomTrim(trim);
    }

    public static void sendSelected(Player player) {
        MessagesLocale.CUSTOM_TRIM_SELECTED.send(player);
    }

    public static String readable(String key) {
        String[] words = key.substring(key.indexOf(':') + 1).split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!result.isEmpty()) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }
}
