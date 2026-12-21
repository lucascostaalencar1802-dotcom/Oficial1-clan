
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClanWarManager {

    private final Oficial1Clans plugin;

    public ClanWarManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean declareWar(int clanOne, int clanTwo) {
        if (clanOne <= 0 || clanTwo <= 0 || clanOne == clanTwo) {
            return false;
        }

        if (!clanExists(clanOne) || !clanExists(clanTwo)) {
            return false;
        }

        if (hasActiveWar(clanOne, clanTwo)) {
            return false;
        }

        String sql = """
            INSERT INTO clan_wars
            (clan_one, clan_two, status)
            VALUES (?, ?, 'PENDING')
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanOne);
            statement.setInt(2, clanTwo);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao declarar guerra: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean hasActiveWar(int clanOne, int clanTwo) {
        if (clanOne <= 0 || clanTwo <= 0 || clanOne == clanTwo) {
            return false;
        }

        String sql = """
            SELECT 1 FROM clan_wars
            WHERE (
                (clan_one = ? AND clan_two = ?)
                OR
                (clan_one = ? AND clan_two = ?)
            )
            AND status IN ('PENDING', 'ACTIVE')
            LIMIT 1
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, clanOne);
            statement.setInt(2, clanTwo);
            statement.setInt(3, clanTwo);
            statement.setInt(4, clanOne);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao verificar guerra: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean acceptWar(int warId) {
        if (warId <= 0) {
            return false;
        }

        String sql = """
            UPDATE clan_wars
            SET status = 'ACTIVE'
            WHERE id = ? AND status = 'PENDING'
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, warId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao aceitar guerra: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean endWar(int warId) {
        if (warId <= 0) {
            return false;
        }

        String sql = """
            UPDATE clan_wars
            SET status = 'ENDED'
            WHERE id = ? AND status = 'ACTIVE'
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, warId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao terminar guerra: " + e.getMessage()
            );
            return false;
        }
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
                    "Erro ao verificar existência do clã: "
                            + e.getMessage()
            );
            return false;
        }
    }
}
