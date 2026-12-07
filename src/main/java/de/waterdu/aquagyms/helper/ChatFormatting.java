package de.waterdu.aquagyms.helper;

import org.apache.commons.lang3.text.WordUtils;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.regex.Pattern;

public enum ChatFormatting {

    BLACK("BLACK", '0', 0, 15),
    DARK_BLUE("DARK_BLUE", '1', 1, 11),
    DARK_GREEN("DARK_GREEN", '2', 2, 13),
    DARK_AQUA("DARK_AQUA", '3', 3, 9),
    DARK_RED("DARK_RED", '4', 4, 14),
    DARK_PURPLE("DARK_PURPLE", '5', 5, 10),
    GOLD("GOLD", '6', 6, 1),
    GRAY("GRAY", '7', 7, 8),
    DARK_GRAY("DARK_GRAY", '8', 8, 7),
    BLUE("BLUE", '9', 9, 11),
    GREEN("GREEN", 'a', 10, 5),
    AQUA("AQUA", 'b', 11, 3),
    RED("RED", 'c', 12, 14),
    LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13, 2),
    YELLOW("YELLOW", 'e', 14, 4),
    WHITE("WHITE", 'f', 15, 0),
    OBFUSCATED("OBFUSCATED", 'k', true),
    BOLD("BOLD", 'l', true),
    STRIKETHROUGH("STRIKETHROUGH", 'm', true),
    UNDERLINE("UNDERLINE", 'n', true),
    ITALIC("ITALIC", 'o', true),
    RESET("RESET", 'r', -1, 0),
    ;

    private static final Pattern FORMATTING_CODE_PATTERN = Pattern.compile("(?i)\u00a7[0-9A-FK-OR]");
    private final String name;
    private final char formattingCode;
    private final boolean fancyStyling;
    private final String controlString;
    private final int colorIndex;
    private final int metadata;

    private static String lowercaseAlpha(String p_175745_0_) {
        return p_175745_0_.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    ChatFormatting(String formattingName, char formattingCodeIn, int colorIndex, int metadata) {
        this(formattingName, formattingCodeIn, false, colorIndex, metadata);
    }

    ChatFormatting(String formattingName, char formattingCodeIn, boolean fancyStylingIn) {
        this(formattingName, formattingCodeIn, fancyStylingIn, -1, -1);
    }

    ChatFormatting(String formattingName, char formattingCodeIn, boolean fancyStylingIn, int colorIndex, int metadata) {
        this.name = formattingName;
        this.formattingCode = formattingCodeIn;
        this.fancyStyling = fancyStylingIn;
        this.colorIndex = colorIndex;
        this.controlString = "\u00a7" + formattingCodeIn;
        this.metadata = metadata;
    }

    public int getColorIndex() {
        return this.colorIndex;
    }

    public int getMetadata() {
        return this.metadata;
    }

    public ChatFormatting getNext() {
        if (this.ordinal() == 15) {
            return ChatFormatting.BLACK;
        }
        return values()[this.ordinal() + 1];
    }

    public boolean isFancyStyling() {
        return this.fancyStyling;
    }

    public boolean isColor() {
        return !this.fancyStyling && this != RESET;
    }

    public String getFriendlyName() {
        return WordUtils.capitalizeFully(this.name().toLowerCase(Locale.ROOT).replace("_", " "));
    }

    public String toString() {
        return this.controlString;
    }

    @Nullable
    public static String getTextWithoutFormattingCodes(@Nullable String text) {
        return text == null ? null : FORMATTING_CODE_PATTERN.matcher(text).replaceAll("");
    }
}