package frontierstories.client.localization;

import frontierstories.client.config.LocalizationSettings;

import java.util.Locale;
import java.util.ResourceBundle;

public final class Localization {
    private static final Locale LOCALE = new LocalizationSettings().locale();

    private static final ResourceBundle TEXT = ResourceBundle.getBundle("i18n.localize", LOCALE,
        ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));

    private Localization() { }

    public static String text(String key) {
        return TEXT.getString(key);
    }

    public static String format(String key, Object... args) {
        return String.format(LOCALE, text(key), args);
    }

    public static String seasonName(String season) {
        String key = "season." + season.toLowerCase(Locale.ROOT).replace(' ', '_');
        return TEXT.containsKey(key) ? text(key) : season.toUpperCase(LOCALE);
    }

    public static String speedLabel(float speed) {
        return format("time.multiplier", Float.toString(speed).replaceFirst("\\.0$", ""));
    }
}
