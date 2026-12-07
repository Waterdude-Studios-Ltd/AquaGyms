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

public class Challenge {

    private UUID leader;
    private String leaderName;
    private String gym;
    private UUID challenger;
    private String challengerName;

    private long createdAt = System.currentTimeMillis();

    public Challenge() {}

    public Challenge(UUID leader, String leaderName, String gym, UUID challenger, String challengerName) {
        this.leader = leader;
        this.leaderName = leaderName;
        this.gym = gym;
        this.challenger = challenger;
        this.challengerName = challengerName;
    }

    public ServerPlayer leaderPlayer() {
        return ServerUtils.player(this.leader).orElse(null);
    }

    public ServerPlayer challengerPlayer() {
        return ServerUtils.player(this.challenger).orElse(null);
    }

    public String challengerPlayerName() {
        return this.challengerName;
    }

    public GymData gymData() {
        return Gyms.data(this.gym);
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
            if (this.gymData().isNPCInBattle()) {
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

    public UUID leader() {
        return this.leader;
    }

    public String leaderName() {
        return this.leaderName;
    }

    public UUID challenger() {
        return this.challenger;
    }

    public long createdAt() {
        return this.createdAt;
    }
}
