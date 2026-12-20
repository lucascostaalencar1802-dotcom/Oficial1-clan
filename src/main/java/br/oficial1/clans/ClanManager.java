
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class ClanManager {

    private final Oficial1Clans plugin;

    public ClanManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean createClan(String name, String tag, UUID leader) {
        String insertClan = """
            INSERT INTO clans
            (name, tag, tag_color, leader_uuid)
            VALUES (?, ?, 'WHITE', ?)
        """;

        String insertLeader = """
            INSERT INTO clan_members
            (player_uuid, clan_id, role)
            VALUES (?, ?, 'LEADER')
        """;

        try (Connection connection = plugin.getDatabase().getConnection()) {
            connection.setAutoCommit(false);

            try {
                int clanId;

                try (PreparedStatement statement =
                         connection.prepareStatement(
                             insertClan,
                             PreparedStatement.RETURN_GENERATED_KEYS
                         )) {

                    statement.setString(1, name);
                    statement.setString(2, tag);
                    statement.setString(3, leader.toString());

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID do clã não encontrado.");
                        }

                        clanId = keys.getInt(1);
                    }
                }

                try (PreparedStatement statement =
                         connection.prepareStatement(insertLeader)) {

                    statement.setString(1, leader.toString());
                    statement.setInt(2, clanId);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                "Erro ao criar clã: " + e.getMessage()
            );
            return false;
        }
    }

    public Clan getClanByPlayer(UUID player) {
        String sql = """
            SELECT c.*
            FROM clans c
            JOIN clan_members m ON c.id = m.clan_id
            WHERE m.player_uuid = ?
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapClan(result);
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao consultar clã: " + e.getMessage());
        }

        return null;
    }

    public Clan getClanByTag(String tag) {
        String sql = "SELECT * FROM clans WHERE tag = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tag);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapClan(result);
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao buscar tag: " + e.getMessage());
        }

        return null;
    }

    private Clan mapClan(ResultSet result) throws SQLException {
        return new Clan(
            result.getInt("id"),
            result.getString("name"),
            result.getString("tag"),
            result.getString("tag_color"),
            UUID.fromString(result.getString("leader_uuid")),
            result.getInt("points")
        );
    }
}
