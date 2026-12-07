package de.waterdu.aquagyms.editor.gymdata;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class GymDatasUI implements GatedPage {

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
        return PageOptions.builder()
                .title("GymDatas Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (GymData data : this.gym.gymData) {
            int slot = i++;
            buttons.collect(data.getButton(slot).sync().onClick(click -> this.openData(player, slot)));
        }

        if (this.gym.hasPermanentNPCs()) {
            if (!PermGates.hasPermission(player, this, 21)) {
                buttons.collect(Buttons.noPermission(21));
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.YELLOW + "Respawn NPC")
                        .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                        .index(21)
                        .sync()
                        .onClick(click -> this.respawnNPC())
                        .build()
                );
            }
            buttons.collect(Buttons.saveAndGoBack(23).sync().onClick(click -> this.saveAndGoBack(player)));
        } else {
            buttons.collect(Buttons.saveAndGoBack(22).sync().onClick(click -> this.saveAndGoBack(player)));
        }
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(this.gym);
        AtlantisUI.open(player, this.parent);
    }

    private void openData(PlayerReference player, int index) {
        if (index >= this.gym.gymData.size()) {
            return;
        }

        AtlantisUI.open(player, new GymDataUI(this, this.gym.gymData.get(index)));
    }

    @SneakyThrows
    private void respawnNPC() {
        GymData data = this.gym.getFirstData();
        data.killNPC();
        var npc = data.spawnNPC();
        data.setupNPC(null, npc, false);
        EntityUtils.persistentData(npc.entity()).putUUID(Gym.PERMANENT_NPC_ID, this.gym.getUUID());
        AquaGyms.CONFIG.save(this.gym);
    }
}
