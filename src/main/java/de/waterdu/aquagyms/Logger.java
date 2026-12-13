package de.waterdu.aquagyms;

import de.waterdu.aquagyms.gym.GymResult;
import de.waterdu.aquagyms.helper.FileHelper;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.UUID;

public final class Logger {

    private Logger() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static void log(Component leaderName, UUID leader, boolean npc, ServerPlayer challenger, GymResult challengerResults) {
        try (var pw = new PrintWriter(new FileWriter(FileHelper.LOG_FILE, true))) {
            var timestamp = new Timestamp(System.currentTimeMillis());
            pw.println(timestamp + "," + (npc ? "NPC" : leaderName.getString()) + "," +
                    (npc ? "n/a" : leader) + "," + challenger.getName().getString() + "," + challenger.getUUID() + "," +
                    (challengerResults == GymResult.VICTORY ? "DEFEAT" : (challengerResults == GymResult.DEFEAT || challengerResults == GymResult.FLEE ? "VICTORY" : "DRAW")));
        } catch (Exception ignored) { }
    }
}
