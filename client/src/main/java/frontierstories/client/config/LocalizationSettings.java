package frontierstories.client.config;

import frontierstories.common.config.Settings;

import java.util.Locale;

public final class LocalizationSettings extends Settings {
    public LocalizationSettings() {
        super("/config/localization.properties");
    }

    public Locale locale() {
        return Locale.forLanguageTag(readString("defaultLanguage"));
    }
}
