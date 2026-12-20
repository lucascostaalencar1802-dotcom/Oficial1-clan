
package br.oficial1.clans;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ClanCommand implements CommandExecutor {

    private final Oficial1Clans plugin;

    public ClanCommand(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando só pode ser usado por jogadores.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§5§lOficial1 Clans");
            player.sendMessage("§d/clan criar <nome> <tag>");
            player.sendMessage("§d/clan info");
            player.sendMessage("§d/clan sair");
            player.sendMessage("§d/clan ranking");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "criar" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUse: /clan criar <nome> <tag>");
                    return true;
                }

                if (plugin.getMemberManager().isMember(player.getUniqueId())) {
                    player.sendMessage("§cVocê já pertence a um clã!");
                    return true;
                }

                String name = args[1];
                String tag = args[2].toUpperCase();

                if (name.length() < 3 || name.length() > 16) {
                    player.sendMessage("§cO nome deve ter entre 3 e 16 caracteres.");
                    return true;
                }

                if (tag.length() < 2 || tag.length() > 6) {
                    player.sendMessage("§cA tag deve ter entre 2 e 6 caracteres.");
                    return true;
                }

                if (!tag.matches("[A-Z0-9]+")) {
                    player.sendMessage("§cUse apenas letras e números na tag.");
                    return true;
                }

                if (plugin.getClanManager().createClan(
                        name, tag, player.getUniqueId())) {
                    player.sendMessage("§aClã criado com sucesso!");
                } else {
                    player.sendMessage("§cNome ou tag já utilizados, ou erro no banco.");
                }
            }

            case "info" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a um clã.");
                    return true;
                }

                player.sendMessage("§5§lInformações do Clã");
                player.sendMessage("§dNome: §f" + clan.getName());
                player.sendMessage("§dTag: §f" + clan.getTag());
                player.sendMessage("§dPontos: §f" + clan.getPoints());
            }

            case "sair" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a um clã.");
                    return true;
                }

                if (clan.getLeader().equals(player.getUniqueId())) {
                    player.sendMessage("§cO líder não pode sair sem transferir a liderança.");
                    return true;
                }

                if (plugin.getMemberManager().removeMember(player.getUniqueId())) {
                    player.sendMessage("§aVocê saiu do clã.");
                } else {
                    player.sendMessage("§cNão foi possível sair do clã.");
                }
            }

            case "ranking" -> {
                List<Clan> top = plugin.getRankingManager().getTopClans(10);

                player.sendMessage("§5§lRanking de Clãs");

                if (top.isEmpty()) {
                    player.sendMessage("§7Ainda não existem clãs no ranking.");
                    return true;
                }

                int position = 1;

                for (Clan clan : top) {
                    player.sendMessage(
                        "§d#" + position++ + " §f" +
                        clan.getName() + " §7[" + clan.getTag() +
                        "] §e" + clan.getPoints() + " pontos"
                    );
                }
            }

            default -> player.sendMessage("§cComando desconhecido. Use /clan");
        }

        return true;
    }
}
