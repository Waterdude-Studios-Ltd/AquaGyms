package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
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

public class CheckpointsUI implements Page {

    private final Page parent;
    private final EliteFour e4;

    public CheckpointsUI(Page parent, EliteFour e4) {
        this.parent = parent;
        this.e4 = e4;
    }

    public CheckpointsUI(CheckpointsUI copy) {
        this.parent = copy.parent;
        this.e4 = copy.e4;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("Checkpoints Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        

        boolean is0 = this.e4.getCheckpoints().contains(0);
        boolean is1 = this.e4.getCheckpoints().contains(1);
        boolean is2 = this.e4.getCheckpoints().contains(2);
        boolean is3 = this.e4.getCheckpoints().contains(3);
        
        buttons.collect(Button.builder()
                .name((is0 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 1")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is0 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(10)
                .build()
        );
        buttons.collect(Button.builder()
                .name((is1 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 2")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is1 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(11)
                .build()
        );
        buttons.collect(Button.builder()
                .name((is2 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 3")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is2 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(12)
                .build()
        );
        buttons.collect(Button.builder()
                .name((is3 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 4")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is3 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(13)
                .build()
        );

        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(16)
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
        if (index == 16) {
            AquaGyms.CONFIG.save(this.e4);
            AtlantisUI.open(player, this.parent);
        } else if (index == 10) {
            if (this.e4.getCheckpoints().contains(0)) {
                this.e4.getCheckpoints().remove(0);
            } else {
                this.e4.getCheckpoints().add(0);
            }
            AtlantisUI.open(player, new CheckpointsUI(this));
        } else if (index == 11) {
            if (this.e4.getCheckpoints().contains(1)) {
                this.e4.getCheckpoints().remove(1);
            } else {
                this.e4.getCheckpoints().add(1);
            }
            AtlantisUI.open(player, new CheckpointsUI(this));
        } else if (index == 12) {
            if (this.e4.getCheckpoints().contains(2)) {
                this.e4.getCheckpoints().remove(2);
            } else {
                this.e4.getCheckpoints().add(2);
            }
            AtlantisUI.open(player, new CheckpointsUI(this));
        } else if (index == 13) {
            if (this.e4.getCheckpoints().contains(3)) {
                this.e4.getCheckpoints().remove(3);
            } else {
                this.e4.getCheckpoints().add(3);
            }
            AtlantisUI.open(player, new CheckpointsUI(this));
        }
    }
}
