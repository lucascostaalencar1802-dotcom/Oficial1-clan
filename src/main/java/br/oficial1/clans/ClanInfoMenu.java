
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ClanInfoMenu {

    public void open(Player player, Clan clan) {
        Inventory menu = Bukkit.createInventory(null, 27, "§8Informações do Clan");

        addItem(menu, 11, Material.NAME_TAG, "§eNome",
                "§7" + clan.getName());

        addItem(menu, 13, Material.WHITE_BANNER, "§bTag",
                "§7" + clan.getTag());

        addItem(menu, 15, Material.GOLD_INGOT, "§6Pontos",
                "§7" + clan.getPoints());

        addItem(menu, 22, Material.ARROW, "§cVoltar",
                "§7Voltar ao menu principal.");

        player.openInventory(menu);
    }

    private void addItem(Inventory menu, int slot, Material material,
                         String name, String description) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(description));
            item.setItemMeta(meta);
        }

        menu.setItem(slot, item);
    }
}
