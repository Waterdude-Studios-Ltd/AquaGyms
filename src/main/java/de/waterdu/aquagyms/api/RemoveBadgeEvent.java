package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;

@Getter
public class RemoveBadgeEvent implements EventPayload, Cancellable {

    private boolean cancelled = false;

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of who's badge was taken. */
    private final GymData badge;

    public RemoveBadgeEvent(Player player, GymData badge) {
        this.player = player;
        this.badge = badge;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.REMOVE_BADGE;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public boolean cancelled() {
        return this.cancelled;
    }
}
