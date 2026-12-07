package de.waterdu.aquagyms.gym.queue;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.Button;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
public class Challenge {

    private UUID leader;
    private String leaderName;
    private String gym;
    private UUID challenger;
    private String challengerName;

    private long createdAt = System.currentTimeMillis();

    public Challenge(UUID leader, String leaderName, String gym, UUID challenger, String challengerName) {
        this.leader = leader;
        this.leaderName = leaderName;
        this.gym = gym;
        this.challenger = challenger;
        this.challengerName = challengerName;
    }

    public ServerPlayer getLeaderPlayer() {
        return PlayerHelper.getPlayerForUUID(this.leader);
    }

    public ServerPlayer getChallengerPlayer() {
        return PlayerHelper.getPlayerForUUID(this.challenger);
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
        ServerPlayer challenger = this.getChallengerPlayer();
        return challenger != null && !Mods.pokemon().isInBattle(challenger);
    }

    public Button.Builder getButton(int index) {
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        return Button.builder()
                .name(ChatFormatting.AQUA + this.challengerName)
                .loreLines(r + Config.format("inChallenger"))
                .loreLines(r + this.getGymData().getVenueName())
                .blankLoreLine()
                .loreLines(r + Config.format("acceptChallengeButton").prepend(ChatFormatting.DARK_GRAY))
                .loreLines(r + Config.format("declineChallengeButton").prepend(ChatFormatting.DARK_GRAY))
                .item(PlayerHelper.getSkull(this.challenger))
                .index(index);
    }
}
