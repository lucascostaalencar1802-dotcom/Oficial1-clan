
package br.oficial1.clans;

public enum ClanRole {

    LEADER("Líder"),
    SUBLEADER("Sub-líder"),
    MEMBER("Membro");

    private final String displayName;

    ClanRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canManageMembers() {
        return this == LEADER || this == SUBLEADER;
    }

    public boolean canManageClan() {
        return this == LEADER;
    }
}
