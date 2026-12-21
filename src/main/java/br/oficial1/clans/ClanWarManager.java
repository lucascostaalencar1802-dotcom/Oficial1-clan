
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

        if (hasOpenWar(clanOne) || hasOpenWar(clanTwo)) {
            return false;
        }

        String sql = """
            INSERT INTO clan_wars
            (clan_one, clan_two, status)
            VALUES (?, ?, 'PENDING')
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanOne);
            statement.setInt(2, clanTwo);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao declarar guerra: " + e.getMessage());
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
            AND status = 'ACTIVE'
            LIMIT 1
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanOne);
            statement.setInt(2, clanTwo);
            statement.setInt(3, clanTwo);
            statement.setInt(4, clanOne);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao verificar guerra: " + e.getMessage());
            return false;
        }
    }

    public boolean hasOpenWar(int clanId) {
        if (clanId <= 0) {
            return false;
        }

        String sql = """
            SELECT 1 FROM clan_wars
            WHERE (clan_one = ? OR clan_two = ?)
            AND status IN ('PENDING', 'ACTIVE')
            LIMIT 1
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);
            statement.setInt(2, clanId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao verificar guerras abertas: " + e.getMessage());
            return false;
        }
    }

    public int getPendingWarIdForClan(int clanId) {
        if (clanId <= 0) {
            return -1;
        }

        String sql = """
            SELECT id FROM clan_wars
            WHERE clan_two = ? AND status = 'PENDING'
            ORDER BY id DESC
            LIMIT 1
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("id") : -1;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao buscar guerra pendente: " + e.getMessage());
            return -1;
        }
    }

    // NOVO: busca a guerra ativa do clã.
    public int getActiveWarIdForClan(int clanId) {
        if (clanId <= 0) {
            return -1;
        }

        String sql = """
            SELECT id FROM clan_wars
            WHERE (clan_one = ? OR clan_two = ?)
            AND status = 'ACTIVE'
            ORDER BY id DESC
            LIMIT 1
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);
            statement.setInt(2, clanId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("id") : -1;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao buscar guerra ativa: " + e.getMessage());
            return -1;
        }
    }

    public int getWarOpponent(int warId, int clanId) {
        if (warId <= 0 || clanId <= 0) {
            return -1;
        }

        String sql = """
            SELECT clan_one, clan_two
            FROM clan_wars
            WHERE id = ?
            AND (clan_one = ? OR clan_two = ?)
            AND status IN ('PENDING', 'ACTIVE')
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, warId);
            statement.setInt(2, clanId);
            statement.setInt(3, clanId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return -1;
                }

                int clanOne = result.getInt("clan_one");
                int clanTwo = result.getInt("clan_two");

                return clanOne == clanId ? clanTwo : clanOne;
            }

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao buscar adversário: " + e.getMessage());
            return -1;
        }
    }

    public boolean acceptWar(int warId, int acceptingClanId) {
        if (warId <= 0 || acceptingClanId <= 0) {
            return false;
        }

        String sql = """
            UPDATE clan_wars
            SET status = 'ACTIVE'
            WHERE id = ?
            AND clan_two = ?
            AND status = 'PENDING'
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, warId);
            statement.setInt(2, acceptingClanId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao aceitar guerra: " + e.getMessage());
            return false;
        }
    }

    public boolean endWar(int warId, int requestingClanId) {
        if (warId <= 0 || requestingClanId <= 0) {
            return false;
        }

        String sql = """
            UPDATE clan_wars
            SET status = 'ENDED'
            WHERE id = ?
            AND (clan_one = ? OR clan_two = ?)
            AND status = 'ACTIVE'
        """;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, warId);
            statement.setInt(2, requestingClanId);
            statement.setInt(3, requestingClanId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning("Erro ao terminar guerra: " + e.getMessage());
            return false;
        }
    }

    public boolean clanExists(int clanId) {
        if (clanId <= 0) {
            return false;
        }

        String sql = "SELECT 1 FROM clans WHERE id = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao verificar existência do clã: " + e.getMessage()
            );
            return false;
        }
    }
}
