package de.waterdu.aquagyms;

import com.pixelmonmod.pixelmon.api.battles.BattleResults;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.helper.FileHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Timestamp;

public class Logger {

    private Logger() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void log(LivingEntity leader, Player challenger, BattleResults challengerResults) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(FileHelper.LOG_FILE, true));
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
            boolean npc = leader instanceof NPCTrainer;
            pw.println(timestamp + "," + (npc ? "NPC" : leader.getName()) + "," +
                    (npc ? "n/a" : leader.getUUID()) + "," + challenger.getName() + "," + challenger.getUUID() + "," +
                    (challengerResults == BattleResults.VICTORY ? "DEFEAT" : (challengerResults == BattleResults.DEFEAT || challengerResults == BattleResults.FLEE ? "VICTORY" : "DRAW")));
            pw.close();
        } catch(Exception ignored) { }
    }
}