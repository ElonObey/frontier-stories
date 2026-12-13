package frontierstories.common.simulation;

import frontierstories.common.config.GameClockSettings;

import java.util.List;

public final class GameClock {
    private final GameClockSettings settings = new GameClockSettings();
    private double elapsedSeconds;
    private float speed = settings.defaultSpeed;
    private float resumeSpeed = speed > 0 ? speed : settings.speeds.stream()
        .filter(value -> value > 0).findFirst().orElseThrow();

    public float advance(float delta) {
        float simulationDelta = delta * speed;
        elapsedSeconds += simulationDelta;
        return simulationDelta;
    }

    public double elapsedSeconds() {
        return elapsedSeconds;
    }

    public long elapsedHours() {
        return (long) (elapsedSeconds / settings.secondsPerHour);
    }

    public Date date() {
        long hours = elapsedHours();
        long days = hours / settings.hoursPerDay;
        long seasons = days / settings.daysPerSeason;
        int count = settings.seasons.size();
        return new Date(settings.startYear + seasons / count, settings.seasons.get((int) (seasons % count)),
            (int) (days % settings.daysPerSeason) + 1, (int) (hours % settings.hoursPerDay));
    }

    public List<Float> speeds() {
        return settings.speeds;
    }

    public float speed() {
        return speed;
    }

    public void setSpeed(float multiplier) {
        if (!settings.speeds.contains(multiplier)) {
            throw new IllegalArgumentException("Invalid game speed: " + multiplier);
        }
        speed = multiplier;
        if (speed > 0) resumeSpeed = speed;
    }

    public void togglePause() {
        setSpeed(speed == 0 ? resumeSpeed : 0);
    }

    public record Date(long year, String season, int day, int hour) {}
}
