
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

public class ClanManager {

    private final Oficial1Clans plugin;

    public ClanManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean createClan(String name, String tag, UUID leader) {
        if (name == null || tag == null || leader == null) {
            return false;
        }

        name = name.trim();
        tag = tag.trim().toUpperCase(Locale.ROOT);

        if (!name.matches("[a-zA-Z0-9_]{3,16}")
                || !tag.matches("[A-Z0-9]{2,6}")) {
            return false;
        }

        if (getClanByPlayer(leader) != null) {
            return false;
        }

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

                try (PreparedStatement statement = connection.prepareStatement(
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

    public boolean transferLeadership(UUID currentLeader, UUID newLeader) {
        if (currentLeader == null || newLeader == null
                || currentLeader.equals(newLeader)) {
            return false;
        }

        String updateClan = """
            UPDATE clans
            SET leader_uuid = ?
            WHERE id = ? AND leader_uuid = ?
        """;

        String updateOldLeader = """
            UPDATE clan_members
            SET role = 'SUBLEADER'
            WHERE player_uuid = ? AND clan_id = ? AND role = 'LEADER'
        """;

        String updateNewLeader = """
            UPDATE clan_members
            SET role = 'LEADER'
            WHERE player_uuid = ? AND clan_id = ?
              AND role IN ('MEMBER', 'SUBLEADER')
        """;

        try (Connection connection = plugin.getDatabase().getConnection()) {
            connection.setAutoCommit(false);

            try {
                int clanId;

                String findClan = """
                    SELECT id FROM clans
                    WHERE leader_uuid = ?
                """;

                try (PreparedStatement statement =
                             connection.prepareStatement(findClan)) {
                    statement.setString(1, currentLeader.toString());

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        clanId = result.getInt("id");
                    }
                }

                String checkMember = """
                    SELECT role FROM clan_members
                    WHERE player_uuid = ? AND clan_id = ?
                """;

                try (PreparedStatement statement =
                             connection.prepareStatement(checkMember)) {
                    statement.setString(1, newLeader.toString());
                    statement.setInt(2, clanId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()
                                || "LEADER".equalsIgnoreCase(result.getString("role"))) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateOldLeader)) {
                    statement.setString(1, currentLeader.toString());
                    statement.setInt(2, clanId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateNewLeader)) {
                    statement.setString(1, newLeader.toString());
                    statement.setInt(2, clanId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateClan)) {
                    statement.setString(1, newLeader.toString());
                    statement.setInt(2, clanId);
                    statement.setString(3, currentLeader.toString());

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao transferir liderança: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean deleteClan(int clanId, UUID leader) {
        if (clanId <= 0 || leader == null) {
            return false;
        }

        String sql = """
            DELETE FROM clans
            WHERE id = ? AND leader_uuid = ?
        """;

        try (Connection connection = plugin.getDatabase().getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, clanId);
                statement.setString(2, leader.toString());

                int deleted = statement.executeUpdate();

                if (deleted != 1) {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao excluir clã: " + e.getMessage()
            );
            return false;
        }
    }

    public Clan getClanByPlayer(UUID player) {
        if (player == null) {
            return null;
        }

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
            plugin.getLogger().warning(
                    "Erro ao consultar clã: " + e.getMessage()
            );
        }

        return null;
    }

    public Clan getClanByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }

        String sql = "SELECT * FROM clans WHERE tag = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    tag.trim().toUpperCase(Locale.ROOT)
            );

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapClan(result);
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao buscar tag: " + e.getMessage()
            );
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
