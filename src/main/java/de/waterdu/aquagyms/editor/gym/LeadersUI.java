package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.ChatFormatting;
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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("Leaders Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        int i = 0;
        for(Player p : this.data.getLeaders()) {
            buttons.add(Button.of(ChatFormatting.AQUA + p.getName(),
                    ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Team Size: " + ChatFormatting.WHITE + p.getTeam().getPokemon().size() + "\n" +
                            ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Locked: " + ChatFormatting.WHITE + (p.getTeam().isLocked() ? "Yes" : "No") + "\n\n" +
                            ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click to edit team\n" +
                            ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove",
                    p.getSkull(), i++).build());
        }

        buttons.add(Button.of(ChatFormatting.GREEN + "Add Leader", null, new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 48).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 50).build());
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if(index == 48) {
            AquaGyms.TEXT_LISTENER.put(player, this.data, this);
        } else if(index == 50) {
            AtlantisUI.open(player, this.parent);
        } else if(index >= 0 && index < this.data.getLeaders().size()) {
            Player p = this.data.getLeaders().get(index);
            if(clickState.getStyle() != ClickState.ClickStyle.SHIFT) {
                AtlantisUI.open(player, new TeamFieldUI(p.getName() + "'s Team", this, p.getTeam(), false));
            } else {
                this.data.removeLeader(index);
                AtlantisUI.open(player, new LeadersUI(this));
            }
        }
    }
}
