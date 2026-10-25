package de.waterdu.aquagyms.editor.gym;

import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.quests.QuestRegistry;
import com.pixelmonmod.pixelmon.quests.quest.Quest;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Set;

public class QuestRequirementUI implements Page {

    private final String name;
    private final Page parent;
    private final GymData data;
    private final ArrayList<Quest> allQuests;
    private int page;

    public QuestRequirementUI(String name, Page parent, GymData data) {
        this.name = name;
        this.parent = parent;
        this.data = data;
        this.allQuests = new ArrayList<>(QuestRegistry.getInstance().getQuestCollection());
        this.page = 0;
    }

    public QuestRequirementUI(QuestRequirementUI copy, int page) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.data = copy.data;
        this.allQuests = copy.allQuests;
        this.page = page;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(4).setTitle("Requirements Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        
        buttons.add(Button.of(ChatFormatting.AQUA + this.name,
                this.data.getQuestRequirementsLore(true, true), new ItemStack(PixelmonItems.rainbow_badge), 30).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());

        buttons.add(Button.of(ChatFormatting.BLUE + "Next Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 35).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Prev Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 27).build());

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = this.allQuests.size();
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = 0;
        }
        if(this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            Quest data = this.allQuests.get(index);
            String key = data.getUnlocalizedString("name");
            buttons.add(Button.of(ChatFormatting.AQUA + Component.translatable(key).getString(),
                    null, new ItemStack(PixelmonItems.normalium_z),
                    i).setEffect(this.data.getQuestRequirements().contains(data.getIdentityName())).build());
            index++;
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        if (index == 32) {
            AtlantisUI.open(player, this.parent);
        } else if (index == 27) {
            AtlantisUI.open(player, new QuestRequirementUI(this, this.page - 1));
        } else if (index == 35) {
            AtlantisUI.open(player, new QuestRequirementUI(this, this.page + 1));
        } else if (index <= size - 1) {
            int i = (this.page * size) + index;
            if (i >= 0 && i < this.allQuests.size()) {
                Quest data = this.allQuests.get(i);
                if (this.data.getQuestRequirements().contains(data.getIdentityName())) {
                    this.data.removeQuestRequirement(data);
                } else {
                    this.data.addQuestRequirement(data);
                }
                AtlantisUI.open(player, new QuestRequirementUI(this, this.page));
            }
        }
    }
}
