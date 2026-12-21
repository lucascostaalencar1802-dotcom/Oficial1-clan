
package br.oficial1.clans;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

public class DatabaseManager {

    private final Oficial1Clans plugin;
    private String databaseUrl;
    private volatile boolean connected;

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
            databaseUrl = "jdbc:sqlite:" + database.getAbsolutePath();

            try (Connection connection =
                         DriverManager.getConnection(databaseUrl)) {

                try (Statement statement = connection.createStatement()) {
                    statement.execute("PRAGMA foreign_keys = ON");
                    statement.execute("PRAGMA journal_mode = WAL");
                    statement.execute("PRAGMA busy_timeout = 5000");
                }

                createTables(connection);
            }

            connected = true;

            plugin.getLogger().info(
                    "Banco de dados SQLite conectado!"
            );

        } catch (SQLException | RuntimeException e) {
            connected = false;

            plugin.getLogger().log(
                    Level.SEVERE,
                    "Erro ao conectar ao SQLite!",
                    e
            );
        }
    }

    private void createTables(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clans (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    tag TEXT NOT NULL UNIQUE,
                    tag_color TEXT NOT NULL DEFAULT 'WHITE',
                    leader_uuid TEXT NOT NULL,
                    points INTEGER NOT NULL DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_members (
                    player_uuid TEXT PRIMARY KEY,
                    clan_id INTEGER NOT NULL,
                    role TEXT NOT NULL DEFAULT 'MEMBER',
                    kills INTEGER NOT NULL DEFAULT 0,
                    deaths INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (clan_id)
                    REFERENCES clans(id) ON DELETE CASCADE
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_alliances (
                    clan_id INTEGER NOT NULL,
                    ally_id INTEGER NOT NULL,
                    PRIMARY KEY (clan_id, ally_id),
                    FOREIGN KEY (clan_id)
                    REFERENCES clans(id) ON DELETE CASCADE,
                    FOREIGN KEY (ally_id)
                    REFERENCES clans(id) ON DELETE CASCADE
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_wars (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    clan_one INTEGER NOT NULL,
                    clan_two INTEGER NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (clan_one)
                    REFERENCES clans(id) ON DELETE CASCADE,
                    FOREIGN KEY (clan_two)
                    REFERENCES clans(id) ON DELETE CASCADE
                )
            """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clan_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    clan_id INTEGER NOT NULL,
                    description TEXT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (clan_id)
                    REFERENCES clans(id) ON DELETE CASCADE
                )
            """);

            statement.executeUpdate("""
                CREATE INDEX IF NOT EXISTS idx_clan_members_clan
                ON clan_members(clan_id)
            """);

            statement.executeUpdate("""
                CREATE INDEX IF NOT EXISTS idx_clan_wars_clans
                ON clan_wars(clan_one, clan_two)
            """);
        }
    }

    public Connection getConnection() throws SQLException {
        if (!connected || databaseUrl == null) {
            throw new SQLException(
                    "Banco de dados SQLite não está conectado."
            );
        }

        Connection connection =
                DriverManager.getConnection(databaseUrl);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    public boolean isConnected() {
        return connected;
    }

    public void disconnect() {
        connected = false;

        plugin.getLogger().info(
                "Banco SQLite desconectado!"
        );
    }
}
