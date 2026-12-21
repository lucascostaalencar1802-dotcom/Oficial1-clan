
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ClanMenu {

    public void open(Player player) {
        Inventory menu = Bukkit.createInventory(null, 27, "§8Oficial1 Clans");

        addItem(menu, Material.WHITE_BANNER, "§eMeu Clan",
                "§7Veja as informações do seu clan.");

        addItem(menu, Material.PLAYER_HEAD, "§aMembros",
                "§7Veja os membros do seu clan.");

        addItem(menu, Material.GOLD_INGOT, "§6Banco do Clan",
                "§7Veja o saldo somado dos membros.");

        addItem(menu, Material.IRON_SWORD, "§cGuerras",
                "§7Sistema de guerras entre clans.");

        addItem(menu, Material.SHIELD, "§bAlianças",
                "§7Veja as alianças do seu clan.");

        addItem(menu, Material.GOLD_BLOCK, "§6Ranking",
                "§7Veja os melhores clans.");

        addItem(menu, Material.BOOK, "§dEstatísticas",
                "§7Veja as estatísticas do clan.");

        addItem(menu, Material.COMPARATOR, "§eConfigurações",
                "§7Configure seu clan.");

        player.openInventory(menu);
    }

    private void addItem(Inventory menu, Material material,
                         String name, String description) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(description));
            item.setItemMeta(meta);
        }

        menu.addItem(item);
    }
}
