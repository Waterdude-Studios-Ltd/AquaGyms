package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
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

import java.util.List;

public class RewardsUI implements Page {

    private final Page parent;
    private final List<RewardCommand> list;

    public RewardsUI(Page parent, List<RewardCommand> list) {
        this.parent = parent;
        this.list = list;
    }

    public RewardsUI(RewardsUI copy) {
        this.parent = copy.parent;
        this.list = copy.list;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(6).title("Rewards Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (RewardCommand rc : this.list) {
            buttons.collect(rc.getButton(i++));
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add New Command")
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
            AquaGyms.TEXT_LISTENER.put(player, this.list, this, new RewardCommand());
        } else if (index == 50) {
            AtlantisUI.open(player, this.parent);
        } else if (index >= 0 && index < this.list.size()) {
            this.list.remove(index);
            AtlantisUI.open(player, new RewardsUI(this));
        }
    }
}
