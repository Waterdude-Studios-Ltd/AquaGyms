package de.waterdu.aquagyms.editor.lang;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Messages;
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

import java.lang.reflect.Field;
import java.util.Set;

public class LangUI implements Page {

    private int page;

    public LangUI() {
        this(0);
    }

    public LangUI(int page) {
        this.page = page;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("Lang Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Messages messages = AquaGyms.CONFIG.get(Messages.class);

        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 49).build());

        Field[] fields = messages.getClass().getDeclaredFields();

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = fields.length - 1;
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = maxPage;
        }
        if(this.page < 0) {
            this.page = 0;
        }
        if(this.page != 0) {
            buttons.add(Button.of(ChatFormatting.BLUE + "Prev Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 45).build());
        }
        if(this.page != maxPage) {
            buttons.add(Button.of(ChatFormatting.BLUE + "Next Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 53).build());
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            Field field = fields[index];
            buttons.add(this.getStringButton(field.getName(), (String)field.get(messages), i));
            index++;
        }
    }

    private Button getStringButton(String name, String value, int index) {
        return Button.of(
                ChatFormatting.GREEN + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Unformatted: " + ChatFormatting.WHITE + value + "\n" +
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Formatted: " + ChatFormatting.WHITE + value.replace("&", "\u00A7"),
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), index).build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if(index == 49) {
            AtlantisUI.open(player, new StartUI());
        } else if(index == 45) {
            AtlantisUI.open(player, new LangUI(this.page - 1));
        } else if(index == 53) {
            AtlantisUI.open(player, new LangUI(this.page + 1));
        } else {
            int rows = this.getPageOptions(player).getRows();
            int size = 9 * (rows - 1);
            Messages messages = AquaGyms.CONFIG.get(Messages.class);
            Field[] fields = messages.getClass().getDeclaredFields();
            int i = (this.page * size) + index;
            if(i >= 0 && i < fields.length - 1) {
                Field field = fields[i];
                AquaGyms.TEXT_LISTENER.put(player, Messages.class, field, this);
            }
        }
    }
}
