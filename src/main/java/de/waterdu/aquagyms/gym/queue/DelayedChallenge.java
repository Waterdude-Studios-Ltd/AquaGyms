package de.waterdu.aquagyms.gym.queue;

import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;

import java.util.List;

/**
 * A challenge that starts after a delay.
 *
 * @param time the time that the delay started, in milliseconds since the epoch
 * @param challenge the challenge
 * @param challengerTeam the team of the challenger
 * @param npc {@code true} if the leader is an NPC
 */
public record DelayedChallenge(long time, Challenge challenge, List<? extends UPokemon<?>> challengerTeam, boolean npc) {}
