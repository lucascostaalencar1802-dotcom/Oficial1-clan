
package br.oficial1.clans;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

public class DatabaseManager {

    private final Oficial1Clans plugin;
    private Connection connection;

    public DatabaseManager(Oficial1Clans plugin) {
        this.plugin = plugin;
    }

    public void connect() {
        try {
            File folder = plugin.getDataFolder();

            if (!folder.exists() && !folder.mkdirs()) {
                throw new IllegalStateException(
                    "Não foi possível criar a pasta do plugin."
                );
            }

            File database = new File(folder, "clans.db");

            connection = DriverManager.getConnection(
                "jdbc:sqlite:" + database.getAbsolutePath()
            );

            createTables();

            plugin.getLogger().info(
                "Banco de dados SQLite conectado!"
            );

        } catch (SQLException | RuntimeException e) {
            plugin.getLogger().log(
                Level.SEVERE,
                "Erro ao conectar ao SQLite!",
                e
            );
        }
    }

    private void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clans (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    tag TEXT NOT NULL UNIQUE,
                    tag_color TEXT NOT NULL DEFAULT 'WHITE',
                    leader_uuid TEXT NOT NULL,
                    points INTEGER DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_members (
                    player_uuid TEXT PRIMARY KEY,
                    clan_id INTEGER NOT NULL,
                    role TEXT NOT NULL DEFAULT 'MEMBER',
                    kills INTEGER DEFAULT 0,
                    deaths INTEGER DEFAULT 0,
                    FOREIGN KEY (clan_id)
                    REFERENCES clans(id) ON DELETE CASCADE
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_alliances (
                    clan_id INTEGER NOT NULL,
                    ally_id INTEGER NOT NULL,
                    PRIMARY KEY (clan_id, ally_id)
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_wars (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    clan_one INTEGER NOT NULL,
                    clan_two INTEGER NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    clan_id INTEGER NOT NULL,
                    description TEXT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                plugin.getLogger().info(
                    "Banco SQLite desconectado!"
                );
            } catch (SQLException e) {
                plugin.getLogger().log(
                    Level.SEVERE,
                    "Erro ao fechar SQLite!",
                    e
                );
            }
        }
    }
}
