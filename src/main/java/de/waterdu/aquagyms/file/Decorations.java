package de.waterdu.aquagyms.file;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Decoration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@FileBackedObject(mod = AquaGyms.ID, path = "decorations.json")
public final class Decorations implements Configuration {

    private Map<Menu, List<String>> decorations = new EnumMap<>(Menu.class);

    public Decorations() {
        for (var menu : Menu.values()) {
            this.decorations.put(menu, new ArrayList<>());
        }
    }

    /**
     * Adds the decorations of the menu to the buttons.
     *
     * @param buttons the buttons of the menu
     * @param menu the menu
     */
    public void addTo(ButtonCollector buttons, Menu menu) {
        for (var decoration : this.decorations.getOrDefault(menu, List.of())) {
            buttons.collect(Decoration.from(decoration));
        }
    }

    /**
     * The player menus that can have decorations.
     */
    public enum Menu {
        MAIN_MENU,
        CATEGORIES,
        BADGES,
        IN_QUEUE,
        TEAM_SELECTION,
        LEADERS,
        GYMS,
        ELITE_FOUR,
        ELITE_FOURS,
        ELITE_FOUR_PREVIEW
    }
}
