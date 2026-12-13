package de.waterdu.aquagyms.gym.queue;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.file.AtlantisData;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * A challenge that a leader accepted from the queue.
 *
 * @param leader the UUID of the leader, or {@code null} for an NPC leader
 * @param leaderName the name of the leader
 * @param gymId the ID of the gym data
 * @param challenger the UUID of the challenger
 * @param challengerName the name of the challenger
 * @param createdAt the time the challenge was made, in milliseconds since the epoch
 */
public record Challenge(UUID leader, String leaderName, String gymId, UUID challenger, String challengerName, long createdAt) {

    public Challenge(UUID leader, String leaderName, String gymId, UUID challenger, String challengerName) {
        this(leader, leaderName, gymId, challenger, challengerName, System.currentTimeMillis());
    }

    public ServerPlayer leaderPlayer() {
        return ServerUtils.player(this.leader).orElse(null);
    }

    public ServerPlayer challengerPlayer() {
        return ServerUtils.player(this.challenger).orElse(null);
    }

    public GymData gymData() {
        return Gyms.data(this.gymId);
    }

    public Player leaderPlayerObject() {
        return this.gymData().leaderPlayerObject(this.leader);
    }

    public boolean canBeAccepted() {
        if (this.leader != null) {
            if (this.leaderPlayer() != null && Mods.pokemon().isInBattle(this.leaderPlayer())) {
                return false;
            }
        } else {
            if (this.gymData().isNpcInBattle()) {
                return false;
            }
        }
        var challenger = this.challengerPlayer();
        return challenger != null && !Mods.pokemon().isInBattle(challenger);
    }

    public Button.Builder button(int index) {
        var r = "<reset><gray>";
        return Button.builder()
                .name("<aqua>" + this.challengerName)
                .loreLines(r + Config.format("inChallenger"))
                .loreLines(r + this.gymData().venueName())
                .blankLoreLine()
                .loreLines(r + Config.format("acceptChallengeButton").prepend("<dark_gray>"))
                .loreLines(r + Config.format("declineChallengeButton").prepend("<dark_gray>"))
                .item(AtlantisData.headItem(this.challenger))
                .index(index);
    }
}
