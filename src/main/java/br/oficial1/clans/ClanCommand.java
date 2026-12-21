
package br.oficial1.clans;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClanCommand implements CommandExecutor {

    private final Oficial1Clans plugin;

    private final Map<UUID, PendingDeletion> pendingDeletions =
            new ConcurrentHashMap<>();

    private static final long CONFIRMATION_TIME = 30_000L;

    private record PendingDeletion(int clanId, long expiresAt) {}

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
            sender.sendMessage("§cEste comando só pode ser usado por jogadores.");
            return true;
        }

        if (args.length == 0) {
            plugin.getClanMenu().open(player);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "ajuda" -> sendHelp(player);

            case "criar" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUse: /clan criar <nome> <tag>");
                    return true;
                }

                if (plugin.getClanManager().getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clan.");
                    return true;
                }

                boolean created = plugin.getClanManager().createClan(
                        args[1], args[2], player.getUniqueId()
                );

                player.sendMessage(created
                        ? "§aClan criado com sucesso!"
                        : "§cNão foi possível criar o clan. Confira o nome e a tag.");
            }

            case "convidar" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan convidar <jogador>");
                    return true;
                }

                Clan clan = getPlayerClan(player);
                if (clan == null) return true;

                ClanRole role = plugin.getMemberManager().getRole(player.getUniqueId());

                if (role == null || !role.canManageMembers()) {
                    player.sendMessage("§cVocê não tem permissão para convidar.");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);

                if (target == null) {
                    player.sendMessage("§cJogador não encontrado ou offline.");
                    return true;
                }

                if (plugin.getClanManager().getClanByPlayer(target.getUniqueId()) != null) {
                    player.sendMessage("§cEsse jogador já pertence a um clan.");
                    return true;
                }

                plugin.getInviteManager().invite(target.getUniqueId(), clan.getId());

                player.sendMessage("§aConvite enviado para §f" + target.getName() + "§a.");
                target.sendMessage("§aVocê recebeu um convite para o clan §f"
                        + clan.getName() + "§a. Use §f/clan aceitar§a.");
            }

            case "aceitar" -> {
                Integer clanId = plugin.getInviteManager().getInvitedClan(player.getUniqueId());

                if (clanId == null) {
                    player.sendMessage("§cVocê não tem convites pendentes.");
                    return true;
                }

                if (plugin.getClanManager().getClanByPlayer(player.getUniqueId()) != null) {
                    player.sendMessage("§cVocê já pertence a um clan.");
                    return true;
                }

                boolean added = plugin.getMemberManager().addMember(
                        clanId, player.getUniqueId(), ClanRole.MEMBER
                );

                if (added) {
                    plugin.getInviteManager().removeInvite(player.getUniqueId());
                    player.sendMessage("§aVocê entrou no clan!");
                } else {
                    player.sendMessage("§cNão foi possível entrar nesse clan.");
                }
            }

            case "recusar" -> {
                plugin.getInviteManager().removeInvite(player.getUniqueId());
                player.sendMessage("§eConvite recusado ou removido.");
            }

            case "expulsar" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan expulsar <jogador>");
                    return true;
                }

                Clan clan = getPlayerClan(player);
                if (clan == null) return true;

                ClanRole role = plugin.getMemberManager().getRole(player.getUniqueId());

                if (role == null || !role.canManageMembers()) {
                    player.sendMessage("§cVocê não tem permissão para expulsar membros.");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);

                if (target == null) {
                    player.sendMessage("§cJogador não encontrado ou offline.");
                    return true;
                }

                Clan targetClan = plugin.getClanManager().getClanByPlayer(target.getUniqueId());

                if (targetClan == null || targetClan.getId() != clan.getId()) {
                    player.sendMessage("§cEsse jogador não está no seu clan.");
                    return true;
                }

                ClanRole targetRole = plugin.getMemberManager().getRole(target.getUniqueId());

                if (targetRole == ClanRole.LEADER) {
                    player.sendMessage("§cVocê não pode expulsar o líder.");
                    return true;
                }

                if (role == ClanRole.SUBLEADER && targetRole != ClanRole.MEMBER) {
                    player.sendMessage("§cSub-líder só pode expulsar membros.");
                    return true;
                }

                plugin.getMemberManager().removeMember(target.getUniqueId());

                player.sendMessage("§aJogador removido do clan.");
                target.sendMessage("§cVocê foi removido do clan " + clan.getName() + ".");
            }

            case "promover" -> changeRole(player, args, true);

            case "rebaixar" -> changeRole(player, args, false);

            case "transferir" -> transferLeadership(player, args);

            case "deletar" -> requestClanDeletion(player);

            case "confirmar" -> confirmClanDeletion(player);

            case "chat" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUse: /clan chat <mensagem>");
                    return true;
                }

                Clan clan = getPlayerClan(player);
                if (clan == null) return true;

                String message = String.join(" ", args).substring(5).trim();

                if (message.isEmpty()) {
                    player.sendMessage("§cDigite uma mensagem.");
                    return true;
                }

                plugin.getChatManager().sendClanMessage(player, clan, message);
            }

            case "info" -> {
                Clan clan = getPlayerClan(player);
                if (clan == null) return true;

                player.sendMessage("§8§m--------------------");
                player.sendMessage("§6Clan: §f" + clan.getName());
                player.sendMessage("§6Tag: §f" + clan.getTag());
                player.sendMessage("§6Pontos: §f" + clan.getPoints());
                player.sendMessage("§8§m--------------------");
            }

            case "sair" -> {
                Clan clan = getPlayerClan(player);
                if (clan == null) return true;

                ClanRole role = plugin.getMemberManager().getRole(player.getUniqueId());

                if (role == ClanRole.LEADER) {
                    player.sendMessage("§cTransfira a liderança antes de sair.");
                    return true;
                }

                plugin.getMemberManager().removeMember(player.getUniqueId());
                player.sendMessage("§eVocê saiu do clan " + clan.getName() + ".");
            }

            case "ranking" -> {
                player.sendMessage("§6§lRANKING DE CLANS");

                int position = 1;

                for (Clan clan : plugin.getRankingManager().getTopClans(10)) {
                    player.sendMessage("§e" + position + "º §f"
                            + clan.getName() + " §7- §a"
                            + clan.getPoints() + " pontos");
                    position++;
                }
            }

            default -> sendHelp(player);
        }

        return true;
    }

    private void requestClanDeletion(Player player) {
        Clan clan = getPlayerClan(player);
        if (clan == null) return;

        if (!clan.getLeader().equals(player.getUniqueId())) {
            player.sendMessage("§cSomente o líder pode excluir o clan.");
            return;
        }

        long expiresAt = System.currentTimeMillis() + CONFIRMATION_TIME;

        pendingDeletions.put(
                player.getUniqueId(),
                new PendingDeletion(clan.getId(), expiresAt)
        );

        player.sendMessage("§c§lATENÇÃO!");
        player.sendMessage("§eVocê solicitou a exclusão do clan §f"
                + clan.getName() + "§e.");
        player.sendMessage("§cEssa ação não pode ser desfeita!");
        player.sendMessage("§eDigite §a/clan confirmar §eem até 30 segundos.");
    }

    private void confirmClanDeletion(Player player) {
        PendingDeletion pending = pendingDeletions.get(player.getUniqueId());

        if (pending == null) {
            player.sendMessage("§cVocê não tem nenhuma exclusão pendente.");
            return;
        }

        if (System.currentTimeMillis() > pending.expiresAt()) {
            pendingDeletions.remove(player.getUniqueId());
            player.sendMessage("§cO prazo de confirmação expirou.");
            return;
        }

        Clan clan = getPlayerClan(player);

        if (clan == null
                || clan.getId() != pending.clanId()
                || !clan.getLeader().equals(player.getUniqueId())) {
            pendingDeletions.remove(player.getUniqueId());
            player.sendMessage("§cVocê não pode confirmar essa exclusão.");
            return;
        }

        pendingDeletions.remove(player.getUniqueId());

        boolean deleted = plugin.getClanManager().deleteClan(
                clan.getId(),
                player.getUniqueId()
        );

        if (deleted) {
            player.sendMessage("§aO clan §f" + clan.getName()
                    + " §afoi excluído permanentemente.");
        } else {
            player.sendMessage("§cNão foi possível excluir o clan.");
        }
    }

    private void transferLeadership(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUse: /clan transferir <jogador>");
            return;
        }

        Clan clan = getPlayerClan(player);
        if (clan == null) return;

        if (!clan.getLeader().equals(player.getUniqueId())) {
            player.sendMessage("§cSomente o líder pode transferir a liderança.");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            player.sendMessage("§cJogador não encontrado ou offline.");
            return;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage("§cVocê já é o líder.");
            return;
        }

        Clan targetClan = plugin.getClanManager().getClanByPlayer(target.getUniqueId());

        if (targetClan == null || targetClan.getId() != clan.getId()) {
            player.sendMessage("§cEsse jogador não pertence ao seu clan.");
            return;
        }

        boolean transferred = plugin.getClanManager().transferLeadership(
                player.getUniqueId(), target.getUniqueId()
        );

        if (!transferred) {
            player.sendMessage("§cNão foi possível transferir a liderança.");
            return;
        }

        player.sendMessage("§aVocê transferiu a liderança para §f"
                + target.getName() + "§a.");
        target.sendMessage("§aVocê agora é o líder do clan §f"
                + clan.getName() + "§a!");
    }

    private void changeRole(Player player, String[] args, boolean promote) {
        if (args.length < 2) {
            player.sendMessage(promote
                    ? "§cUse: /clan promover <jogador>"
                    : "§cUse: /clan rebaixar <jogador>");
            return;
        }

        Clan clan = getPlayerClan(player);
        if (clan == null) return;

        ClanRole role = plugin.getMemberManager().getRole(player.getUniqueId());

        if (role != ClanRole.LEADER) {
            player.sendMessage("§cSomente o líder pode alterar cargos.");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            player.sendMessage("§cJogador não encontrado ou offline.");
            return;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage("§cVocê não pode alterar seu próprio cargo.");
            return;
        }

        Clan targetClan = plugin.getClanManager().getClanByPlayer(target.getUniqueId());

        if (targetClan == null || targetClan.getId() != clan.getId()) {
            player.sendMessage("§cEsse jogador não pertence ao seu clan.");
            return;
        }

        ClanRole targetRole = plugin.getMemberManager().getRole(target.getUniqueId());

        if (targetRole == null || targetRole == ClanRole.LEADER) {
            player.sendMessage("§cNão é possível alterar o cargo desse jogador.");
            return;
        }

        ClanRole newRole;

        if (promote) {
            if (targetRole != ClanRole.MEMBER) {
                player.sendMessage("§cEsse jogador já é sub-líder.");
                return;
            }
            newRole = ClanRole.SUBLEADER;
        } else {
            if (targetRole != ClanRole.SUBLEADER) {
                player.sendMessage("§cEsse jogador não é sub-líder.");
                return;
            }
            newRole = ClanRole.MEMBER;
        }

        boolean updated = plugin.getMemberManager().setRole(
                target.getUniqueId(), newRole
        );

        if (!updated) {
            player.sendMessage("§cNão foi possível alterar o cargo.");
            return;
        }

        player.sendMessage("§aCargo de " + target.getName()
                + " alterado para " + newRole.getDisplayName() + ".");
        target.sendMessage("§eSeu cargo no clan foi alterado para "
                + newRole.getDisplayName() + ".");
    }

    private Clan getPlayerClan(Player player) {
        Clan clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            player.sendMessage("§cVocê não pertence a nenhum clan.");
        }

        return clan;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6§lOFICIAL1 CLANS");
        player.sendMessage("§e/clan §7- Abrir menu");
        player.sendMessage("§e/clan criar <nome> <tag>");
        player.sendMessage("§e/clan convidar <jogador>");
        player.sendMessage("§e/clan aceitar");
        player.sendMessage("§e/clan recusar");
        player.sendMessage("§e/clan expulsar <jogador>");
        player.sendMessage("§e/clan promover <jogador>");
        player.sendMessage("§e/clan rebaixar <jogador>");
        player.sendMessage("§e/clan transferir <jogador>");
        player.sendMessage("§e/clan deletar");
        player.sendMessage("§e/clan confirmar");
        player.sendMessage("§e/clan chat <mensagem>");
        player.sendMessage("§e/clan info");
        player.sendMessage("§e/clan sair");
        player.sendMessage("§e/clan ranking");
    }
}
