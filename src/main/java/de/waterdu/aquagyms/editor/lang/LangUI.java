package de.waterdu.aquagyms.editor.lang;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Messages;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ReflectionUtils;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.util.Arrays;

public final class LangUI implements Page {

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
                .startPage(this.page)
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var messages = AquaGyms.CONFIG.get(Messages.class);

        buttons.collect(Buttons.goBack(49).sync().onClick(click -> AtlantisUI.open(player, new StartUI())));

        var fields = Arrays.asList(messages.getClass().getDeclaredFields());

        var size = 9 * (this.options(player).rows() - 1);
        var pages = Buttons.paged(buttons, fields.subList(0, fields.size() - 1), size, (field, slot) -> this.stringButton(field.getName(), (String) ReflectionUtils.read(field, messages), slot)
                .sync()
                .onClick(click -> this.editField(player, field, click))
        );
        Buttons.pageButtons(buttons, pages, () -> Buttons.editorPreviousPage(45), () -> Buttons.editorNextPage(53));
    }

    private Button.Builder stringButton(String name, String value, int index) {
        return Button.builder()
                .name("<green>" + name)
                .loreLines("<gray>Unformatted: <white>" + value)
                .loreLines("<gray>Formatted: <white>" + value.replace("&", "\u00A7"))
                .item(Blocks.LIME_STAINED_GLASS_PANE)
                .index(index);
    }

    private void editField(PlayerReference player, Field field, Click click) {
        this.page = click.page();
        AquaGyms.TEXT_LISTENER.put(player, Messages.class, field, this);
    }
}
