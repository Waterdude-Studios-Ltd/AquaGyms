package de.waterdu.aquagyms.editor.lang;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Messages;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ReflectionUtils;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;

public class LangUI implements Page {

    private int page;

    public LangUI() {
        this(0);
    }

    public LangUI(int page) {
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Lang Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var messages = AquaGyms.CONFIG.get(Messages.class);

        buttons.collect(Buttons.goBack(49).sync().onClick(click -> AtlantisUI.open(player, new StartUI())));

        var fields = messages.getClass().getDeclaredFields();

        var rows = this.options(player).rows();
        var size = 9 * (rows - 1);
        var count = fields.length - 1;
        var maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = maxPage;
        }
        if (this.page < 0) {
            this.page = 0;
        }
        if (this.page != 0) {
            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new LangUI(this.page - 1))));
        }
        if (this.page != maxPage) {
            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new LangUI(this.page + 1))));
        }

        var index = this.page * size;
        for (var i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            var field = fields[index];
            var slot = i;
            buttons.collect(this.getStringButton(field.getName(), (String) ReflectionUtils.read(field, messages), i).sync().onClick(click -> this.editField(player, size, slot)));
            index++;
        }
    }

    private Button.Builder getStringButton(String name, String value, int index) {
        return Button.builder()
                .name("<green>" + name)
                .loreLines("<gray>Unformatted: <white>" + value)
                .loreLines("<gray>Formatted: <white>" + value.replace("&", "\u00A7"))
                .item(Blocks.LIME_STAINED_GLASS_PANE)
                .index(index);
    }

    private void editField(PlayerReference player, int size, int index) {
        var messages = AquaGyms.CONFIG.get(Messages.class);
        var fields = messages.getClass().getDeclaredFields();
        var i = (this.page * size) + index;
        if (i < 0 || i >= fields.length - 1) {
            return;
        }

        var field = fields[i];
        AquaGyms.TEXT_LISTENER.put(player, Messages.class, field, this);
    }
}
