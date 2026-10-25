package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

@Getter
@Cancelable
public class JoinQueueEvent extends Event {

    /** The {@link ServerPlayer} that joined the queue. */
    private final ServerPlayer player;

    /** The {@link GymData} the player queued for. */
    private final GymData gymData;

    /** The reason shown to the player as to why they couldn't queue.
     *  Cancels the event. */
    private String errorMessage;

    public JoinQueueEvent(ServerPlayer player, GymData gymData) {
        this.player = player;
        this.gymData = gymData;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        this.setCanceled(true);
    }
}
