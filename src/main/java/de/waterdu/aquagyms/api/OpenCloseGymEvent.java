package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Event;

@Getter
public class OpenCloseGymEvent extends Event {

    /** The {@link ServerPlayer} who is the leader who opened/closed their gyms. */
    private final ServerPlayer leader;

    /** The {@link Player} object representing the leader. */
    private final Player player;

    public OpenCloseGymEvent(ServerPlayer leader, Player player) {
        this.leader = leader;
        this.player = player;
    }
}
