package frontierstories.client.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import frontierstories.client.config.ControlSettings;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class InputService extends InputAdapter {
    private static final class State {
        final Set<InputBinding> bindings = new HashSet<>();
        final Set<InputBinding> held = new HashSet<>();
        boolean pressed;
        boolean released;
        float value;
        int dragX;
        int dragY;

        void release(InputBinding binding) {
            if (held.remove(binding) && held.isEmpty()) {
                released = true;
            }
        }

        void endFrame() {
            pressed = false;
            released = false;
            value = 0f;
            dragX = 0;
            dragY = 0;
        }
    }

    private final InputActionRegistry registry = new InputActionRegistry();
    private final InputBindingParser parser = new InputBindingParser();
    private final Map<InputAction, State> states = new HashMap<>();
    private final Collection<State> actions = states.values();
    private int pointerX;
    private int pointerY;

    public InputService(ControlSettings settings) {
        InputActions.registerDefaults(this, settings);
    }

    public InputActionRegistry registry() {
        return registry;
    }

    public void register(InputAction action, String... bindings) {
        var state = new State();
        for (String token : bindings) {
            state.bindings.add(parser.parse(action.id().toString(), token));
        }
        registry.register(action);
        states.put(action, state);
    }

    private State state(InputAction action) {
        var state = states.get(action);
        if (state == null) {
            throw new IllegalArgumentException("Unregistered input action: " + action.id());
        }
        return state;
    }

    boolean matchesButton(InputAction action, int button) {
        return state(action).bindings.contains(new InputBinding(InputBinding.Type.BUTTON, button));
    }

    public boolean isPressed(InputAction action) {
        return !state(action).held.isEmpty();
    }

    public boolean isJustPressed(InputAction action) {
        return state(action).pressed;
    }

    public boolean isJustReleased(InputAction action) {
        return state(action).released;
    }

    public float value(InputAction action) {
        return state(action).value;
    }

    public int dragX(InputAction action) {
        return state(action).dragX;
    }

    public int dragY(InputAction action) {
        return state(action).dragY;
    }

    @Override
    public boolean keyDown(int keycode) {
        return change(new InputBinding(InputBinding.Type.KEY, keycode), true);
    }

    @Override
    public boolean keyUp(int keycode) {
        return change(new InputBinding(InputBinding.Type.KEY, keycode), false);
    }

    @Override
    public boolean touchDown(int x, int y, int pointer, int button) {
        pointerX = x;
        pointerY = y;
        return change(new InputBinding(InputBinding.Type.BUTTON, button), true);
    }

    @Override
    public boolean touchDragged(int x, int y, int pointer) {
        boolean handled = false;
        for (var state : actions) {
            for (var binding : state.held) {
                if (binding.type() != InputBinding.Type.BUTTON) continue;
                state.dragX += x - pointerX;
                state.dragY += y - pointerY;
                handled = true;
                break;
            }
        }
        pointerX = x;
        pointerY = y;
        return handled;
    }

    @Override
    public boolean touchUp(int x, int y, int pointer, int button) {
        touchDragged(x, y, pointer);
        return change(new InputBinding(InputBinding.Type.BUTTON, button), false);
    }

    private boolean change(InputBinding binding, boolean down) {
        boolean handled = false;
        for (var state : actions) {
            if (!state.bindings.contains(binding)) continue;
            handled = true;
            if (!down) {
                state.release(binding);
            } else if (state.held.add(binding) && state.held.size() == 1) {
                state.pressed = true;
                state.value++;
            }
        }
        return handled;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (amountY == 0f) return false;
        var binding = amountY < 0f ? InputBinding.SCROLL_UP : InputBinding.SCROLL_DOWN;
        boolean handled = false;
        for (var state : actions) {
            if (!state.bindings.contains(binding)) continue;
            handled = true;
            state.value += Math.abs(amountY);
            if (state.held.isEmpty()) {
                state.pressed = true;
                state.released = true;
            }
        }
        return handled;
    }

    public void beginFrame(Input input) {
        for (var state : actions) {
            if (state.held.isEmpty()) continue;
            state.held.removeIf(binding -> binding.type() == InputBinding.Type.KEY
                ? !input.isKeyPressed(binding.code()) : !input.isButtonPressed(binding.code()));
            if (state.held.isEmpty()) state.released = true;
        }
    }

    public void endFrame() {
        for (var state : actions) state.endFrame();
    }

    public void reset() {
        for (var state : actions) state.held.clear();
        endFrame();
    }
}
