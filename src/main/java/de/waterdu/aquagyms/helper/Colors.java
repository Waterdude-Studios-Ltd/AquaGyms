package de.waterdu.aquagyms.helper;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.apache.commons.lang3.text.WordUtils;

import java.util.List;
import java.util.Locale;

/**
 * Works with colors that are stored as MiniMessage color tags, such as {@code <light_purple>}. The editor offers the 16
 * named colors, and shows each one as wool.
 */
public final class Colors {

    private static final List<NamedColor> NAMED = List.of(
            new NamedColor("black", Blocks.BLACK_WOOL),
            new NamedColor("dark_blue", Blocks.BLUE_WOOL),
            new NamedColor("dark_green", Blocks.GREEN_WOOL),
            new NamedColor("dark_aqua", Blocks.CYAN_WOOL),
            new NamedColor("dark_red", Blocks.RED_WOOL),
            new NamedColor("dark_purple", Blocks.PURPLE_WOOL),
            new NamedColor("gold", Blocks.ORANGE_WOOL),
            new NamedColor("gray", Blocks.LIGHT_GRAY_WOOL),
            new NamedColor("dark_gray", Blocks.GRAY_WOOL),
            new NamedColor("blue", Blocks.BLUE_WOOL),
            new NamedColor("green", Blocks.LIME_WOOL),
            new NamedColor("aqua", Blocks.LIGHT_BLUE_WOOL),
            new NamedColor("red", Blocks.RED_WOOL),
            new NamedColor("light_purple", Blocks.MAGENTA_WOOL),
            new NamedColor("yellow", Blocks.YELLOW_WOOL),
            new NamedColor("white", Blocks.WHITE_WOOL)
    );

    private Colors() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    /**
     * @return the tags of the 16 named colors, in the order of the editor
     */
    public static List<String> named() {
        return NAMED.stream().map(NamedColor::tag).toList();
    }

    /**
     * @param tag a color tag
     * @return the name of a named color, such as {@code Light Purple}, or the tag of any other color
     */
    public static String friendlyName(String tag) {
        var color = Colors.find(tag);
        if (color == null) {
            return tag;
        }

        return WordUtils.capitalizeFully(color.name().replace("_", " "));
    }

    /**
     * @param tag a color tag
     * @return the tag of the next named color, after white the first one, and for any other color the first one
     */
    public static String next(String tag) {
        var color = Colors.find(tag);
        var index = color == null ? -1 : NAMED.indexOf(color);
        return NAMED.get((index + 1) % NAMED.size()).tag();
    }

    /**
     * @param tag a color tag
     * @return the wool of a named color, or white wool for any other color
     */
    public static Block wool(String tag) {
        var color = Colors.find(tag);
        return color == null ? Blocks.WHITE_WOOL : color.wool();
    }

    private static NamedColor find(String tag) {
        if (tag == null) {
            return null;
        }

        var name = tag.toLowerCase(Locale.ROOT);
        for (var color : NAMED) {
            if (color.tag().equals(name)) {
                return color;
            }
        }

        return null;
    }

    private record NamedColor(String name, Block wool) {

        private String tag() {
            return "<" + this.name + ">";
        }
    }
}
