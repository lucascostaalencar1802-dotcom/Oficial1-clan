
package br.oficial1.clans;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ClanInviteManager {

    private static final long INVITE_DURATION = 2 * 60 * 1000L;

    private final Map<UUID, Invitation> invitations = new HashMap<>();

    public void invite(UUID player, int clanId) {
        if (player == null || clanId <= 0) {
            return;
        }

        invitations.put(
                player,
                new Invitation(
                        clanId,
                        System.currentTimeMillis() + INVITE_DURATION
                )
        );
    }

    public boolean hasInvite(UUID player) {
        if (player == null) {
            return false;
        }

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

        Invitation invitation = invitations.get(player);

        return invitation != null ? invitation.clanId() : null;
    }

    public boolean accept(UUID player) {
        if (!hasInvite(player)) {
            return false;
        }

        return invitations.remove(player) != null;
    }

    public void removeInvite(UUID player) {
        if (player != null) {
            invitations.remove(player);
        }
    }

    public void cleanExpiredInvites() {
        long now = System.currentTimeMillis();

        Iterator<Map.Entry<UUID, Invitation>> iterator =
                invitations.entrySet().iterator();

        while (iterator.hasNext()) {
            Invitation invitation = iterator.next().getValue();

            if (invitation.expirationTime() <= now) {
                iterator.remove();
            }
        }
    }

    public void clear() {
        invitations.clear();
    }

    private record Invitation(int clanId, long expirationTime) {
    }
}
