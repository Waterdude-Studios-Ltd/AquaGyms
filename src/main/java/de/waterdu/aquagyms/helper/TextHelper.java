package de.waterdu.aquagyms.helper;

import com.google.common.collect.Maps;
import com.pixelmonmod.pixelmon.api.pokemon.stats.BattleStatsType;
import com.pixelmonmod.pixelmon.api.pokemon.stats.IStatStore;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Map;

public class TextHelper {

    public static final String START = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
    public static final String NEWLINE = "\n" + ChatFormatting.RESET + "" + ChatFormatting.GRAY;

    private TextHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static MutableComponent createCommandExecuteComponent(String... args) {
        MutableComponent tcs = null;
        for(int i = 0; i < args.length; i+=2) {
            MutableComponent newTcs = Text.of(args[i]).compile();
            if(!args[i+1].isEmpty()) {
                Style s = Style.EMPTY;
                ClickEvent ce = new ClickEvent(ClickEvent.Action.RUN_COMMAND, args[i+1]);
                s = s.withClickEvent(ce);
                newTcs.setStyle(s);
            }
            if(tcs == null) {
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

    private static final Map<BattleStatsType, String> STAT_NAMES = Maps.newEnumMap(BattleStatsType.class);
    private static final Map<String, BattleStatsType> STAT_NAMES_INVERSE = Maps.newHashMap();
    static {
        TextHelper.STAT_NAMES.put(BattleStatsType.HP, "HP");
        TextHelper.STAT_NAMES.put(BattleStatsType.ATTACK, "Atk");
        TextHelper.STAT_NAMES.put(BattleStatsType.DEFENSE, "Def");
        TextHelper.STAT_NAMES.put(BattleStatsType.SPECIAL_ATTACK, "SpA");
        TextHelper.STAT_NAMES.put(BattleStatsType.SPECIAL_DEFENSE, "SpD");
        TextHelper.STAT_NAMES.put(BattleStatsType.SPEED, "Spe");

        TextHelper.STAT_NAMES_INVERSE.put("HP", BattleStatsType.HP);
        TextHelper.STAT_NAMES_INVERSE.put("Atk", BattleStatsType.ATTACK);
        TextHelper.STAT_NAMES_INVERSE.put("Def", BattleStatsType.DEFENSE);
        TextHelper.STAT_NAMES_INVERSE.put("SpA", BattleStatsType.SPECIAL_ATTACK);
        TextHelper.STAT_NAMES_INVERSE.put("SpD", BattleStatsType.SPECIAL_DEFENSE);
        TextHelper.STAT_NAMES_INVERSE.put("Spe", BattleStatsType.SPEED);
    }

    public static String concatenateStats(IStatStore stats, String delimiter) {
        StringBuilder builder = new StringBuilder();
        for(BattleStatsType stat : BattleStatsType.EV_IV_STATS) {
            if(builder.length() > 0) {
                builder.append(delimiter);
            }
            builder.append(stats.getStat(stat)).append(" ").append(TextHelper.STAT_NAMES.get(stat));
        }
        return builder.toString();
    }

    public static BattleStatsType getStat(String name) {
        return TextHelper.STAT_NAMES_INVERSE.get(name);
    }
}

