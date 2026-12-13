package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.text.Text;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class TimeHelper {

    private TimeHelper() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static Text millisecondsToHoursAndMinutes(long time) {
        var hours = time / 3600000;
        time = time - (hours * 3600000);
        var minutes = time / 60000;
        return Text.of((hours > 0 ? (hours + " " +
                (hours == 1 ? Config.format("hour") : Config.format("hours")) + " "): "") + minutes + " " +
                (minutes == 1 ? Config.format("minute") : Config.format("minutes")) + " ");
    }

    public static Text epochTimeToString(long time) {
        var dtf = DateTimeFormatter.ofPattern(Config.format("dateTimeFormat").get());
        var date = LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault());
        return Text.of(dtf.format(date));
    }
}
