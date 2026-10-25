package de.waterdu.aquagyms.editor.gymdata;

import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public class GymDatasUI implements Page {

    private final Gym gym;
    protected Page parent;

    public GymDatasUI(Gym gym, Page parent) {
        this.gym = gym;
        this.parent = parent;
        this.gym.cleanGymData();
    }

    public GymDatasUI(GymDatasUI copy) {
        this.gym = copy.gym;
        this.parent = copy.parent;
        this.gym.cleanGymData();
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setTitle("GymDatas Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        int i = 0;
        for(GymData data : this.gym.gymData) {
            buttons.add(data.getButton(i++));
        }

        if(this.gym.hasPermanentNPCs()) {
            if(!PermGates.hasPermission(player, this, 21)) {
                GuiHelper.addNoPermButton(buttons, 21);
            } else {
                buttons.add(Button.of(ChatFormatting.YELLOW + "Respawn NPC", null, new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), 21).build());
            }
            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 23).build());
        } else {
            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 22).build());
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if(index == 22 || (this.gym.hasPermanentNPCs() && index == 23)) {
            AquaGyms.CONFIG.save(this.gym);
            AtlantisUI.open(player, this.parent);
        } else if(this.gym.hasPermanentNPCs() && index == 21) {
            GymData data = this.gym.getFirstData();
            data.killNPC();
            NPCTrainer npc = data.spawnNPC(true);
            data.setNpc(npc.getUUID());
            data.setupNPC(null, npc, true);
            npc.getPersistentData().putUUID(Gym.PERMANENT_NPC_ID, this.gym.getUUID());
            AquaGyms.CONFIG.save(this.gym);
        } else {
            if(index >= 0 && index < this.gym.gymData.size()) {
                AtlantisUI.open(player, new GymDataUI(this, this.gym.gymData.get(index)));
            }
        }
    }
}
