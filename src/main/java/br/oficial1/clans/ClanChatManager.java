
package br.oficial1.clans;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ClanChatManager {

    private final Oficial1Clans plugin;
    private boolean globalClanChat = false;

    public ClanChatManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public void setGlobalClanChat(boolean enabled) {
        this.globalClanChat = enabled;
    }

    public boolean isGlobalClanChat() {
        return globalClanChat;
    }

    public void sendClanMessage(Player sender, Clan clan, String message) {
        if (sender == null || clan == null || message == null
                || message.isBlank()) {
            return;
        }

        Component formatted = Component.text(
                "[" + clan.getTag() + "] ",
                NamedTextColor.GOLD
        ).append(Component.text(
                sender.getName() + ": ",
                NamedTextColor.YELLOW
        )).append(Component.text(
                message,
                NamedTextColor.WHITE
        ));

        for (Player online : Bukkit.getOnlinePlayers()) {
            Clan onlineClan = plugin.getClanManager()
                    .getClanByPlayer(online.getUniqueId());

            if (onlineClan != null
                    && onlineClan.getId() == clan.getId()) {
                online.sendMessage(formatted);
            }
        }
    }

    public void sendGlobalClanMessage(
            Player sender,
            Clan clan,
            String message
    ) {
        if (!globalClanChat || sender == null || clan == null
                || message == null || message.isBlank()) {
            return;
        }

        Component formatted = Component.text(
                "[CLÃ] [" + clan.getTag() + "] "
                        + sender.getName() + ": ",
                NamedTextColor.GOLD
        ).append(Component.text(
                message,
                NamedTextColor.WHITE
        ));

        Bukkit.broadcast(formatted);
    }
}
