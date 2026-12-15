package frontierstories.client.ui.kit;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;

import java.util.List;
import java.util.function.Function;

public final class UiSelector<T> extends SelectBox<UiSelector.Option<T>> {
    public record Option<T>(T value, String caption) {
        @Override
        public String toString() { return caption; }
    }

    private Runnable change;

    public UiSelector(UiTheme theme, List<T> values, T initial, Function<T, String> caption) {
        super(theme.selector);
        int index = values.indexOf(initial);
        if (index < 0) throw new IllegalArgumentException("Unknown selector value: " + initial);
        var options = new Array<Option<T>>(values.size());
        for (var value : values) options.add(new Option<>(value, caption.apply(value)));
        setItems(options);
        setSelectedIndex(index);
        setMaxListCount(8);
        setDisabled(values.size() == 1);
        getScrollPane().setFadeScrollBars(false);
        getScrollPane().setOverscroll(false, false);
        addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (change != null) change.run();
            }
        });
    }

    public T value() { return getSelected().value(); }

    public void onChange(Runnable change) { this.change = change; }
}
