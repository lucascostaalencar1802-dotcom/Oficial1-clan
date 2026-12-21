
package br.oficial1.clans;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public class ClanMenuListener implements Listener {

    private final Oficial1Clans plugin;

    public ClanMenuListener(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        if (!title.equals("§8Oficial1 Clans")) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof org.bukkit.entity.Player player)) {
            return;
        }

        Inventory top = event.getView().getTopInventory();

        if (event.getClickedInventory() != top) {
            return;
        }

        switch (event.getSlot()) {
            case 10 -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê ainda não pertence a um clan.");
                    return;
                }

                new ClanInfoMenu().open(player, clan);
            }

            case 11 -> player.sendMessage("§aMenu de membros em breve!");
            case 12 -> player.sendMessage("§6Banco do clan em breve!");
            case 13 -> player.sendMessage("§cGuerras em breve!");
            case 14 -> player.sendMessage("§bAlianças em breve!");
            case 15 -> {
                player.closeInventory();
                player.performCommand("clan ranking");
            }
            case 16 -> player.sendMessage("§dEstatísticas em breve!");
            case 22 -> player.sendMessage("§eConfigurações em breve!");
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().equals("§8Oficial1 Clans")) {
            event.setCancelled(true);
        }
    }
}
