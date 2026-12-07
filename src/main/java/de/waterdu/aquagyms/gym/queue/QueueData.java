package de.waterdu.aquagyms.gym.queue;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.file.AtlantisData;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.server.ServerUtils;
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
        return ServerUtils.player(this.player).orElse(null);
    }

    public Button.Builder getButton(int ordinal, int index) {
        String r = "<reset><gray>";
        return Button.builder()
                .name("<aqua>" + this.name)
                .loreLines(r + Config.format("inQueue", TextHelper.getCounter(ordinal + 1)))
                .loreLines(r + this.data.getVenueName())
                .blankLoreLine()
                .loreLines(r + "<dark_gray>" + Config.format("challengeChallengerButton").prepend("<dark_gray>"))
                .loreLines(r + "<dark_gray>" + Config.format("kickFromQueueButton").prepend("<dark_gray>"))
                .item(AtlantisData.headItem(this.player))
                .index(index);
    }
}
