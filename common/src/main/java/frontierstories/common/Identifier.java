package frontierstories.common;

public record Identifier(String namespace, String path) {
    public Identifier {
        if (!namespace.matches("[a-zA-Z0-9_.-]+") || !path.matches("[a-zA-Z0-9_./-]+")) {
            throw new IllegalArgumentException("Invalid identifier: " + namespace + ":" + path);
        }
    }

    public static Identifier parse(String value) {
        int separator = value.indexOf(':');
        if (separator < 0) {
            throw new IllegalArgumentException("Expected namespace:path, got " + value);
        }
        return new Identifier(value.substring(0, separator), value.substring(separator + 1));
    }

    @Override
    public String toString() {
        return namespace + ":" + path;
    }
}
