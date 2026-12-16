package frontierstories.client.ui.kit.panel;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.button.UiButton;

public final class TabPanel extends Table {
    private final UiTheme theme;

    private final Table tabs = new Table();

    private final ButtonGroup<UiButton> selection = new ButtonGroup<>();

    private final Cell<Table> page;

    private final java.util.List<Table> pages = new java.util.ArrayList<>();

    private Runnable onSelect = () -> { };

    public TabPanel(UiTheme theme) {
        this.theme = theme;
        tabs.defaults().uniformX().growX().height(38).space(4);
        add(tabs).growX().row();
        add(new Divider(theme)).growX().height(1).padTop(10).row();
        page = add((Table) null).grow().padTop(10);
    }

    public void addTab(String title, Table body) {
        int index = pages.size();
        pages.add(body);
        var tab = new UiButton(title, theme.accent, () -> select(index));
        selection.add(tab);
        tabs.add(tab);
        if (tab.isChecked()) page.setActor(body);
    }

    public int selectedIndex() {
        return selection.getCheckedIndex();
    }

    public void select(int index) {
        selection.getButtons().get(index).setChecked(true);
        page.setActor(pages.get(index));
        onSelect.run();
    }

    public void onSelect(Runnable action) {
        onSelect = action;
    }

    public void replaceSelected(Table body) {
        pages.set(selectedIndex(), body);
        page.setActor(body);
    }
}
