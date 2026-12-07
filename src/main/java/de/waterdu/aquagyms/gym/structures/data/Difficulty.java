package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
public class Difficulty {

    public UUID uuid;
    public Text name;
    public ChatFormatting color;
    public int winsForReward = 15;

    public Difficulty(String name, ChatFormatting color) {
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
        Settings config = Config.settings();
        return e4 ? config.getE4Difficulties().indexOf(this) : config.getDifficulties().indexOf(this);
    }

    public Text getFormattedName() {
        return this.name.prepend(this.color);
    }
}
