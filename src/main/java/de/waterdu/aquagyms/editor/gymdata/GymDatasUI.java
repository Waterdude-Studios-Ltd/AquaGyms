package de.waterdu.aquagyms.editor.gymdata;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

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
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("GymDatas Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (GymData data : this.gym.gymData) {
            buttons.collect(data.getButton(i++));
        }

        if (this.gym.hasPermanentNPCs()) {
            if (!PermGates.hasPermission(player, this, 21)) {
                GuiHelper.addNoPermButton(buttons, 21);
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.YELLOW + "Respawn NPC")
                        .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                        .index(21)
                        .build()
                );
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(23)
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(22)
                    .build()
            );
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 22 || (this.gym.hasPermanentNPCs() && index == 23)) {
            AquaGyms.CONFIG.save(this.gym);
            AtlantisUI.open(player, this.parent);
        } else if (this.gym.hasPermanentNPCs() && index == 21) {
            GymData data = this.gym.getFirstData();
            data.killNPC();
            var npc = data.spawnNPC();
            data.setupNPC(null, npc, false);
            EntityUtils.persistentData(npc.entity()).putUUID(Gym.PERMANENT_NPC_ID, this.gym.getUUID());
            AquaGyms.CONFIG.save(this.gym);
        } else {
            if (index >= 0 && index < this.gym.gymData.size()) {
                AtlantisUI.open(player, new GymDataUI(this, this.gym.gymData.get(index)));
            }
        }
    }
}
