package de.waterdu.aquagyms.gym.rewards;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.text.Text;

/**
 * A badge that a player won.
 *
 * @param gymId the ID of the gym data that gave the badge
 * @param leaderName the name of the leader who gave the badge
 * @param obtainedAt the time the player won the badge, in milliseconds since the epoch
 * @param teamUsed the Pokémon that the player used to win the badge
 */
public record Badge(String gymId, String leaderName, long obtainedAt, String teamUsed) {

    public Badge(GymData data, String leaderName, String teamUsed) {
        this(data.id(), leaderName, System.currentTimeMillis(), teamUsed);
    }

    /**
     * @return the gym data that gave the badge, or {@code null} if it does not exist
     */
    public GymData gymData() {
        return Gyms.data(this.gymId);
    }

    public boolean isFor(GymData data) {
        return this.gymId.equals(data.id());
    }

    public Text obtainedAtText() {
        return TimeHelper.epochTimeToString(this.obtainedAt);
    }

    public Button button(int index) {
        var data = this.gymData();
        return Button.builder()
                .name(data.badgeName())
                .lore(data.itemLore(this))
                .item(data.generateBadge())
                .index(index)
                .build();
    }
}
