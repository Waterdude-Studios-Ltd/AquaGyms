package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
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
        return PageOptions.builder()
                .title("Checkpoints Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        

        boolean is0 = this.e4.getCheckpoints().contains(0);
        boolean is1 = this.e4.getCheckpoints().contains(1);
        boolean is2 = this.e4.getCheckpoints().contains(2);
        boolean is3 = this.e4.getCheckpoints().contains(3);
        
        buttons.collect(Button.builder()
                .name((is0 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 1")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is0 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(10)
                .sync()
                .onClick(click -> this.toggleCheckpoint(player, 0))
                .build()
        );
        buttons.collect(Button.builder()
                .name((is1 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 2")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is1 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(11)
                .sync()
                .onClick(click -> this.toggleCheckpoint(player, 1))
                .build()
        );
        buttons.collect(Button.builder()
                .name((is2 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 3")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is2 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(12)
                .sync()
                .onClick(click -> this.toggleCheckpoint(player, 2))
                .build()
        );
        buttons.collect(Button.builder()
                .name((is3 ? ChatFormatting.GREEN : ChatFormatting.RED) + "Elite Four 4")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (is3 ? "Checkpoint" : "Not Checkpoint"))
                .item(new ItemStack(is2 ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE))
                .index(13)
                .sync()
                .onClick(click -> this.toggleCheckpoint(player, 3))
                .build()
        );

        buttons.collect(Buttons.saveAndGoBack(16).sync().onClick(click -> this.save(player)));
    }

    private void save(PlayerReference player) {
        AquaGyms.CONFIG.save(this.e4);
        AtlantisUI.open(player, this.parent);
    }

    private void toggleCheckpoint(PlayerReference player, int checkpoint) {
        if (this.e4.getCheckpoints().contains(checkpoint)) {
            this.e4.getCheckpoints().remove(checkpoint);
        } else {
            this.e4.getCheckpoints().add(checkpoint);
        }

        AtlantisUI.open(player, new CheckpointsUI(this));
    }
}
