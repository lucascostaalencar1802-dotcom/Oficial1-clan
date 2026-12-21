
package br.oficial1.clans;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public class ClanMenuListener implements Listener {

    private static final String MENU_TITLE = "§8Oficial1 Clans";

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(MENU_TITLE)) {
            return;
        }

        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getSlot();

        switch (slot) {
            case 10 -> event.getWhoClicked().sendMessage("§eMenu: Meu Clan");
            case 11 -> event.getWhoClicked().sendMessage("§aMenu: Membros");
            case 12 -> event.getWhoClicked().sendMessage("§6Menu: Banco do Clan");
            case 13 -> event.getWhoClicked().sendMessage("§cMenu: Guerras");
            case 14 -> event.getWhoClicked().sendMessage("§bMenu: Alianças");
            case 15 -> event.getWhoClicked().sendMessage("§6Menu: Ranking");
            case 16 -> event.getWhoClicked().sendMessage("§dMenu: Estatísticas");
            case 22 -> event.getWhoClicked().sendMessage("§eMenu: Configurações");
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().equals(MENU_TITLE)) {
            event.setCancelled(true);
        }
    }
}
