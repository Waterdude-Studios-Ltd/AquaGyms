package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.UUID;

public class DifficultiesUI implements Page {

    private final String name;
    private final Page parent;
    private final Gym gym;
    private final EliteFour e4;

    public DifficultiesUI(String name, Page parent, Gym gym) {
        this.name = name;
        this.parent = parent;
        this.gym = gym;
        this.e4 = null;
    }

    public DifficultiesUI(String name, Page parent, EliteFour e4) {
        this.name = name;
        this.parent = parent;
        this.e4 = e4;
        this.gym = null;
    }

    public DifficultiesUI(DifficultiesUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.gym = copy.gym;
        this.e4 = copy.e4;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(4)
                .title("Difficulties Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Settings config = Config.settings();

        List<Difficulty> difficulties;

        Item item = config.getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }

        if (this.gym != null) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + this.name)
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.gym.getDifficultyString())
                    .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            difficulties = config.getDifficulties();
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + this.name)
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.e4.getDifficultyString())
                    .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            difficulties = config.getE4Difficulties();
        }

        for (int i = 0; i < difficulties.size(); i++) {
            Difficulty difficulty = difficulties.get(i);
            int slot = i;
            buttons.collect(Buttons.difficulty(difficulty, item, i).sync().onClick(click -> this.toggleDifficulty(player, slot)));
        }

        buttons.collect(Buttons.saveAndGoBack(32).sync().onClick(click -> this.saveAndGoBack(player)));
    }

    private void saveAndGoBack(PlayerReference player) {
        if (this.gym != null) {
            AquaGyms.CONFIG.save(this.gym);
        } else {
            AquaGyms.CONFIG.save(this.e4);
        }

        AtlantisUI.open(player, this.parent);
    }

    private void toggleDifficulty(PlayerReference player, int index) {
        Settings config = Config.settings();
        List<Difficulty> difficulties = this.gym != null ? config.getDifficulties() : config.getE4Difficulties();
        if (index >= difficulties.size()) {
            return;
        }

        Difficulty difficulty = difficulties.get(index);
        List<UUID> allowedDifficulties = this.gym != null ? this.gym.allowedDifficultyIDs : this.e4.allowedDifficultyIDs;
        if (allowedDifficulties.contains(difficulty.getUuid())) {
            allowedDifficulties.remove(difficulty.getUuid());
        } else {
            allowedDifficulties.add(difficulty.getUuid());
        }

        AtlantisUI.open(player, new DifficultiesUI(this));
    }
}
