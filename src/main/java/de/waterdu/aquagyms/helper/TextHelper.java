package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.java.ExceptionUtils;

public final class TextHelper {

    public static final String START = "<gray>";
    public static final String NEWLINE = "\n<reset><gray>";

    private TextHelper() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static String counter(int i) {
        return switch (i % 10) {
            case 1 -> i + Config.format("st").get();
            case 2 -> i + Config.format("nd").get();
            case 3 -> i + Config.format("rd").get();
            default -> i + Config.format("th").get();
        };
    }
}

