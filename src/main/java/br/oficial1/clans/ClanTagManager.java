
package br.oficial1.clans;

import org.bukkit.ChatColor;

import java.util.Locale;

public class ClanTagManager {

    public String colorize(String colorName, String tag) {
        ChatColor color = getColor(colorName);

        return color + "[" + tag + "]" + ChatColor.RESET;
    }

    public ChatColor getColor(String colorName) {
        try {
            return ChatColor.valueOf(
                colorName.toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            return ChatColor.WHITE;
        }
    }

    public boolean isValidColor(String colorName) {
        if (colorName == null) {
            return false;
        }

        try {
            ChatColor.valueOf(colorName.toUpperCase(Locale.ROOT));
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
