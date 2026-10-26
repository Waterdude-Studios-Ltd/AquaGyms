package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;

@Getter
public class CancelChallengeEvent implements EventPayload {

    /** The {@link Challenge} which got cancelled. */
    private final Challenge challenge;

    /** Whether the source of the cancellation was the leader, and as such,
     *  whether the challenge was re-added to the queue.
     */
    private final boolean isLeader;

    public CancelChallengeEvent(Challenge challenge, boolean isLeader) {
        this.challenge = challenge;
        this.isLeader = isLeader;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.CANCEL_CHALLENGE;
    }
}
