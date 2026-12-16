package frontierstories.common.config;

public final class SquadSettings extends Settings {
    public final int minimum;

    public final int maximum;

    public final int capacity;

    public SquadSettings() {
        super("/config/squads.properties");
        minimum = readInt("minSquads", 1, Integer.MAX_VALUE);
        maximum = readInt("maxSquads", minimum, Integer.MAX_VALUE);
        capacity = readInt("maxMembersPerSquad", 1, Integer.MAX_VALUE);
    }
}
