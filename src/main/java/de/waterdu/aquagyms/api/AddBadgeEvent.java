package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import net.minecraft.server.level.ServerPlayer;

public final class AddBadgeEvent implements EventPayload, Cancellable {

    private boolean cancelled = false;

    /** The {@link ServerPlayer} who received the badge. */
    private final ServerPlayer entity;

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of who's badge was given. */
    private final GymData badge;

    /** The grantor of the badge. */
    private String grantor;

    public AddBadgeEvent(ServerPlayer entity, Player player, GymData badge, String grantor) {
        this.entity = entity;
        this.player = player;
        this.badge = badge;
        this.grantor = grantor;
    }

    public void setGrantor(String grantor) {
        this.grantor = grantor;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.ADD_BADGE;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public boolean cancelled() {
        return this.cancelled;
    }

    public String grantor() {
        return this.grantor;
    }
}
