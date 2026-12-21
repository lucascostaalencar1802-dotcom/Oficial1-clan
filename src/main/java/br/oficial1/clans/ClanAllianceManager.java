
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClanAllianceManager {

    private final Oficial1Clans plugin;

    public ClanAllianceManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean createAlliance(int clanId, int allyId) {
        if (clanId <= 0 || allyId <= 0 || clanId == allyId) {
            return false;
        }

        if (!clanExists(clanId) || !clanExists(allyId)) {
            return false;
        }

        if (isAllied(clanId, allyId)) {
            return false;
        }

        String sql = """
            INSERT INTO clan_alliances (clan_id, ally_id)
            VALUES (?, ?)
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection()) {

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setInt(1, clanId);
                    statement.setInt(2, allyId);
                    statement.executeUpdate();

                    statement.setInt(1, allyId);
                    statement.setInt(2, clanId);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao criar aliança: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean isAllied(int clanId, int allyId) {
        if (clanId <= 0 || allyId <= 0 || clanId == allyId) {
            return false;
        }

        String sql = """
            SELECT 1 FROM clan_alliances
            WHERE clan_id = ? AND ally_id = ?
            LIMIT 1
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);
            statement.setInt(2, allyId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao verificar aliança: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean removeAlliance(int clanId, int allyId) {
        if (clanId <= 0 || allyId <= 0 || clanId == allyId) {
            return false;
        }

        String sql = """
            DELETE FROM clan_alliances
            WHERE (clan_id = ? AND ally_id = ?)
               OR (clan_id = ? AND ally_id = ?)
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);
            statement.setInt(2, allyId);
            statement.setInt(3, allyId);
            statement.setInt(4, clanId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao remover aliança: " + e.getMessage()
            );
            return false;
        }
    }

    public List<Integer> getAllies(int clanId) {
        List<Integer> allies = new ArrayList<>();

        if (clanId <= 0) {
            return allies;
        }

        String sql = """
            SELECT ally_id FROM clan_alliances
            WHERE clan_id = ?
            ORDER BY ally_id ASC
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    allies.add(result.getInt("ally_id"));
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao listar alianças: " + e.getMessage()
            );
        }

        return allies;
    }

    private boolean clanExists(int clanId) {
        String sql = "SELECT 1 FROM clans WHERE id = ?";

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao verificar clã: " + e.getMessage()
            );
            return false;
        }
    }
}
