
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class Oficial1Clans extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Oficial1 Clans ativado!");
        getLogger().info("Sistema de clans PT-BR carregado!");
        getCommand("clan").setExecutor(this);
    }

    @Override
    public void onDisable() {
        getLogger().info("Oficial1 Clans desativado!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando só pode ser usado no jogo.");
            return true;
        }

        if (args.length == 0) {
            abrirMenu(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "criar" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan criar <nome>");
                    return true;
                }
                player.sendMessage("§aSistema de criação de clãs em desenvolvimento!");
            }
            case "guia" -> abrirMenu(player);
            default -> player.sendMessage("§cComando desconhecido. Use /clan");
        }

        return true;
    }

    private void abrirMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27,
                "§5Oficial1 Clans");

        adicionarItem(inv, Material.IRON_SWORD,
                "§c⚔ Guerras", "§7Sistema de guerras");

        adicionarItem(inv, Material.PLAYER_HEAD,
                "§e♛ Meu Clã", "§7Gerenciar seu clã");

        adicionarItem(inv, Material.GOLD_INGOT,
                "§6Banco do Clã", "§7Dinheiro coletivo");

        adicionarItem(inv, Material.EMERALD,
                "§aAlianças", "§7Alianças entre clãs");

        adicionarItem(inv, Material.GOLDEN_HELMET,
                "§bRanking", "§7Ranking de clãs");

        adicionarItem(inv, Material.NAME_TAG,
                "§dPersonalizar Tag", "§7Mudar nome e cor da tag");

        player.openInventory(inv);
    }

    private void adicionarItem(Inventory inv, Material material,
                               String nome, String descricao) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(nome);
        meta.setLore(Arrays.asList(descricao));

        item.setItemMeta(meta);
        inv.addItem(item);
    }
}
