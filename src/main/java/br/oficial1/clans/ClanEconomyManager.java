
package br.oficial1.clans;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

public class ClanEconomyManager {

    private final Oficial1Clans plugin;
    private Economy economy;

    public ClanEconomyManager(Oficial1Clans plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    private void setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault não encontrado!");
            return;
        }

        var registration = Bukkit.getServicesManager()
                .getRegistration(Economy.class);

        if (registration != null) {
            economy = registration.getProvider();
            plugin.getLogger().info("Economia Vault conectada!");
        } else {
            plugin.getLogger().warning("Nenhum sistema de economia encontrado!");
        }
    }

    public double getClanBalance(int clanId) {
        if (economy == null) {
            return 0.0;
        }

        String sql = "SELECT player_uuid FROM clan_members WHERE clan_id = ?";
        double total = 0.0;

        try (Connection connection = plugin.getDatabase().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clanId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    UUID uuid = UUID.fromString(result.getString("player_uuid"));
                    OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);

                    total += economy.getBalance(player);
                }
            }

        } catch (Exception e) {
            plugin.getLogger().warning("Erro ao calcular dinheiro do clã: " + e.getMessage());
        }

        return total;
    }

    public boolean isAvailable() {
        return economy != null;
    }
}
