package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public final class LastEditorUI {

    private static final Map<UUID, Page> LAST_OPENS = new HashMap<>();

    private LastEditorUI() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static boolean openLastUi(ServerPlayer player) {
        return LastEditorUI.openLastUi(PlayerReference.get(player));
    }

    public static boolean openLastUi(PlayerReference player) {
        var page = LAST_OPENS.remove(player.uuid());
        if (page != null) {
            AtlantisUI.open(player, page);
        }
        return page != null;
    }

    public static void saveLastUi(PlayerReference player, Page page) {
        LAST_OPENS.put(player.uuid(), page);
        AtlantisUI.open(player, null);
        MessageUtils.send(Config.format("prefixNeutral").append("Stored page, return to it by using '/ag editor' again!"), player);
    }

    /**
     * Makes the handler for a click outside the screen of an editor page. It stores the page with
     * {@link #saveLastUi(PlayerReference, Page)} on the server thread.
     *
     * @param page the page to store
     * @return the handler for {@code PageOptions.Builder#outsideScreenClick}
     */
    public static Consumer<Click> saveOnOutsideClick(Page page) {
        return click -> Concurrency.sync(() -> LastEditorUI.saveLastUi(click.player(), page));
    }
}
