
package br.oficial1.clans;

import java.util.UUID;

public class Clan {

    private final int id;
    private final String name;
    private final String tag;
    private final String tagColor;
    private final UUID leader;
    private final int points;

    public Clan(int id, String name, String tag, String tagColor,
                UUID leader, int points) {
        this.id = id;
        this.name = name;
        this.tag = tag;
        this.tagColor = tagColor;
        this.leader = leader;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTag() {
        return tag;
    }

    public String getTagColor() {
        return tagColor;
    }

    public UUID getLeader() {
        return leader;
    }

    public int getPoints() {
        return points;
    }
}
