package de.waterdu.aquagyms.editor.gymdata;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.level.block.Blocks;

public final class GymDatasUI implements GatedPage {

    private final Gym gym;
    private final Page parent;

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
        var i = 0;
        for (var data : this.gym.gymData()) {
            var slot = i++;
            buttons.collect(data.button(slot).sync().onClick(click -> this.openData(player, slot)));
        }

        if (this.gym.hasPermanentNpcs()) {
            if (!PermGates.hasPermission(player, this, 21)) {
                buttons.collect(Buttons.noPermission(21));
            } else {
                buttons.collect(Button.builder()
                        .name("<yellow>Respawn NPC")
                        .item(Blocks.YELLOW_STAINED_GLASS_PANE)
                        .index(21)
                        .sync()
                        .onClick(click -> this.respawnNpc())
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
        if (index >= this.gym.gymData().size()) {
            return;
        }

        AtlantisUI.open(player, new GymDataUI(this, this.gym.gymData().get(index)));
    }

    private void respawnNpc() {
        var data = this.gym.firstData();
        data.killNpc();
        var npc = data.spawnNpc();
        data.setupNpc(null, npc, false);
        EntityUtils.persistentData(npc.entity()).putUUID(Gym.PERMANENT_NPC_ID, this.gym.uuid());
        AquaGyms.CONFIG.save(this.gym);
    }
}
