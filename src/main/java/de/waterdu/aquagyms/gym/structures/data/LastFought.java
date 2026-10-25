package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.file.Player;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LastFought {

    public UUID player;
    public long time;

    public LastFought(Player player) {
        this.player = player.getUUID();
        this.time = System.currentTimeMillis();
    }

    public boolean expired(GymData data) {
        return System.currentTimeMillis() >= this.time + data.getCooldown();
    }
}
