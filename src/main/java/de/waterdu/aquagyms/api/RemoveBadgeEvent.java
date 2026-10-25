package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

@Getter
@Cancelable
public class RemoveBadgeEvent extends Event {

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of who's badge was taken. */
    private final GymData badge;

    public RemoveBadgeEvent(Player player, GymData badge) {
        this.player = player;
        this.badge = badge;
    }
}