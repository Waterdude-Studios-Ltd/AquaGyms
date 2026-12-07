package de.waterdu.aquagyms.gym.queue;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.ui.api.Button;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class QueueData {

    private UUID player;
    private String name;
    private GymData data;

    public ServerPlayer getPlayerEntity() {
        return PlayerHelper.getPlayerForUUID(this.player);
    }

    public Button.Builder getButton(int ordinal, int index) {
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        return Button.builder()
                .name(ChatFormatting.AQUA + this.name)
                .loreLines(r + Config.format("inQueue", TextHelper.getCounter(ordinal + 1)))
                .loreLines(r + this.data.getVenueName())
                .blankLoreLine()
                .loreLines(r + ChatFormatting.DARK_GRAY + Config.format("challengeChallengerButton").prepend(ChatFormatting.DARK_GRAY))
                .loreLines(r + ChatFormatting.DARK_GRAY + Config.format("kickFromQueueButton").prepend(ChatFormatting.DARK_GRAY))
                .item(PlayerHelper.getSkull(this.player))
                .index(index);
    }
}
