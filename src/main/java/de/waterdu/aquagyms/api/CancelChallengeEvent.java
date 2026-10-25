package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.queue.Challenge;
import lombok.Getter;
import net.minecraftforge.eventbus.api.Event;

@Getter
public class CancelChallengeEvent extends Event {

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
}
