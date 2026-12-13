package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;

/**
 * Fires when a challenge is cancelled.
 *
 * @param challenge the challenge
 * @param byLeader {@code true} if the leader cancelled the challenge. Then the challenge goes back into the queue.
 */
public record CancelChallengeEvent(Challenge challenge, boolean byLeader) implements EventPayload {

    @Override
    public Key<?> type() {
        return AquaGymsEvents.CANCEL_CHALLENGE;
    }
}
