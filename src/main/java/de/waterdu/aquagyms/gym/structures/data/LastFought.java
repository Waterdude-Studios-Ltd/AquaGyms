package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.file.Player;

import java.util.UUID;

public class LastFought {

    public UUID player;
    public long time;

    public LastFought() {}

    public LastFought(Player player) {
        this.player = player.getUUID();
        this.time = System.currentTimeMillis();
    }

    public boolean expired(GymData data) {
        return System.currentTimeMillis() >= this.time + data.cooldown();
    }

    public UUID player() {
        return this.player;
    }

    public long time() {
        return this.time;
    }
}
