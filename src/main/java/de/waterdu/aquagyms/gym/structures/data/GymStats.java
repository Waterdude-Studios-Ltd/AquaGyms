package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.atlantis.ui.api.Button;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.world.item.Items;

@Getter
@Setter
@NoArgsConstructor
public class GymStats {

    private int winsNPC = 0;
    private int lossesNPC = 0;
    private int drawsNPC = 0;
    private int winsPlayer = 0;
    private int lossesPlayer = 0;
    private int drawsPlayer = 0;
    private int abnormalsNPC = 0;
    private int abnormalsPlayer = 0;
    private int queuesNPC = 0;
    private int queuesPlayer = 0;
    private int matchesNPC = 0;
    private int matchesPlayer = 0;
    
    public void addWin(boolean npc) {
        if (npc) {
            this.winsNPC++;
        } else {
            this.winsPlayer++;
        }
    }

    public void addDraw(boolean npc) {
        if (npc) {
            this.drawsNPC++;
        } else {
            this.drawsPlayer++;
        }
    }

    public void addLoss(boolean npc) {
        if (npc) {
            this.lossesNPC++;
        } else {
            this.lossesPlayer++;
        }
    }

    public void addQueue(boolean npc) {
        if (npc) {
            this.queuesNPC++;
        } else {
            this.queuesPlayer++;
        }
    }

    public void addMatch(boolean npc) {
        if (npc) {
            this.matchesNPC++;
        } else {
            this.matchesPlayer++;
        }
    }

    public void addAbnormal(boolean npc) {
        if (npc) {
            this.abnormalsNPC++;
        } else {
            this.abnormalsPlayer++;
        }
    }
    
    public void reset() {
        this.winsNPC = 0;
        this.lossesNPC = 0;
        this.drawsNPC = 0;
        this.winsPlayer = 0;
        this.lossesPlayer = 0;
        this.drawsPlayer = 0;
        this.queuesNPC = 0;
        this.queuesPlayer = 0;
        this.matchesNPC = 0;
        this.matchesPlayer = 0;
        this.abnormalsNPC = 0;
        this.abnormalsPlayer = 0;
    }
    
    public Button.Builder getButton(int index) {
        return Button.builder()
                .index(index)
                .item(Items.END_CRYSTAL)
                .name("<gold>Stats")
                .loreLine("<gray>NPC Wins: <white>" + this.winsNPC)
                .loreLine("<gray>NPC Draws: <white>" + this.drawsNPC)
                .loreLine("<gray>NPC Losses: <white>" + this.lossesNPC)
                .loreLine("<gray>NPC Queues: <white>" + this.queuesNPC)
                .loreLine("<gray>NPC Matches: <white>" + this.matchesNPC)
                .loreLine("<gray>NPC Abnormals: <white>" + this.abnormalsNPC)
                .loreLine("<gray>Player Wins: <white>" + this.winsPlayer)
                .loreLine("<gray>Player Draws: <white>" + this.drawsPlayer)
                .loreLine("<gray>Player Losses: <white>" + this.lossesPlayer)
                .loreLine("<gray>Player Queues: <white>" + this.queuesPlayer)
                .loreLine("<gray>Player Matches: <white>" + this.matchesPlayer)
                .loreLine("<gray>Player Abnormals: <white>" + this.abnormalsPlayer)
                .loreLine("<dark_gray>Shift click to reset stats");
    }
}
