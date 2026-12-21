
package br.oficial1.clans;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ClanInviteManager {

    private static final long INVITE_DURATION = 2 * 60 * 1000L;

    private final Map<UUID, Invitation> invitations = new HashMap<>();

    public void invite(UUID player, int clanId) {
        invitations.put(
                player,
                new Invitation(clanId, System.currentTimeMillis() + INVITE_DURATION)
        );
    }

    public boolean hasInvite(UUID player) {
        Invitation invitation = invitations.get(player);

        if (invitation == null) {
            return false;
        }

        if (invitation.expirationTime() <= System.currentTimeMillis()) {
            invitations.remove(player);
            return false;
        }

        return true;
    }

    public Integer getInvitedClan(UUID player) {
        if (!hasInvite(player)) {
            return null;
        }

        return invitations.get(player).clanId();
    }

    public boolean accept(UUID player) {
        return hasInvite(player) && invitations.remove(player) != null;
    }

    public void removeInvite(UUID player) {
        invitations.remove(player);
    }

    public void cleanExpiredInvites() {
        long now = System.currentTimeMillis();

        Iterator<Map.Entry<UUID, Invitation>> iterator =
                invitations.entrySet().iterator();

        while (iterator.hasNext()) {
            if (iterator.next().getValue().expirationTime() <= now) {
                iterator.remove();
            }
        }
    }

    public void clear() {
        invitations.clear();
    }

    private record Invitation(int clanId, long expirationTime) {}
}
