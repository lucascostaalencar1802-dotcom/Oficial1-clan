Java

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
                if (args.length >= 2 && args[1].equalsIgnoreCase("guerra")) {
                    acceptClanWar(player);
                    return true;
                }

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
            case "guerra" -> declareClanWar(player, args);

            case "encerrar" -> {
                if (args.length >= 2 && args[1].equalsIgnoreCase("guerra")) {
                    endClanWar(player);
                } else {
                    player.sendMessage("§cUse: /clan encerrar guerra");
                }
            }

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

    private boolean isClanLeader(Player player, Clan clan) {
        if (clan == null) return false;

        if (!clan.getLeader().equals(player.getUniqueId())) {
            player.sendMessage("§cSomente o líder do clan pode fazer isso.");
            return false;
        }

        return true;
    }

    private void declareClanWar(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUse: /clan guerra <tag>");
            return;
        }

        Clan clan = getPlayerClan(player);
        if (clan == null || !isClanLeader(player, clan)) return;

        Clan opponent = plugin.getClanManager().getClanByTag(args[1]);

        if (opponent == null) {
            player.sendMessage("§cNenhum clan encontrado com essa tag.");
            return;
        }

        if (opponent.getId() == clan.getId()) {
            player.sendMessage("§cVocê não pode declarar guerra ao próprio clan.");
            return;
        }

        if (plugin.getAllianceManager().isAllied(clan.getId(), opponent.getId())) {
            player.sendMessage("§cVocê não pode declarar guerra a um clan aliado.");
            return;
        }

        if (plugin.getWarManager().hasOpenWar(clan.getId())
                || plugin.getWarManager().hasOpenWar(opponent.getId())) {
            player.sendMessage("§cUm dos clans já participa de uma guerra pendente ou ativa.");
            return;
        }

        boolean declared = plugin.getWarManager().declareWar(
                clan.getId(), opponent.getId()
        );

        if (!declared) {
            player.sendMessage("§cNão foi possível declarar a guerra.");
            return;
        }

        player.sendMessage("§aVocê declarou guerra ao clan §f"
                + opponent.getName() + "§a!");

        for (Player member : Bukkit.getOnlinePlayers()) {
            Clan memberClan = plugin.getClanManager()
                    .getClanByPlayer(member.getUniqueId());

            if (memberClan != null && memberClan.getId() == opponent.getId()) {
                member.sendMessage("§c§lGUERRA!");
                member.sendMessage("§eO clan §f" + clan.getName()
                        + " §edeclarou guerra ao seu clan!");
                member.sendMessage("§eO líder pode aceitar com §f/clan aceitar guerra");
            }
        }
    }

    private void acceptClanWar(Player player) {
        Clan clan = getPlayerClan(player);
        if (clan == null || !isClanLeader(player, clan)) return;

        int warId = plugin.getWarManager()
                .getPendingWarIdForClan(clan.getId());

        if (warId == -1) {
            player.sendMessage("§cSeu clan não tem guerras pendentes para aceitar.");
            return;
        }

        int opponentId = plugin.getWarManager()
                .getWarOpponent(warId, clan.getId());

        if (opponentId == -1) {
            player.sendMessage("§cNão foi possível encontrar o clan desafiante.");
            return;
        }

        boolean accepted = plugin.getWarManager()
                .acceptWar(warId, clan.getId());

        if (!accepted) {
            player.sendMessage("§cNão foi possível aceitar essa guerra.");
            return;
        }

        player.sendMessage("§c§lGUERRA ACEITA!");
        player.sendMessage("§eSeu clan agora está em guerra!");

        notifyClan(opponentId,
                "§cO clan §f" + clan.getName() + " §eaceitou a guerra!");

        notifyClan(clan.getId(), "§aA guerra foi iniciada!");
    }

    private void endClanWar(Player player) {
        Clan clan = getPlayerClan(player);
        if (clan == null || !isClanLeader(player, clan)) return;

        int warId = plugin.getWarManager()
                .getActiveWarIdForClan(clan.getId());

        if (warId == -1) {
            player.sendMessage("§cSeu clan não possui guerra ativa.");
            return;
        }

        int opponentId = plugin.getWarManager()
                .getWarOpponent(warId, clan.getId());

        if (opponentId == -1) {
            player.sendMessage("§cNão foi possível encontrar o adversário.");
            return;
        }

        boolean ended = plugin.getWarManager()
                .endWar(warId, clan.getId());

        if (!ended) {
            player.sendMessage("§cNão foi possível encerrar a guerra.");
            return;
        }

        player.sendMessage("§aGuerra encerrada!");

        notifyClan(opponentId,
                "§eA guerra contra o clan §f" + clan.getName()
                        + " §efoi encerrada.");

        notifyClan(clan.getId(), "§aA guerra foi encerrada.");
    }

    private void notifyClan(int clanId, String message) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            Clan onlineClan = plugin.getClanManager()
                    .getClanByPlayer(online.getUniqueId());

            if (onlineClan != null && onlineClan.getId() == clanId) {
                online.sendMessage(message);
            }
        }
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

        ClanRole newRole = promote ? ClanRole.SUBLEADER : ClanRole.MEMBER;

        if (promote && targetRole == ClanRole.SUBLEADER) {
            player.sendMessage("§cEsse jogador já é sub-líder.");
            return;
        }
ClanRole newRole = promote ? ClanRole.SUBLEADER : ClanRole.MEMBER;

        if (promote && targetRole == ClanRole.SUBLEADER) {
            player.sendMessage("§cEsse jogador já é sub-líder.");
            return;
        }

        if (!promote && targetRole == ClanRole.MEMBER) {
            player.sendMessage("§cEsse jogador já é membro.");
            return;
        }

        boolean changed = plugin.getMemberManager()
                .setRole(target.getUniqueId(), newRole);

        if (!changed) {
            player.sendMessage("§cNão foi possível alterar o cargo.");
            return;
        }

        player.sendMessage(promote
                ? "§aJogador promovido a sub-líder."
                : "§eJogador rebaixado a membro.");

        target.sendMessage(promote
                ? "§aVocê foi promovido a sub-líder do clan " + clan.getName() + "!"
                : "§eVocê foi rebaixado a membro do clan " + clan.getName() + ".");
    }

    private Clan getPlayerClan(Player player) {
        Clan clan = plugin.getClanManager()
                .getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            player.sendMessage("§cVocê não pertence a um clan.");
        }

        return clan;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6§lCOMANDOS DE CLAN");
        player.sendMessage("§e/clan §7- Abrir menu");
        player.sendMessage("§e/clan criar <nome> <tag> §7- Criar clan");
        player.sendMessage("§e/clan convidar <jogador> §7- Convidar");
        player.sendMessage("§e/clan aceitar §7- Aceitar convite");
        player.sendMessage("§e/clan recusar §7- Recusar convite");
        player.sendMessage("§e/clan expulsar <jogador> §7- Expulsar");
        player.sendMessage("§e/clan promover <jogador> §7- Promover");
        player.sendMessage("§e/clan rebaixar <jogador> §7- Rebaixar");
        player.sendMessage("§e/clan transferir <jogador> §7- Transferir liderança");
        player.sendMessage("§e/clan deletar §7- Solicitar exclusão");
        player.sendMessage("§e/clan confirmar §7- Confirmar exclusão");
        player.sendMessage("§e/clan guerra <tag> §7- Declarar guerra");
        player.sendMessage("§e/clan aceitar guerra §7- Aceitar guerra");
        player.sendMessage("§e/clan encerrar guerra §7- Encerrar guerra");
        player.sendMessage("§e/clan chat <mensagem> §7- Chat do clan");
        player.sendMessage("§e/clan info §7- Informações do clan");
        player.sendMessage("§e/clan sair §7- Sair do clan");
        player.sendMessage("§e/clan ranking §7- Ranking");
    }
}
