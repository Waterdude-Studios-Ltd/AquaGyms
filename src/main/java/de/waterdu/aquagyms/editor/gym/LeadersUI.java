package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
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
        return PageOptions.builder().rows(6).title("Leaders Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (Player p : this.data.getLeaders()) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.AQUA + p.getName())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Team Size: " + ChatFormatting.WHITE + p.getTeam().getPokemon().size())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Locked: " + ChatFormatting.WHITE + (p.getTeam().isLocked() ? "Yes" : "No"))
                    .blankLoreLine()
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click to edit team")
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove")
                    .item(p.getSkull())
                    .index(i++)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Leader")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(48)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(50)
                .build()
        );
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 48) {
            AquaGyms.TEXT_LISTENER.put(player, this.data, this);
        } else if (index == 50) {
            AtlantisUI.open(player, this.parent);
        } else if (index >= 0 && index < this.data.getLeaders().size()) {
            Player p = this.data.getLeaders().get(index);
            if (!click.style().isShift()) {
                AtlantisUI.open(player, new TeamFieldUI(p.getName() + "'s Team", this, p.getTeam(), false));
            } else {
                this.data.removeLeader(index);
                AtlantisUI.open(player, new LeadersUI(this));
            }
        }
    }
}
