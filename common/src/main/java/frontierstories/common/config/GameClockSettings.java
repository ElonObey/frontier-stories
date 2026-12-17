package frontierstories.common.config;

import java.util.Arrays;
import java.util.List;

public final class GameClockSettings extends Settings {
    public final int startYear;

    public final int hoursPerDay;

    public final int daysPerSeason;

    public final float secondsPerHour;

    public final List<String> seasons;

    public final List<Float> speeds;

    public final float defaultSpeed;

    public GameClockSettings() {
        super("/config/gameclock.properties");
        startYear = readInt("startYear", 0, Integer.MAX_VALUE);
        hoursPerDay = readInt("hoursPerDay", 1, Integer.MAX_VALUE);
        daysPerSeason = readInt("daysPerSeason", 1, Integer.MAX_VALUE);
        secondsPerHour = readFloat("secondsPerHour", Float.MIN_NORMAL, Float.MAX_VALUE);
        seasons = List.of(readString("seasons").split("\\s*,\\s*"));
        speeds = Arrays.stream(readString("speeds").split(",", -1)).map(Float::valueOf).toList();
        if (!speeds.contains(0f) || speeds.size() < 2 || speeds.stream().distinct().count() != speeds.size()
                || speeds.stream().anyMatch(speed -> !Float.isFinite(speed) || Float.compare(speed, 0f) < 0)) {
            throw new IllegalArgumentException("speeds must contain 0 and distinct positive multipliers");
        }
        defaultSpeed = readFloat("defaultSpeed", 0f, Float.MAX_VALUE);
        if (!speeds.contains(defaultSpeed)) {
            throw new IllegalArgumentException("defaultSpeed must be listed in speeds");
        }
    }
}
