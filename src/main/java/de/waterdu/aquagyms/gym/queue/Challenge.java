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

    public ServerPlayer getLeaderPlayer() {
        return ServerUtils.player(this.leader).orElse(null);
    }

    public ServerPlayer getChallengerPlayer() {
        return ServerUtils.player(this.challenger).orElse(null);
    }

    public String getChallengerPlayerName() {
        return this.challengerName;
    }

    public GymData getGymData() {
        return Gyms.getData(this.gym);
    }

    public Player getLeaderPlayerObject() {
        return this.getGymData().getLeaderPlayerObject(this.leader);
    }

    public boolean canBeAccepted() {
        if (this.leader != null) {
            if (this.getLeaderPlayer() != null && Mods.pokemon().isInBattle(this.getLeaderPlayer())) {
                return false;
            }
        } else {
            if (this.getGymData().isNPCInBattle()) {
                return false;
            }
        }
        var challenger = this.getChallengerPlayer();
        return challenger != null && !Mods.pokemon().isInBattle(challenger);
    }

    public Button.Builder getButton(int index) {
        var r = "<reset><gray>";
        return Button.builder()
                .name("<aqua>" + this.challengerName)
                .loreLines(r + Config.format("inChallenger"))
                .loreLines(r + this.getGymData().getVenueName())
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
