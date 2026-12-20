
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class ClanMemberManager {

    private final Oficial1Clans plugin;

    public ClanMemberManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean addMember(int clanId, UUID player, ClanRole role) {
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
            plugin.getLogger().warning("Erro ao adicionar integrante: " + e.getMessage());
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
            plugin.getLogger().warning("Erro ao remover integrante: " + e.getMessage());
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
            plugin.getLogger().warning("Erro ao consultar cargo: " + e.getMessage());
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
            plugin.getLogger().warning("Erro ao verificar integrante: " + e.getMessage());
            return false;
        }
    }
}
