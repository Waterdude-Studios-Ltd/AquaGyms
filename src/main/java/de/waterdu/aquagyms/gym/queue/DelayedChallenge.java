package de.waterdu.aquagyms.gym.queue;

import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DelayedChallenge {

    private long time;
    private Challenge challenge;
    private Pokemon[] challengerTeam;
    private boolean npc;
}
