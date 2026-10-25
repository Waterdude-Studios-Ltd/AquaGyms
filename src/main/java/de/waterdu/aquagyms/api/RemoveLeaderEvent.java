package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraftforge.eventbus.api.Event;

@Getter
public class RemoveLeaderEvent extends Event {

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of which the player is no longer a leader of. */
    private final GymData data;

    public RemoveLeaderEvent(Player player, GymData data) {
        this.player = player;
        this.data = data;
    }
}