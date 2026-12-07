package de.waterdu.aquagyms.gym.rewards;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.text.Text;

public class Badge {

    private String serializedBadge = null;
    private String gymID = null;
    private GymData gymData = null;
    private Text leaderName = null;
    private long obtainedAt;
    private Text obtainedAtStr = null;
    private Text teamUsed = Text.empty();

    public Badge(String serializedBadge) {
        this.serializedBadge = serializedBadge;
    }

    public Badge(GymData data, String leaderName, String teamUsed) {
        this.gymID = data.getID();
        this.gymData = data;
        this.leaderName = Text.of(leaderName);
        this.obtainedAt = System.currentTimeMillis();
        this.obtainedAtStr = TimeHelper.epochTimeToString(this.obtainedAt);
        this.teamUsed = Text.of(teamUsed);
    }

    public Badge(GymData data, String leaderName, String[] teamUsed, long obtainedAt) {
        this.gymID = data.getID();
        this.gymData = data;
        this.leaderName = Text.of(leaderName);
        this.obtainedAt = obtainedAt;
        this.obtainedAtStr = TimeHelper.epochTimeToString(this.obtainedAt);
        var builder = new StringBuilder();
        for (var pokemon : teamUsed) {
            if (builder.length() != 0) {
                builder.append("&7 - ");
            }
            builder.append("&f").append(pokemon);
        }
        this.teamUsed = Text.of(builder.toString());
    }

    public String serialize() {
        if (this.gymID != null) {
            this.serializedBadge = this.gymID + "\n" + this.leaderName + "\n" + this.obtainedAt + "\n" + this.teamUsed;
        }
        return this.serializedBadge;
    }

    public boolean deserialize() {
        try {
            if (this.serializedBadge != null && this.gymData == null) {
                var strs = this.serializedBadge.split("\n");
                this.gymID = strs[0];
                this.gymData = Gyms.getData(this.gymID);
                this.leaderName = Text.of(strs.length > 1 ? strs[1] : "?");
                this.obtainedAt = strs.length > 2 ? Long.parseLong(strs[2]) : System.currentTimeMillis();
                this.obtainedAtStr = TimeHelper.epochTimeToString(this.obtainedAt);
                this.teamUsed = Text.of(strs.length > 3 ? strs[3] : "?");
            }
        } catch (Exception e) {
            return false;
        }
        return this.gymData != null;
    }

    public Button getBadgeButton(int index) {
        return Button.builder()
                .name(this.gymData().getBadgeName())
                .loreLines(this.gymData().getItemLore(this))
                .item(this.gymData().generateBadge())
                .index(index)
                .build();
    }

    @Override
    public boolean equals(Object obj) {
        this.deserialize();
        if (obj instanceof Badge) {
            var badge = (Badge) obj;
            return this.gymID.equals(badge.gymID);
        } else if (obj instanceof String) {
            var string = (String) obj;
            return this.gymID.equals(string);
        } else if (obj instanceof GymData) {
            var data = (GymData) obj;
            return this.gymID.equals(data.getID());
        }
        return false;
    }

    public GymData gymData() {
        return this.gymData;
    }

    public Text leaderName() {
        return this.leaderName;
    }

    public Text obtainedAtStr() {
        return this.obtainedAtStr;
    }

    public Text teamUsed() {
        return this.teamUsed;
    }
}
