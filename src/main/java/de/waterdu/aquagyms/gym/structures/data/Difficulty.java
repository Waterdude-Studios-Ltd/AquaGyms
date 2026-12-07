package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.util.text.Text;

import java.util.UUID;

public class Difficulty {

    public UUID uuid;
    public Text name;
    public String color;
    public int winsForReward = 15;

    public Difficulty() {}

    public Difficulty(String name, String color) {
        this.uuid = UUID.randomUUID();
        this.name = Text.Immutable.of(name);
        this.color = color;
    }

    public Text getName() {
        return this.name.immutable();
    }

    public UUID getUuid() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID();
            AquaGyms.CONFIG.save(Settings.class);
        }
        return this.uuid;
    }

    public int getOrdinal(boolean e4) {
        var config = Config.settings();
        return e4 ? config.e4Difficulties().indexOf(this) : config.difficulties().indexOf(this);
    }

    public Text getFormattedName() {
        return this.name.prepend(this.color);
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String color() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int winsForReward() {
        return this.winsForReward;
    }

    public void setWinsForReward(int winsForReward) {
        this.winsForReward = winsForReward;
    }
}
