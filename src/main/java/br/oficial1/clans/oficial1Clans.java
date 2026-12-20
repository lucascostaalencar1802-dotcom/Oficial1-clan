
package br.oficial1.clans;

import org.bukkit.plugin.java.JavaPlugin;

public class Oficial1Clans extends JavaPlugin {

    private DatabaseManager database;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        getLogger().info("Iniciando Oficial1 Clans...");

        database = new DatabaseManager(this);
        database.connect();

        if (!database.isConnected()) {
            getLogger().severe("Não foi possível iniciar o banco de dados!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("Oficial1 Clans ativado!");
        getLogger().info("Sistema de clans em desenvolvimento.");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.disconnect();
        }

        getLogger().info("Oficial1 Clans desligado!");
    }

    public DatabaseManager getDatabase() {
        return database;
    }
}
