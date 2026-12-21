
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

    public ClanRole getRole(UUID player) {
        String sql = "SELECT role FROM clan_members WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return ClanRole.valueOf(result.getString("role"));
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
                    UUID uuid = UUID.fromString(
                            result.getString("player_uuid")
                    );

                    ClanRole role = ClanRole.valueOf(
                            result.getString("role")
                    );

                    int kills = result.getInt("kills");
                    int deaths = result.getInt("deaths");

                    members.add(
                            new ClanMemberInfo(uuid, role, kills, deaths)
                    );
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
