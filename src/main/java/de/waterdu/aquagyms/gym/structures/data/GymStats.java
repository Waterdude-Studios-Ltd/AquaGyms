package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.atlantis.ui.api.Button;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.ChatFormatting;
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
    
    public Button getButton(int index) {
        return Button.builder()
                .index(index)
                .item(Items.END_CRYSTAL)
                .name(ChatFormatting.GOLD + "Stats")
                .loreLine(ChatFormatting.GRAY + "NPC Wins: " + ChatFormatting.WHITE + this.winsNPC)
                .loreLine(ChatFormatting.GRAY + "NPC Draws: " + ChatFormatting.WHITE + this.drawsNPC)
                .loreLine(ChatFormatting.GRAY + "NPC Losses: " + ChatFormatting.WHITE + this.lossesNPC)
                .loreLine(ChatFormatting.GRAY + "NPC Queues: " + ChatFormatting.WHITE + this.queuesNPC)
                .loreLine(ChatFormatting.GRAY + "NPC Matches: " + ChatFormatting.WHITE + this.matchesNPC)
                .loreLine(ChatFormatting.GRAY + "NPC Abnormals: " + ChatFormatting.WHITE + this.abnormalsNPC)
                .loreLine(ChatFormatting.GRAY + "Player Wins: " + ChatFormatting.WHITE + this.winsPlayer)
                .loreLine(ChatFormatting.GRAY + "Player Draws: " + ChatFormatting.WHITE + this.drawsPlayer)
                .loreLine(ChatFormatting.GRAY + "Player Losses: " + ChatFormatting.WHITE + this.lossesPlayer)
                .loreLine(ChatFormatting.GRAY + "Player Queues: " + ChatFormatting.WHITE + this.queuesPlayer)
                .loreLine(ChatFormatting.GRAY + "Player Matches: " + ChatFormatting.WHITE + this.matchesPlayer)
                .loreLine(ChatFormatting.GRAY + "Player Abnormals: " + ChatFormatting.WHITE + this.abnormalsPlayer)
                .loreLine(ChatFormatting.DARK_GRAY + "Shift click to reset stats")
        .build();
    }
}
