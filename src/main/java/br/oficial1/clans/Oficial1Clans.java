
package br.oficial1.clans;

import org.bukkit.plugin.java.JavaPlugin;

public class Oficial1Clans extends JavaPlugin {

    private DatabaseManager database;
    private ClanManager clanManager;
    private ClanMemberManager memberManager;
    private ClanInviteManager inviteManager;
    private ClanEconomyManager economyManager;
    private ClanTagManager tagManager;
    private ClanRankingManager rankingManager;
    private ClanWarManager warManager;
    private ClanAllianceManager allianceManager;
    private ClanStatsManager statsManager;
    private ClanChatManager chatManager;
    private ClanMenu clanMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        database = new DatabaseManager(this);
        database.connect();

        if (!database.isConnected()) {
            getLogger().severe("Falha ao conectar ao SQLite!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        clanManager = new ClanManager(this);
        memberManager = new ClanMemberManager(this);
        inviteManager = new ClanInviteManager();
        economyManager = new ClanEconomyManager(this);
        tagManager = new ClanTagManager();
        rankingManager = new ClanRankingManager(this);
        warManager = new ClanWarManager(this);
        allianceManager = new ClanAllianceManager(this);
        statsManager = new ClanStatsManager(this);
        chatManager = new ClanChatManager(this);
        clanMenu = new ClanMenu();

        getServer().getPluginManager().registerEvents(
                new ClanMenuListener(this), this
        );

        if (getCommand("clan") == null) {
            getLogger().severe("Comando /clan não encontrado no plugin.yml!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("clan").setExecutor(new ClanCommand(this));

        getLogger().info("Oficial1 Clans iniciado com sucesso!");
    }

    @Override
    public void onDisable() {
        if (inviteManager != null) {
            inviteManager.clear();
        }

        if (database != null) {
            database.disconnect();
        }

        getLogger().info("Oficial1 Clans desligado.");
    }

    public DatabaseManager getDatabase() { return database; }
    public ClanManager getClanManager() { return clanManager; }
    public ClanMemberManager getMemberManager() { return memberManager; }
    public ClanInviteManager getInviteManager() { return inviteManager; }
    public ClanEconomyManager getEconomyManager() { return economyManager; }
    public ClanTagManager getTagManager() { return tagManager; }
    public ClanRankingManager getRankingManager() { return rankingManager; }
    public ClanWarManager getWarManager() { return warManager; }
    public ClanAllianceManager getAllianceManager() { return allianceManager; }
    public ClanStatsManager getStatsManager() { return statsManager; }
    public ClanChatManager getChatManager() { return chatManager; }
    public ClanMenu getClanMenu() { return clanMenu; }
}
