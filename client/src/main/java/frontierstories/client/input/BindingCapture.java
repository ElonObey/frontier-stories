package frontierstories.client.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

import java.util.function.Consumer;

/** Runs before menu shortcuts, UI and gameplay while waiting for a binding. */
public final class BindingCapture extends InputAdapter {
    private Consumer<InputBinding> pending;

    public void begin(Consumer<InputBinding> callback) {
        pending = callback;
    }

    public void cancel() {
        pending = null;
    }

    private boolean accept(InputBinding binding) {
        if (pending == null) return false;
        var callback = pending;
        pending = null;
        callback.accept(binding);
        return true;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (pending == null) return false;
        if (keycode == Input.Keys.ESCAPE) return accept(null);
        if (keycode == Input.Keys.UNKNOWN || Input.Keys.toString(keycode) == null) return true;
        return accept(new InputBinding(InputBinding.Type.KEY, keycode));
    }

    @Override
    public boolean touchDown(int x, int y, int pointer, int button) {
        return accept(new InputBinding(InputBinding.Type.BUTTON, button));
    }

    @Override
    public boolean scrolled(float x, float y) {
        if (y == 0) return pending != null;
        return accept(y < 0 ? InputBinding.SCROLL_UP : InputBinding.SCROLL_DOWN);
    }
}
