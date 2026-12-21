
package br.oficial1.clans;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class ClanMenuListener implements Listener {

    private final Oficial1Clans plugin;

    public ClanMenuListener(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    private boolean isClanMenu(String title) {
        return title.equals("§8Oficial1 Clans")
                || title.equals("§8Informações do Clan")
                || title.startsWith("§8Membros: ");
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        if (!isClanMenu(title)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory()
                != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getSlot();

        if (title.equals("§8Oficial1 Clans")) {
            handleMainMenu(player, slot);
            return;
        }

        if (title.equals("§8Informações do Clan")) {
            if (slot == 22) {
                plugin.getClanMenu().open(player);
            }
            return;
        }

        if (title.startsWith("§8Membros: ") && slot == 49) {
            plugin.getClanMenu().open(player);
        }
    }

    private void handleMainMenu(Player player, int slot) {
        switch (slot) {

            case 10 -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage(
                            "§cVocê ainda não pertence a um clã."
                    );
                    return;
                }

                new ClanInfoMenu().open(player, clan);
            }

            case 11 -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage(
                            "§cVocê ainda não pertence a um clã."
                    );
                    return;
                }

                new ClanMembersMenu(plugin).open(player, clan);
            }

            case 12 -> player.sendMessage(
                    "§6Banco do clã em desenvolvimento!"
            );

            case 13 -> player.sendMessage(
                    "§cGuerras em desenvolvimento!"
            );

            case 14 -> player.sendMessage(
                    "§bAlianças em desenvolvimento!"
            );

            case 15 -> {
                player.closeInventory();
                player.performCommand("clan ranking");
            }

            case 16 -> player.sendMessage(
                    "§dEstatísticas em desenvolvimento!"
            );

            case 22 -> player.sendMessage(
                    "§eConfigurações em desenvolvimento!"
            );
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isClanMenu(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }
}
