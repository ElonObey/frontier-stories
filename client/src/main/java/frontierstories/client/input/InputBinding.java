package frontierstories.client.input;

record InputBinding(Type type, int code) {
    enum Type { KEY, BUTTON, SCROLL }

    static final InputBinding SCROLL_UP = new InputBinding(Type.SCROLL, -1);
    static final InputBinding SCROLL_DOWN = new InputBinding(Type.SCROLL, 1);
}
