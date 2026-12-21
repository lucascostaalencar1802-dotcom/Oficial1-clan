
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
        Inventory menu = Bukkit.createInventory(
                null,
                27,
                "§8Oficial1 Clans"
        );

        addItem(menu, 10, Material.WHITE_BANNER,
                "§bMeu Clan",
                "§7Veja as informações do seu clan.");

        addItem(menu, 11, Material.PLAYER_HEAD,
                "§aMembros",
                "§7Veja os membros do seu clan.");

        addItem(menu, 12, Material.GOLD_INGOT,
                "§6Banco do Clan",
                "§7Veja o saldo total dos membros.");

        addItem(menu, 13, Material.IRON_SWORD,
                "§cGuerras",
                "§7Sistema de guerras entre clans.");

        addItem(menu, 14, Material.SHIELD,
                "§bAlianças",
                "§7Veja as alianças do seu clan.");

        addItem(menu, 15, Material.GOLD_BLOCK,
                "§eRanking",
                "§7Veja os melhores clans.");

        addItem(menu, 16, Material.BOOK,
                "§dEstatísticas",
                "§7Veja as estatísticas do clan.");

        addItem(menu, 22, Material.COMPARATOR,
                "§eConfigurações",
                "§7Configurações do seu clan.");

        player.openInventory(menu);
    }

    private void addItem(
            Inventory inventory,
            int slot,
            Material material,
            String name,
            String... lore
    ) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }

        inventory.setItem(slot, item);
    }
}
