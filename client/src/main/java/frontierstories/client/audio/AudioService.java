package frontierstories.client.audio;

import com.badlogic.gdx.utils.Disposable;
import frontierstories.client.audio.background.BackgroundMusic;
import frontierstories.client.audio.background.MusicPlaylist;
import frontierstories.client.config.AudioSettings;

public class AudioService implements Disposable {
    private BackgroundMusic music;

    public void apply(AudioSettings settings) {
        if (!settings.enabled()) {
            dispose();
        } else if (music == null) {
            music = new BackgroundMusic(MusicPlaylist.load(), settings.musicGain());
        } else {
            music.setGain(settings.musicGain());
        }
    }

    @Override
    public void dispose() {
        if (music != null) {
            music.dispose();
            music = null;
        }
    }
}
