package de.waterdu.aquagyms.gym.queue;

import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class DelayedChallenge {

    private long time;
    private Challenge challenge;
    private List<? extends UPokemon<?>> challengerTeam;
    private boolean npc;
}
