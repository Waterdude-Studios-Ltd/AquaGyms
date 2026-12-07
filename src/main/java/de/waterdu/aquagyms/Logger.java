package de.waterdu.aquagyms;

import de.waterdu.aquagyms.gym.GymResult;
import de.waterdu.aquagyms.helper.FileHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.UUID;

public class Logger {

    private Logger() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void log(Component leaderName, UUID leader, boolean npc, ServerPlayer challenger, GymResult challengerResults) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FileHelper.LOG_FILE, true))) {
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
            pw.println(timestamp + "," + (npc ? "NPC" : leaderName.getString()) + "," +
                    (npc ? "n/a" : leader) + "," + challenger.getName().getString() + "," + challenger.getUUID() + "," +
                    (challengerResults == GymResult.VICTORY ? "DEFEAT" : (challengerResults == GymResult.DEFEAT || challengerResults == GymResult.FLEE ? "VICTORY" : "DRAW")));
        } catch (Exception ignored) { }
    }
}
