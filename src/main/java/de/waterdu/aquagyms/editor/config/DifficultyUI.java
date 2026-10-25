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
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(this.selection == null ? 4 : 3).setTitle("Difficulty Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Settings config = Config.settings();
        
        Item item = config.getRulesButtonItem().stack().getItem();
        if(item == null) {
            item = Items.BOOK;
        }

        if(this.selection == null) {
            int i = 0;
            for(Difficulty difficulty : this.e4 ? config.getE4Difficulties() : config.getDifficulties()) {
                buttons.add(Button.of(difficulty.getFormattedName(), ChatFormatting.RESET + "" + ChatFormatting.WHITE +
                        "Wins for Reward: " + ChatFormatting.GRAY + difficulty.getWinsForReward(), new ItemStack(item), i++).build());
            }
            buttons.add(Button.of(ChatFormatting.GREEN + "Create New Difficulty", null, new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 30).build());
            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());
        } else {
            buttons.add(Button.of(this.selection.getFormattedName(), ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename",
                    new ItemStack(item), 10).build());
            buttons.add(Button.of(this.selection.getColor() + this.selection.getColor().getFriendlyName(),
                    ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle",
                    new ItemStack(GuiHelper.getWoolForMetadata(this.selection.getColor().getMetadata())), 11).build());
            buttons.add(Button.of(ChatFormatting.YELLOW + "Wins for Reward: " + ChatFormatting.GRAY + this.selection.getWinsForReward(),
                    ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1\n" +
                            ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1",
                    new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), 12).build());



            if(this.e4 ? config.getE4Difficulties().size() > 1 : config.getDifficulties().size() > 1) {
                buttons.add(Button.of(ChatFormatting.RED + "Delete and Go Back",
                        "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click",
                        new ItemStack(Blocks.BARRIER), 15).build());
            } else {
                buttons.add(Button.of(ChatFormatting.DARK_GRAY + "Can't delete a lone difficulty!",
                        null,
                        new ItemStack(Blocks.BARRIER), 15).build());
            }

            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 16).build());
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Settings config = Config.settings();
        if(this.selection == null) {
            if(index == 32) {
                AtlantisUI.open(player, new ConfigUI(this.page));
            } else if(index == 30) {
                if(this.e4) {
                    config.getE4Difficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
                } else {
                    config.getDifficulties().add(new Difficulty("New Difficulty", ChatFormatting.WHITE));
                }
                AquaGyms.CONFIG.save(Settings.class);
                AtlantisUI.open(player, new DifficultyUI(this));
            }
            else {
                List<Difficulty> difficulties = this.e4 ? config.getE4Difficulties() : config.getDifficulties();
                if(index >= 0 && index < difficulties.size()) {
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
                    if(clickState.getStyle() == ClickState.ClickStyle.NORMAL) {
                        this.selection.setWinsForReward(this.selection.getWinsForReward() + 1);
                    } else if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                        this.selection.setWinsForReward(this.selection.getWinsForReward() - 1);
                    }
                    AtlantisUI.open(player, new DifficultyUI(this));
                    break;
                case 15:
                    if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                        if (this.e4) {
                            if(config.getE4Difficulties().size() <= 1) {
                                return;
                            }
                            config.getE4Difficulties().remove(this.selection);
                        } else {
                            if(config.getDifficulties().size() <= 1) {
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
