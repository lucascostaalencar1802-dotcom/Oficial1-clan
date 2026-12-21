
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClanMemberManager {

    private final Oficial1Clans plugin;

    public ClanMemberManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean addMember(int clanId, UUID player, ClanRole role) {
        if (clanId <= 0 || player == null || role == null) {
            return false;
        }

        if (isMember(player)) {
            return false;
        }

        String sql = """
            INSERT INTO clan_members
            (player_uuid, clan_id, role)
            VALUES (?, ?, ?)
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());
            statement.setInt(2, clanId);
            statement.setString(3, role.name());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao adicionar integrante: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean removeMember(UUID player) {
        if (player == null) {
            return false;
        }

        String sql = "DELETE FROM clan_members WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao remover integrante: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean setRole(UUID player, ClanRole role) {
        if (player == null || role == null) {
            return false;
        }

        if (role == ClanRole.LEADER) {
            return false;
        }

        String sql = """
            UPDATE clan_members
            SET role = ?
            WHERE player_uuid = ?
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, role.name());
            statement.setString(2, player.toString());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao alterar cargo: " + e.getMessage()
            );
            return false;
        }
    }

    public ClanRole getRole(UUID player) {
        if (player == null) {
            return null;
        }

        String sql = "SELECT role FROM clan_members WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    try {
                        return ClanRole.valueOf(result.getString("role"));
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning(
                                "Cargo inválido encontrado no banco."
                        );
                    }
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao consultar cargo: " + e.getMessage()
            );
        }

        return null;
    }

    public boolean isMember(UUID player) {
        if (player == null) {
            return false;
        }

        String sql = "SELECT 1 FROM clan_members WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao verificar integrante: " + e.getMessage()
            );
            return false;
        }
    }

    public List<ClanMemberInfo> getMembers(int clanId) {
        List<ClanMemberInfo> members = new ArrayList<>();

        if (clanId <= 0) {
            return members;
        }

        String sql = """
            SELECT player_uuid, role, kills, deaths
            FROM clan_members
            WHERE clan_id = ?
            ORDER BY
                CASE role
                    WHEN 'LEADER' THEN 1
                    WHEN 'SUBLEADER' THEN 2
                    ELSE 3
                END,
                kills DESC
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    try {
                        UUID uuid = UUID.fromString(
                                result.getString("player_uuid")
                        );

                        ClanRole role = ClanRole.valueOf(
                                result.getString("role")
                        );

                        members.add(new ClanMemberInfo(
                                uuid,
                                role,
                                result.getInt("kills"),
                                result.getInt("deaths")
                        ));

                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning(
                                "Registro de integrante inválido no banco."
                        );
                    }
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao listar membros: " + e.getMessage()
            );
        }

        return members;
    }
}
