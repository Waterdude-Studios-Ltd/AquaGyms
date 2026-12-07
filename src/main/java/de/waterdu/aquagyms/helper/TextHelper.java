package de.waterdu.aquagyms.helper;

public class TextHelper {

    public static final String START = "<gray>";
    public static final String NEWLINE = "\n<reset><gray>";

    private TextHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static String getCounter(int i) {
        return switch (i % 10) {
            case 1 -> i + Config.format("st").get();
            case 2 -> i + Config.format("nd").get();
            case 3 -> i + Config.format("rd").get();
            default -> i + Config.format("th").get();
        };
    }
}

