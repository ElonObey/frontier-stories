package frontierstories.client.config;

import frontierstories.common.config.Settings;

public class AudioSettings extends Settings {
    private final boolean enabled;

    private final float masterVolume;

    private final float musicVolume;

    private final float musicGain;

    public AudioSettings() {
        this(java.util.Map.of());
    }

    public AudioSettings(java.util.Map<String, String> overrides) {
        super("/config/audio.properties", overrides);
        enabled = readBoolean("enabled");
        masterVolume = readFloat("volume.master.default", 0f, 100f) / 100f;
        musicVolume = readFloat("volume.music.default", 0f, 100f) / 100f;
        float track = readFloat("music.trackGain", 0f, 1f);
        musicGain = masterVolume * musicVolume * track;
    }

    public boolean enabled() {
        return enabled;
    }

    public int masterVolume() {
        return Math.round(masterVolume * 100);
    }

    public int musicVolume() {
        return Math.round(musicVolume * 100);
    }

    public float musicGain() {
        return musicGain;
    }
}
