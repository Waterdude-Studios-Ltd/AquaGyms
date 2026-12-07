package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.text.Text;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class TextHelper {

    public static final String START = "<gray>";
    public static final String NEWLINE = "\n<reset><gray>";

    private TextHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    /**
     * @param text text with color codes or formatting tags
     * @return the text without its color codes and formatting tags
     */
    public static String plain(String text) {
        return Text.of(text).compile(false).getString();
    }

    public static MutableComponent createCommandExecuteComponent(String... args) {
        MutableComponent tcs = null;
        for (int i = 0; i < args.length; i+=2) {
            MutableComponent newTcs = Text.of(args[i]).compile();
            if (!args[i+1].isEmpty()) {
                Style s = Style.EMPTY;
                ClickEvent ce = new ClickEvent(ClickEvent.Action.RUN_COMMAND, args[i+1]);
                s = s.withClickEvent(ce);
                newTcs.setStyle(s);
            }
            if (tcs == null) {
                tcs = newTcs;
            } else {
                tcs = tcs.append(newTcs);
            }
        }
        return tcs;
    }

    public static String getCounter(int i) {
        int count = i % 10;
        switch (count) {
            case 1:
                return i + Config.format("st").get();
            case 2:
                return i + Config.format("nd").get();
            case 3:
                return i + Config.format("rd").get();
            default:
                return i + Config.format("th").get();
        }
    }
}

