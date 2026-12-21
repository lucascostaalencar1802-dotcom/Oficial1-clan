
package br.oficial1.clans;

import java.util.UUID;

public class ClanMemberInfo {

    private final UUID uuid;
    private final ClanRole role;
    private final int kills;
    private final int deaths;

    public ClanMemberInfo(UUID uuid, ClanRole role, int kills, int deaths) {
        this.uuid = uuid;
        this.role = role;
        this.kills = kills;
        this.deaths = deaths;
    }

    public UUID getUuid() {
        return uuid;
    }

    public ClanRole getRole() {
        return role;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }
}
