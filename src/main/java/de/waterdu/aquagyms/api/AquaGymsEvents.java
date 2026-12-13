package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.mod.wrapper.modloader.event.UEvent;
import de.waterdu.atlantis.util.config.Key;
import de.waterdu.atlantis.util.java.ExceptionUtils;

/**
 * AquaGyms' events. Listen with {@code Mods.modLoader().event(AquaGymsEvents.ADD_BADGE).listen(...)}; returning anything
 * other than {@code InteractionResult.PASS} from a listener cancels a cancellable event.
 */
public final class AquaGymsEvents {

    public static final Key<UEvent<AddBadgeEvent>> ADD_BADGE = Key.of(AquaGyms.ID, "event/add_badge");
    public static final Key<UEvent<AddChallengeEvent>> ADD_CHALLENGE = Key.of(AquaGyms.ID, "event/add_challenge");
    public static final Key<UEvent<AddLeaderEvent>> ADD_LEADER = Key.of(AquaGyms.ID, "event/add_leader");
    public static final Key<UEvent<CancelChallengeEvent>> CANCEL_CHALLENGE = Key.of(AquaGyms.ID, "event/cancel_challenge");
    public static final Key<UEvent<EndBattleEvent>> END_BATTLE = Key.of(AquaGyms.ID, "event/end_battle");
    public static final Key<UEvent<JoinQueueEvent>> JOIN_QUEUE = Key.of(AquaGyms.ID, "event/join_queue");
    public static final Key<UEvent<LeaveQueueEvent>> LEAVE_QUEUE = Key.of(AquaGyms.ID, "event/leave_queue");
    public static final Key<UEvent<OpenCloseGymEvent>> OPEN_CLOSE_GYM = Key.of(AquaGyms.ID, "event/open_close_gym");
    public static final Key<UEvent<RemoveBadgeEvent>> REMOVE_BADGE = Key.of(AquaGyms.ID, "event/remove_badge");
    public static final Key<UEvent<RemoveLeaderEvent>> REMOVE_LEADER = Key.of(AquaGyms.ID, "event/remove_leader");
    public static final Key<UEvent<StartBattleEvent>> START_BATTLE = Key.of(AquaGyms.ID, "event/start_battle");

    /**
     * Fires the event, returning whether a listener cancelled it.
     */
    @SuppressWarnings("unchecked")
    public static <E extends EventPayload> boolean post(E event) {
        var payload = Mods.modLoader().event((Key<UEvent<E>>) event.type()).emit(event);
        return payload instanceof Cancellable cancellable && cancellable.cancelled();
    }

    private AquaGymsEvents() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }
}
