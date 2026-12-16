package frontierstories.client.config;

import frontierstories.common.config.Settings;

import java.util.Locale;

public final class GraphicsSettings extends Settings {
    public enum DisplayMode { WINDOWED, BORDERLESS, FULLSCREEN }

    public final DisplayMode displayMode;

    public final int width;

    public final int height;

    public final boolean vsync;

    public final int fpsLimit;

    public final int backgroundFpsLimit;

    public final int msaa;

    public final boolean backgroundAnimation;

    public GraphicsSettings() {
        this(java.util.Map.of());
    }

    public GraphicsSettings(java.util.Map<String, String> overrides) {
        super("/config/graphics.properties", overrides);
        displayMode = DisplayMode.valueOf(readString("displayMode").toUpperCase(Locale.ROOT));
        width = readInt("width", 1, Integer.MAX_VALUE);
        height = readInt("height", 1, Integer.MAX_VALUE);
        vsync = readBoolean("vsync");
        fpsLimit = readInt("fpsLimit", 0, Integer.MAX_VALUE);
        backgroundFpsLimit = readInt("backgroundFpsLimit", 0, Integer.MAX_VALUE);
        msaa = readInt("msaa", 0, 8);
        if (msaa != 0 && msaa != 2 && msaa != 4 && msaa != 8) {
            throw new IllegalArgumentException("MSAA samples must be 0, 2, 4 or 8");
        }
        backgroundAnimation = readBoolean("backgroundAnimation");
    }
}
