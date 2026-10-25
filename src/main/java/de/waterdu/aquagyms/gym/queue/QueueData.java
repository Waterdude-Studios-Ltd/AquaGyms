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

    public Button getButton(int ordinal, int index) {
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        return Button.of(ChatFormatting.AQUA + this.name,
                r + Config.format("inQueue", TextHelper.getCounter(ordinal + 1)) + "\n" +
                r + this.data.getVenueName() + "\n\n" +
                r + ChatFormatting.DARK_GRAY + Config.format("challengeChallengerButton").prepend(ChatFormatting.DARK_GRAY) + "\n" +
                r + ChatFormatting.DARK_GRAY + Config.format("kickFromQueueButton").prepend(ChatFormatting.DARK_GRAY),
                PlayerHelper.getSkull(this.player), index).build();
    }
}
