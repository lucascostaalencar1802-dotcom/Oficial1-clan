
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class ClanStatsManager {

    private final Oficial1Clans plugin;

    public ClanStatsManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public boolean addKill(UUID player) {
        return updateStat(player, "kills");
    }

    public boolean addDeath(UUID player) {
        return updateStat(player, "deaths");
    }

    private boolean updateStat(UUID player, String column) {
        if (player == null ||
                (!"kills".equals(column) && !"deaths".equals(column))) {
            return false;
        }

        String sql = "UPDATE clan_members SET " + column +
                " = " + column + " + 1 WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            plugin.getLogger().warning(
                "Erro ao atualizar estatística: " + e.getMessage()
            );
            return false;
        }
    }

    public int getStat(UUID player, String stat) {
        if (player == null ||
                (!"kills".equals(stat) && !"deaths".equals(stat))) {
            return 0;
        }

        String sql = "SELECT " + stat +
                " FROM clan_members WHERE player_uuid = ?";

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, player.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt(stat);
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                "Erro ao consultar estatística: " + e.getMessage()
            );
        }

        return 0;
    }
}
