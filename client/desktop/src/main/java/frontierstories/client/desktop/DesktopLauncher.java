package frontierstories.client.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;
import frontierstories.client.FrontierStories;
import frontierstories.client.config.GraphicsSettings;

import java.util.Arrays;
import java.util.Comparator;

public class DesktopLauncher {
    public static void main(String[] args) {
        var settings = new GraphicsSettings();
        var configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Frontier Stories");
        switch (settings.displayMode) {
            case WINDOWED -> configuration.setWindowedMode(settings.width, settings.height);
            case BORDERLESS -> {
                var desktop = Lwjgl3ApplicationConfiguration.getDisplayMode();
                configuration.setDecorated(false);
                configuration.setWindowPosition(0, 0);
                configuration.setWindowedMode(desktop.width, desktop.height);
            }
            case FULLSCREEN -> {
                var mode = Arrays.stream(Lwjgl3ApplicationConfiguration.getDisplayModes())
                    .filter(m -> m.width == settings.width && m.height == settings.height)
                    .max(Comparator.comparingInt(m -> m.refreshRate))
                    .orElseGet(Lwjgl3ApplicationConfiguration::getDisplayMode);
                configuration.setFullscreenMode(mode);
            }
        }
        configuration.useVsync(settings.vsync);
        configuration.setBackBufferConfig(8, 8, 8, 8, 16, 0, settings.msaa);
        configuration.setForegroundFPS(settings.fpsLimit);
        configuration.setWindowListener(new Lwjgl3WindowAdapter() {
            @Override
            public void focusLost() {
                Gdx.graphics.setForegroundFPS(settings.backgroundFpsLimit);
            }

            @Override
            public void focusGained() {
                Gdx.graphics.setForegroundFPS(settings.fpsLimit);
            }
        });

        new Lwjgl3Application(new FrontierStories(), configuration);
    }
}
