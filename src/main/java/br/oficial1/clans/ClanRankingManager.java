
package br.oficial1.clans;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClanRankingManager {

    private final Oficial1Clans plugin;

    public ClanRankingManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public List<Clan> getTopClans(int limit) {
        List<Clan> clans = new ArrayList<>();

        if (limit <= 0) {
            return clans;
        }

        String sql = """
            SELECT *
            FROM clans
            ORDER BY points DESC, name ASC
            LIMIT ?
        """;

        try (Connection connection =
                     plugin.getDatabase().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, Math.min(limit, 100));

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    try {
                        clans.add(new Clan(
                                result.getInt("id"),
                                result.getString("name"),
                                result.getString("tag"),
                                result.getString("tag_color"),
                                UUID.fromString(
                                        result.getString("leader_uuid")
                                ),
                                result.getInt("points")
                        ));

                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning(
                                "UUID inválido encontrado no ranking."
                        );
                    }
                }
            }

        } catch (SQLException e) {
            plugin.getLogger().warning(
                    "Erro ao carregar ranking: " + e.getMessage()
            );
        }

        return clans;
    }
}
