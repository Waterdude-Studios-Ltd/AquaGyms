package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.ItemStack;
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
                    .name(ChatFormatting.AQUA + p.getName())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Team Size: " + ChatFormatting.WHITE + p.getTeam().getPokemon().size())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Locked: " + ChatFormatting.WHITE + (p.getTeam().isLocked() ? "Yes" : "No"))
                    .blankLoreLine()
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click to edit team")
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove")
                    .item(p.getSkull())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.clickLeader(player, click, slot))
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Leader")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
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
