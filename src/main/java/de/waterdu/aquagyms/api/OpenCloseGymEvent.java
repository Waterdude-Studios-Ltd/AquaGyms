package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;

@Getter
public class OpenCloseGymEvent implements EventPayload {

    /** The {@link ServerPlayer} who is the leader who opened/closed their gyms. */
    private final ServerPlayer leader;

    /** The {@link Player} object representing the leader. */
    private final Player player;

    public OpenCloseGymEvent(ServerPlayer leader, Player player) {
        this.leader = leader;
        this.player = player;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.OPEN_CLOSE_GYM;
    }
}
