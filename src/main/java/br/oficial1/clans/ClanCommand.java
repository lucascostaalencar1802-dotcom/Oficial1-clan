
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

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
            plugin.getClanMenu().open(player);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "criar" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUse: /clan criar <nome> <tag>");
                    return true;
                }

                String name = args[1];
                String tag = args[2].toUpperCase();

                if (name.length() < 3 || name.length() > 16) {
                    player.sendMessage("§cO nome deve ter entre 3 e 16 caracteres.");
                    return true;
                }

                if (!tag.matches("[A-Z0-9]{2,6}")) {
                    player.sendMessage("§cA tag deve ter de 2 a 6 letras ou números.");
                    return true;
                }

                if (plugin.getClanManager().getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clan.");
                    return true;
                }

                boolean created = plugin.getClanManager().createClan(
                        name, tag, player.getUniqueId()
                );

                if (created) {
                    player.sendMessage("§aClan criado com sucesso!");
                } else {
                    player.sendMessage("§cNão foi possível criar o clan. Nome ou tag já utilizados?");
                }
            }

            case "convidar" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan convidar <jogador>");
                    return true;
                }

                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clan.");
                    return true;
                }

                ClanRole role = plugin.getMemberManager()
                        .getRole(player.getUniqueId());

                if (role == null || !role.canManageMembers()) {
                    player.sendMessage("§cApenas o líder e o sub-líder podem convidar jogadores.");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);

                if (target == null) {
                    player.sendMessage("§cEsse jogador precisa estar online.");
                    return true;
                }

                if (target.getUniqueId().equals(player.getUniqueId())) {
                    player.sendMessage("§cVocê não pode convidar a si mesmo.");
                    return true;
                }

                if (plugin.getClanManager()
                        .getClanByPlayer(target.getUniqueId()) != null) {
                    player.sendMessage("§cEsse jogador já pertence a um clan.");
                    return true;
                }

                plugin.getInviteManager().invite(
                        target.getUniqueId(),
                        clan.getId()
                );

                player.sendMessage("§aConvite enviado para §f" + target.getName() + "§a!");

                target.sendMessage("§6Você recebeu um convite para entrar no clan §e"
                        + clan.getName() + "§6!");
                target.sendMessage("§aUse §e/clan aceitar §apara entrar.");
                target.sendMessage("§cUse §e/clan recusar §cpara recusar.");
            }

            case "aceitar" -> {
                if (!plugin.getInviteManager().hasInvite(player.getUniqueId())) {
                    player.sendMessage("§cVocê não possui convites pendentes.");
                    return true;
                }

                if (plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clan.");
                    plugin.getInviteManager().removeInvite(player.getUniqueId());
                    return true;
                }

                Integer clanId = plugin.getInviteManager()
                        .getInvitedClan(player.getUniqueId());

                if (clanId == null) {
                    player.sendMessage("§cSeu convite expirou.");
                    return true;
                }

                boolean added = plugin.getMemberManager().addMember(
                        clanId,
                        player.getUniqueId(),
                        ClanRole.MEMBER
                );

                if (added) {
                    plugin.getInviteManager().removeInvite(player.getUniqueId());
                    player.sendMessage("§aVocê entrou no clan com sucesso!");
                } else {
                    player.sendMessage("§cNão foi possível entrar no clan. O convite pode ter expirado.");
                }
            }

            case "recusar" -> {
                if (!plugin.getInviteManager().hasInvite(player.getUniqueId())) {
                    player.sendMessage("§cVocê não possui convites pendentes.");
                    return true;
                }

                plugin.getInviteManager().removeInvite(player.getUniqueId());
                player.sendMessage("§cVocê recusou o convite.");
            }

            case "info" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clan.");
                    return true;
                }

                player.sendMessage("§6===== Informações do Clan =====");
                player.sendMessage("§eNome: §f" + clan.getName());
                player.sendMessage("§eTag: §f" + clan.getTag());
                player.sendMessage("§ePontos: §f" + clan.getPoints());
            }

            case "sair" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clan.");
                    return true;
                }

                if (clan.getLeader().equals(player.getUniqueId())) {
                    player.sendMessage("§cO líder não pode sair sem transferir a liderança.");
                    return true;
                }

                boolean removed = plugin.getMemberManager()
                        .removeMember(player.getUniqueId());

                player.sendMessage(removed
                        ? "§aVocê saiu do clan."
                        : "§cNão foi possível sair do clan.");
            }

            case "ranking" -> {
                player.sendMessage("§6===== Ranking de Clans =====");

                int position = 1;

                for (Clan clan : plugin.getRankingManager().getTopClans(10)) {
                    player.sendMessage("§e" + position++ + ". §f"
                            + clan.getName() + " §7- §b"
                            + clan.getPoints() + " pontos");
                }
            }

            default -> player.sendMessage(
                    "§cComandos: /clan, criar, convidar, aceitar, recusar, info, sair, ranking."
            );
        }

        return true;
    }
}
