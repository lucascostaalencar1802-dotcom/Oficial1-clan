
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClanMembersMenu {

    public void open(Player player, Clan clan) {
        Inventory menu = Bukkit.createInventory(
                null, 54, "§8Membros: " + clan.getName()
        );

        List<UUID> members = getMembers(clan);

        for (int i = 0; i < members.size() && i < 45; i++) {
            UUID uuid = members.get(i);
            OfflinePlayer member = Bukkit.getOfflinePlayer(uuid);

            String name = member.getName() != null
                    ? member.getName() : uuid.toString().substring(0, 8);

            ItemStack item = new ItemStack(Material.PLAYER_HEAD);
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName("§e" + name);

                List<String> lore = new ArrayList<>();
                lore.add("§7Membro do clan " + clan.getName());
                lore.add("§8ID: " + uuid.toString().substring(0, 8));

                meta.setLore(lore);
                item.setItemMeta(meta);
            }

            menu.setItem(i, item);
        }

        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();

        if (backMeta != null) {
            backMeta.setDisplayName("§cVoltar");
            back.setItemMeta(backMeta);
        }

        menu.setItem(49, back);

        player.openInventory(menu);
    }

    private List<UUID> getMembers(Clan clan) {
        // A lista será carregada pelo banco de dados
        // na próxima integração do sistema de membros.
        List<UUID> members = new ArrayList<>();
        members.add(clan.getLeader());
        return members;
    }
}
