package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.level.block.Blocks;

public class LeadersUI implements Page {

    private final Page parent;
    private final GymData data;

    public LeadersUI(Page parent, GymData data) {
        this.parent = parent;
        this.data = data;
    }

    public LeadersUI(LeadersUI copy) {
        this.parent = copy.parent;
        this.data = copy.data;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Leaders Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (Player p : this.data.getLeaders()) {
            int slot = i++;
            buttons.collect(Button.builder()
                    .name("<aqua>" + p.getName())
                    .loreLines("<gray>Team Size: <white>" + p.getTeam().getPokemon().size())
                    .loreLines("<gray>Locked: <white>" + (p.getTeam().isLocked() ? "Yes" : "No"))
                    .blankLoreLine()
                    .loreLines("<dark_gray>Left click to edit team")
                    .loreLines("<dark_gray>Shift click to remove")
                    .item(p.getSkull())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.clickLeader(player, click, slot))
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name("<green>Add Leader")
                .item(Blocks.LIME_STAINED_GLASS_PANE)
                .index(48)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this))
                .build()
        );
        buttons.collect(Buttons.goBack(50).sync().onClick(click -> AtlantisUI.open(player, this.parent)));
    }

    private void clickLeader(PlayerReference player, Click click, int index) {
        if (index >= this.data.getLeaders().size()) {
            return;
        }

        Player p = this.data.getLeaders().get(index);
        if (!click.style().isShift()) {
            AtlantisUI.open(player, new TeamFieldUI(p.getName() + "'s Team", this, p.getTeam(), false));
        } else {
            this.data.removeLeader(index);
            AtlantisUI.open(player, new LeadersUI(this));
        }
    }
}
