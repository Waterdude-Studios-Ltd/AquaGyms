package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class DifficultyUI implements Page {

    private final int page;
    private final boolean e4;
    private final Difficulty selection;

    public DifficultyUI(int page, boolean e4, Difficulty selection) {
        this.page = page;
        this.e4 = e4;
        this.selection = selection;
    }

    public DifficultyUI(DifficultyUI copy) {
        this.page = copy.page;
        this.e4 = copy.e4;
        this.selection = copy.selection;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(this.selection == null ? 4 : 3)
                .title("Difficulty Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Settings config = Config.settings();
        
        Item item = config.getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }

        if (this.selection == null) {
            int i = 0;
            for (Difficulty difficulty : this.e4 ? config.getE4Difficulties() : config.getDifficulties()) {
                int slot = i;
                buttons.collect(Buttons.difficulty(difficulty, item, i++).sync().onClick(click -> this.openDifficulty(player, slot)));
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Difficulty")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(30)
                    .sync()
                    .onClick(click -> this.createDifficulty(player))
                    .build()
            );
            buttons.collect(Buttons.saveAndGoBack(32).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(this.page))));
        } else {
            buttons.collect(Button.builder()
                    .name(this.selection.getFormattedName())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename")
                    .item(new ItemStack(item))
                    .index(10)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.selection, ReflectionHelper.field(this.selection.getClass(), "name"), this))
                    .build()
            );
            buttons.collect(Buttons.colourCycle(this.selection.getColor(), 11).sync().onClick(click -> this.cycleColour(player)));
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Wins for Reward: " + ChatFormatting.GRAY + this.selection.getWinsForReward())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(12)
                    .sync()
                    .onClick(click -> this.changeWinsForReward(player, click))
                    .build()
            );



            if (this.e4 ? config.getE4Difficulties().size() > 1 : config.getDifficulties().size() > 1) {
                buttons.collect(Buttons.deleteAndGoBack(15).sync().onClick(click -> this.delete(player, click)));
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.DARK_GRAY + "Can't delete a lone difficulty!")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(15)
                        .sync()
                        .onClick(click -> this.delete(player, click))
                        .build()
                );
            }

            buttons.collect(Buttons.saveAndGoBack(16).sync().onClick(click -> this.saveAndGoBack(player)));
        }
    }

    private void openDifficulty(PlayerReference player, int index) {
        Settings config = Config.settings();
        List<Difficulty> difficulties = this.e4 ? config.getE4Difficulties() : config.getDifficulties();
        if (index >= 0 && index < difficulties.size()) {
            AtlantisUI.open(player, new DifficultyUI(this.page, this.e4, difficulties.get(index)));
        }
    }

    private void createDifficulty(PlayerReference player) {
        Settings config = Config.settings();
        if (this.e4) {
            config.getE4Difficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
        } else {
            config.getDifficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
        }

        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new DifficultyUI(this));
    }

    private void cycleColour(PlayerReference player) {
        this.selection.setColor(this.selection.getColor().getNext());
        AtlantisUI.open(player, new DifficultyUI(this));
    }

    private void changeWinsForReward(PlayerReference player, Click click) {
        if (click.style().isNormal()) {
            this.selection.setWinsForReward(this.selection.getWinsForReward() + 1);
        } else if (click.style().isShift()) {
            this.selection.setWinsForReward(this.selection.getWinsForReward() - 1);
        }

        AtlantisUI.open(player, new DifficultyUI(this));
    }

    private void delete(PlayerReference player, Click click) {
        if (!click.style().isShift()) {
            return;
        }

        Settings config = Config.settings();
        if (this.e4) {
            if (config.getE4Difficulties().size() <= 1) {
                return;
            }

            config.getE4Difficulties().remove(this.selection);
        } else {
            if (config.getDifficulties().size() <= 1) {
                return;
            }

            config.getDifficulties().remove(this.selection);
        }

        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new DifficultyUI(this.page, this.e4, null));
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new DifficultyUI(this.page, this.e4, null));
    }
}
