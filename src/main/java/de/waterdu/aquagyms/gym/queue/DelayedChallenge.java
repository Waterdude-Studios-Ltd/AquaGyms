package de.waterdu.aquagyms.gym.queue;

import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;

import java.util.List;

public class DelayedChallenge {

    private long time;
    private Challenge challenge;
    private List<? extends UPokemon<?>> challengerTeam;
    private boolean npc;

    public DelayedChallenge(long time, Challenge challenge, List<? extends UPokemon<?>> challengerTeam, boolean npc) {
        this.time = time;
        this.challenge = challenge;
        this.challengerTeam = challengerTeam;
        this.npc = npc;
    }

    public long time() {
        return this.time;
    }

    public Challenge challenge() {
        return this.challenge;
    }

    public List<? extends UPokemon<?>> challengerTeam() {
        return this.challengerTeam;
    }

    public boolean isNpc() {
        return this.npc;
    }
}
