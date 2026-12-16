package frontierstories.common.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Properties;

public abstract class Settings {
    private final String path;

    private final Properties properties = new Properties();

    protected Settings(String path) {
        this(path, Map.of());
    }

    protected Settings(String path, Map<String, String> overrides) {
        this.path = path;
        try (var input = getClass().getResourceAsStream(path)) {
            if (input == null) {
                throw new IllegalArgumentException("Settings resource not found: " + path);
            }
            properties.load(input);
            properties.putAll(overrides);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + path, exception);
        }
    }

    public final boolean sameValues(Settings other) {
        return getClass() == other.getClass() && properties.equals(other.properties);
    }

    protected final boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    protected final String readOptionalString(String key) {
        return properties.getProperty(key, "").trim();
    }

    protected final String readString(String key) {
        String value = readOptionalString(key);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing value for " + key + " in " + path);
        }
        return value;
    }

    protected final int readInt(String key, int minimum, int maximum) {
        int value = Integer.parseInt(readString(key));
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(key + " in " + path + " must be between " + minimum + " and " + maximum);
        }
        return value;
    }

    protected final boolean readBoolean(String key) {
        return Boolean.parseBoolean(properties.getProperty(key));
    }

    protected final float readFloat(String key, float minimum, float maximum) {
        String text = properties.getProperty(key, "");
        float value;
        try {
            value = Float.parseFloat(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid number for " + key + " in " + path, exception);
        }
        if (!Float.isFinite(value) || value < minimum || value > maximum) {
            throw new IllegalArgumentException(key + " in " + path + " must be between " + minimum + " and " + maximum);
        }
        return value;
    }
}
