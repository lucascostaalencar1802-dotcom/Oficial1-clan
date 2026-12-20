
package br.oficial1.clans;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClanInviteManager {

    private final Map<UUID, Integer> invitations = new HashMap<>();

    public void invite(UUID player, int clanId) {
        invitations.put(player, clanId);
    }

    public boolean hasInvite(UUID player) {
        return invitations.containsKey(player);
    }

    public Integer getInvitedClan(UUID player) {
        return invitations.get(player);
    }

    public boolean accept(UUID player) {
        return invitations.remove(player) != null;
    }

    public void removeInvite(UUID player) {
        invitations.remove(player);
    }

    public void clear() {
        invitations.clear();
    }
}
