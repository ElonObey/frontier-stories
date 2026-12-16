package frontierstories.client.config;

import com.badlogic.gdx.utils.Disposable;
import frontierstories.client.audio.AudioService;

public final class SessionSettings {
    public interface Display extends Disposable {
        int maxSamples();

        void apply(GraphicsSettings next);

        void beginFrame();

        void endFrame();
    }

    private final Display display;

    private final AudioService audioService;

    private ControlSettings controls = new ControlSettings();

    private InterfaceSettings ui = new InterfaceSettings();

    private GeneralSettings general = new GeneralSettings();

    private AudioSettings audio = new AudioSettings();

    private GraphicsSettings graphics = new GraphicsSettings();

    public SessionSettings(Display display, AudioService audioService) {
        this.display = display;
        this.audioService = audioService;
    }

    public ControlSettings controls() { return controls; }

    public InterfaceSettings ui() { return ui; }

    public GeneralSettings general() { return general; }

    public AudioSettings audio() { return audio; }

    public GraphicsSettings graphics() { return graphics; }

    public int maxSamples() { return display.maxSamples(); }

    public void apply(GeneralSettings general, InterfaceSettings ui, GraphicsSettings graphics, AudioSettings audio,
                      ControlSettings controls) {
        if (!this.graphics.sameValues(graphics)) display.apply(graphics);
        if (!this.audio.sameValues(audio)) audioService.apply(audio);
        if (!this.ui.sameValues(ui)) this.ui = ui;
        this.controls = new ControlSettings(controls);
        this.general = general;
        this.graphics = graphics;
        this.audio = audio;
    }
}
