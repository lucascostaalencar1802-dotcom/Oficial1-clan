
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

public class ClanMembersMenu {

    private final Oficial1Clans plugin;

    public ClanMembersMenu(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Clan clan) {
        Inventory menu = Bukkit.createInventory(
                null, 54, "§8Membros: " + clan.getName()
        );

        List<ClanMemberInfo> members =
                plugin.getMemberManager().getMembers(clan.getId());

        int slot = 0;

        for (ClanMemberInfo member : members) {
            if (slot >= 45) break;

            OfflinePlayer offlinePlayer =
                    Bukkit.getOfflinePlayer(member.getUuid());

            String name = offlinePlayer.getName();

            if (name == null) {
                name = member.getUuid().toString().substring(0, 8);
            }

            Material material = member.getRole() == ClanRole.LEADER
                    ? Material.GOLDEN_HELMET
                    : member.getRole() == ClanRole.SUBLEADER
                    ? Material.IRON_HELMET
                    : Material.PLAYER_HEAD;

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName("§e" + name);

                List<String> lore = new ArrayList<>();
                lore.add("§7Cargo: §f" + member.getRole().getDisplayName());
                lore.add("§7Abates: §a" + member.getKills());
                lore.add("§7Mortes: §c" + member.getDeaths());
                lore.add("");
                lore.add("§8Jogador do clan " + clan.getName());

                meta.setLore(lore);
                item.setItemMeta(meta);
            }

            menu.setItem(slot++, item);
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
}
