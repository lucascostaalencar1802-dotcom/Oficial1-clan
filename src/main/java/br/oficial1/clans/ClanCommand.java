
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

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

        switch (args[0].toLowerCase(Locale.ROOT)) {

            case "ajuda" -> sendHelp(player);

            case "criar" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUse: /clan criar <nome> <tag>");
                    return true;
                }

                String name = args[1].trim();
                String tag = args[2].toUpperCase(Locale.ROOT);

                if (!name.matches("[a-zA-Z0-9_]{3,16}")) {
                    player.sendMessage("§cO nome deve ter de 3 a 16 caracteres.");
                    return true;
                }

                if (!tag.matches("[A-Z0-9]{2,6}")) {
                    player.sendMessage("§cA tag deve ter de 2 a 6 caracteres.");
                    return true;
                }

                if (plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clã.");
                    return true;
                }

                boolean created = plugin.getClanManager().createClan(
                        name, tag, player.getUniqueId()
                );

                player.sendMessage(created
                        ? "§aClã criado com sucesso! §7[" + tag + "]"
                        : "§cNão foi possível criar o clã.");
            }

            case "convidar" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan convidar <jogador>");
                    return true;
                }

                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clã.");
                    return true;
                }

                ClanRole role = plugin.getMemberManager()
                        .getRole(player.getUniqueId());

                if (role == null || !role.canManageMembers()) {
                    player.sendMessage("§cApenas líder e sub-líder podem convidar.");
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
                    player.sendMessage("§cEsse jogador já pertence a um clã.");
                    return true;
                }

                plugin.getInviteManager().invite(
                        target.getUniqueId(), clan.getId()
                );

                player.sendMessage("§aConvite enviado para " + target.getName() + "!");
                target.sendMessage("§6Você recebeu um convite para o clã §e"
                        + clan.getName() + "§6!");
                target.sendMessage("§aUse §e/clan aceitar §apara entrar.");
                target.sendMessage("§cUse §e/clan recusar §cpara recusar.");
            }

            case "aceitar" -> {
                if (!plugin.getInviteManager()
                        .hasInvite(player.getUniqueId())) {
                    player.sendMessage("§cVocê não possui convites pendentes.");
                    return true;
                }

                if (plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clã.");
                    plugin.getInviteManager().removeInvite(player.getUniqueId());
                    return true;
                }

                Integer clanId = plugin.getInviteManager()
                        .getInvitedClan(player.getUniqueId());

                if (clanId == null) {
                    plugin.getInviteManager().removeInvite(player.getUniqueId());
                    player.sendMessage("§cSeu convite expirou.");
                    return true;
                }

                boolean added = plugin.getMemberManager().addMember(
                        clanId, player.getUniqueId(), ClanRole.MEMBER
                );

                plugin.getInviteManager().removeInvite(player.getUniqueId());

                player.sendMessage(added
                        ? "§aVocê entrou no clã com sucesso!"
                        : "§cNão foi possível entrar. Verifique se o clã ainda existe.");
            }

            case "recusar" -> {
                if (!plugin.getInviteManager()
                        .hasInvite(player.getUniqueId())) {
                    player.sendMessage("§cVocê não possui convites pendentes.");
                    return true;
                }

                plugin.getInviteManager().removeInvite(player.getUniqueId());
                player.sendMessage("§cVocê recusou o convite.");
            }

            case "chat" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan chat <mensagem>");
                    return true;
                }

                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clã.");
                    return true;
                }

                String message = String.join(
                        " ",
                        java.util.Arrays.copyOfRange(args, 1, args.length)
                );

                plugin.getChatManager().sendClanMessage(
                        player, clan, message
                );
            }

            case "info" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clã.");
                    return true;
                }

                player.sendMessage("§6===== Informações do Clã =====");
                player.sendMessage("§eNome: §f" + clan.getName());
                player.sendMessage("§eTag: §f" + clan.getTag());
                player.sendMessage("§ePontos: §f" + clan.getPoints());
            }

            case "sair" -> {
                Clan clan = plugin.getClanManager()
                        .getClanByPlayer(player.getUniqueId());

                if (clan == null) {
                    player.sendMessage("§cVocê não pertence a nenhum clã.");
                    return true;
                }

                if (clan.getLeader().equals(player.getUniqueId())) {
                    player.sendMessage("§cO líder precisa transferir a liderança antes de sair.");
                    return true;
                }

                boolean removed = plugin.getMemberManager()
                        .removeMember(player.getUniqueId());

                player.sendMessage(removed
                        ? "§aVocê saiu do clã."
                        : "§cNão foi possível sair do clã.");
            }

            case "ranking" -> {
                player.sendMessage("§6===== Ranking de Clãs =====");

                int position = 1;

                for (Clan clan : plugin.getRankingManager().getTopClans(10)) {
                    player.sendMessage("§e" + position++ + ". §f"
                            + clan.getName() + " §7- §b"
                            + clan.getPoints() + " pontos");
                }
            }

            default -> sendHelp(player);
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6===== Oficial1 Clans =====");
        player.sendMessage("§e/clan §7- Abrir menu");
        player.sendMessage("§e/clan criar <nome> <tag> §7- Criar clã");
        player.sendMessage("§e/clan convidar <jogador> §7- Convidar");
        player.sendMessage("§e/clan aceitar §7- Aceitar convite");
        player.sendMessage("§e/clan recusar §7- Recusar convite");
        player.sendMessage("§e/clan chat <mensagem> §7- Chat do clã");
        player.sendMessage("§e/clan info §7- Ver informações");
        player.sendMessage("§e/clan sair §7- Sair do clã");
        player.sendMessage("§e/clan ranking §7- Ver ranking");
    }
}
