package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

@Getter
@Cancelable
public class AddChallengeEvent extends Event {

    /** The {@link ServerPlayer} who is the challenger. */
    private final ServerPlayer challenger;

    /** The {@link ServerPlayer} who is the leader. */
    private final ServerPlayer leader;

    /** The {@link GymData} the player queued for. */
    private final GymData gymData;

    public AddChallengeEvent(ServerPlayer challenger, ServerPlayer leader, GymData gymData) {
        this.challenger = challenger;
        this.leader = leader;
        this.gymData = gymData;
    }
}
