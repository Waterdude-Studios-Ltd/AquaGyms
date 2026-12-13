package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.file.Player;

import java.util.UUID;

/**
 * The last battle of a player against a gym, for the cooldown.
 *
 * @param player the UUID of the player
 * @param time the time of the battle, in milliseconds since the epoch
 */
public record LastFought(UUID player, long time) {

    public LastFought(Player player) {
        this(player.uuid(), System.currentTimeMillis());
    }

    public boolean expired(GymData data) {
        return System.currentTimeMillis() >= this.time + data.cooldown();
    }
}
