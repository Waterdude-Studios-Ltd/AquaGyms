package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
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
        return PageOptions.builder().rows(this.selection == null ? 4 : 3).title("Difficulty Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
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
                buttons.collect(Button.builder()
                        .name(difficulty.getFormattedName())
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Wins for Reward: " + ChatFormatting.GRAY + difficulty.getWinsForReward())
                        .item(new ItemStack(item))
                        .index(i++)
                        .build()
                );
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Difficulty")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(32)
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(this.selection.getFormattedName())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename")
                    .item(new ItemStack(item))
                    .index(10)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(this.selection.getColor() + this.selection.getColor().getFriendlyName())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                    .item(new ItemStack(GuiHelper.getWoolForMetadata(this.selection.getColor().getMetadata())))
                    .index(11)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Wins for Reward: " + ChatFormatting.GRAY + this.selection.getWinsForReward())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(12)
                    .build()
            );



            if (this.e4 ? config.getE4Difficulties().size() > 1 : config.getDifficulties().size() > 1) {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.RED + "Delete and Go Back")
                        .blankLoreLine()
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(15)
                        .build()
                );
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.DARK_GRAY + "Can't delete a lone difficulty!")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(15)
                        .build()
                );
            }

            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(16)
                    .build()
            );
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Settings config = Config.settings();
        if (this.selection == null) {
            if (index == 32) {
                AtlantisUI.open(player, new ConfigUI(this.page));
            } else if (index == 30) {
                if (this.e4) {
                    config.getE4Difficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
                } else {
                    config.getDifficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
                }
                AquaGyms.CONFIG.save(Settings.class);
                AtlantisUI.open(player, new DifficultyUI(this));
            }
            else {
                List<Difficulty> difficulties = this.e4 ? config.getE4Difficulties() : config.getDifficulties();
                if (index >= 0 && index < difficulties.size()) {
                    AtlantisUI.open(player, new DifficultyUI(this.page, this.e4, difficulties.get(index)));
                }
            }
        } else {
            switch (index) {
                case 10:
                    AquaGyms.TEXT_LISTENER.put(player, this.selection, this.selection.getClass().getDeclaredField("name"), this);
                    break;
                case 11:
                    this.selection.setColor(this.selection.getColor().getNext());
                    AtlantisUI.open(player, new DifficultyUI(this));
                    break;
                case 12:
                    if (click.style().isNormal()) {
                        this.selection.setWinsForReward(this.selection.getWinsForReward() + 1);
                    } else if (click.style().isShift()) {
                        this.selection.setWinsForReward(this.selection.getWinsForReward() - 1);
                    }
                    AtlantisUI.open(player, new DifficultyUI(this));
                    break;
                case 15:
                    if (click.style().isShift()) {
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
                    break;
                case 16:
                    AquaGyms.CONFIG.save(Settings.class);
                    AtlantisUI.open(player, new DifficultyUI(this.page, this.e4, null));
                    break;
            }
        }
    }
}
