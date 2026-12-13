package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.atlantis.util.text.Colors;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Makes the buttons that more than one page uses. Each method gives a builder, so that the page can add its click
 * handlers.
 */
public final class Buttons {

    private static final DecimalFormat ROTATION_FORMAT = new DecimalFormat("#.##");

    private Buttons() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    /**
     * @return a barrier that tells the player that they do not have the permission for the slot
     */
    public static Button.Builder noPermission(int index) {
        return Button.builder()
                .name(Config.format("configNoPerms"))
                .item(Blocks.BARRIER)
                .index(index);
    }

    /**
     * @return the editor button that saves the changes and opens the previous page
     */
    public static Button.Builder saveAndGoBack(int index) {
        return Button.builder()
                .name("<blue>Save and Go Back")
                .item(Blocks.BLUE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return the editor button that opens the previous page
     */
    public static Button.Builder goBack(int index) {
        return Button.builder()
                .name("<blue>Go Back")
                .item(Blocks.BLUE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return the editor button that deletes the selection on a shift click
     */
    public static Button.Builder deleteAndGoBack(int index) {
        return Button.builder()
                .name("<red>Delete and Go Back")
                .blankLoreLine()
                .loreLine("<dark_gray>Requires a shift click")
                .item(Blocks.BARRIER)
                .index(index);
    }

    /**
     * @return the editor button that clears a value
     */
    public static Button.Builder clear(int index) {
        return Button.builder()
                .name("<red>Clear")
                .item(Blocks.RED_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return the editor button that opens the next page of a list
     */
    public static Button.Builder editorNextPage(int index) {
        return Button.builder()
                .name("<blue>Next Page")
                .item(Blocks.BLUE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return the editor button that opens the previous page of a list
     */
    public static Button.Builder editorPreviousPage(int index) {
        return Button.builder()
                .name("<blue>Prev Page")
                .item(Blocks.BLUE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * Collects a button for each entry on the pages of group 0. The entries fill slots 0 to {@code size - 1} of page 0,
     * then of page 1, and so on.
     *
     * @param buttons the collector of the page
     * @param entries the entries
     * @param size the number of slots on each page
     * @param button makes the button of an entry for a slot. A {@code null} button leaves the slot empty.
     * @return the number of pages, at least 1
     */
    public static <T> int paged(ButtonCollector buttons, List<T> entries, int size, BiFunction<T, Integer, Button.@Nullable Builder> button) {
        return Buttons.paged(buttons, entries, IntStream.range(0, size).boxed().toList(), button);
    }

    /**
     * Collects a button for each entry on the pages of group 0. The entries fill the slots of page 0 in order, then the
     * slots of page 1, and so on.
     *
     * @param buttons the collector of the page
     * @param entries the entries
     * @param slots the slots of each page
     * @param button makes the button of an entry for a slot. A {@code null} button leaves the slot empty.
     * @return the number of pages, at least 1
     */
    public static <T> int paged(ButtonCollector buttons, List<T> entries, List<Integer> slots, BiFunction<T, Integer, Button.@Nullable Builder> button) {
        var size = slots.size();
        for (var i = 0; i < entries.size(); i++) {
            var builder = button.apply(entries.get(i), slots.get(i % size));
            if (builder != null) {
                buttons.collect(builder.page(i / size));
            }
        }

        return Math.max(1, (entries.size() + size - 1) / size);
    }

    /**
     * Collects the buttons that open the previous and the next page of group 0. The first page has no previous page
     * button, and the last page has no next page button.
     *
     * @param buttons the collector of the page
     * @param pages the number of pages
     * @param previous makes the previous page button
     * @param next makes the next page button
     */
    public static void pageButtons(ButtonCollector buttons, int pages, Supplier<Button.Builder> previous, Supplier<Button.Builder> next) {
        for (var page = 0; page < pages; page++) {
            if (page > 0) {
                buttons.collect(previous.get().page(page).prevPage());
            }
            if (page < pages - 1) {
                buttons.collect(next.get().page(page).nextPage());
            }
        }
    }

    /**
     * @return an editor field that shows a number
     */
    public static Button.Builder number(String name, int value, int index) {
        return Button.builder()
                .name("<yellow>" + name)
                .loreLine("<gray>" + value)
                .item(Blocks.YELLOW_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return an editor field that shows yes or no
     */
    public static Button.Builder toggle(String name, boolean value, int index) {
        return Button.builder()
                .name("<gold>" + name)
                .loreLine("<gray>" + (value ? "Yes" : "No"))
                .item(Blocks.ORANGE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return an editor field that shows a value as text
     */
    public static Button.Builder text(String name, Object value, int index) {
        return Button.builder()
                .name("<dark_purple>" + name)
                .loreLines("<gray>" + value)
                .item(Blocks.PURPLE_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return an editor field that opens a sub-editor
     */
    public static Button.Builder submenu(String name, int index) {
        return Button.builder()
                .name("<light_purple>" + name)
                .item(Blocks.MAGENTA_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return an editor field that opens a sub-editor and shows its current value
     */
    public static Button.Builder submenu(String name, String value, int index) {
        return Button.builder()
                .name("<light_purple>" + name)
                .loreLines("<gray>" + value)
                .item(Blocks.MAGENTA_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return the editor field that opens the data of a gym or an Elite Four
     */
    public static Button.Builder dataMenu(String name, int index) {
        return Button.builder()
                .name("<gold>" + name)
                .item(Items.NETHER_STAR)
                .index(index);
    }

    /**
     * @return an editor field that shows a colour
     */
    public static Button.Builder colour(String name, String colour, int index) {
        return Button.builder()
                .name(colour + name)
                .loreLines("<gray>" + Colors.friendlyName(colour))
                .item(Colors.wool(colour))
                .index(index);
    }

    /**
     * @return an editor field that shows a colour and goes to the next colour on a click
     */
    public static Button.Builder colourCycle(String colour, int index) {
        return Button.builder()
                .name(colour + Colors.friendlyName(colour))
                .loreLine("<dark_gray>Click to cycle")
                .item(Colors.wool(colour))
                .index(index);
    }

    /**
     * @return an editor field that shows a category, or a barrier when there is no category
     */
    public static Button.Builder category(String name, Category value, int index) {
        if (value == null) {
            return Button.builder()
                    .name("<light_purple>" + name)
                    .loreLine("<dark_red>No Category")
                    .item(Blocks.BARRIER)
                    .index(index);
        }

        return Button.builder()
                .name("<light_purple>" + name)
                .loreLines("<gray>" + value.name())
                .item(value.generateDisplayItem())
                .index(index);
    }

    /**
     * @return an editor field that shows a position
     */
    public static Button.Builder location(String name, LocalPosition value, int index) {
        return Button.builder()
                .name("<dark_aqua>" + name)
                .loreLines("<gray>" + (value == null ? "Not Set" : "X: " + (int) value.x + " Y: " + (int) value.y + " Z: " + (int) value.z
                        + " Yaw: " + Buttons.ROTATION_FORMAT.format(value.yRot()) + " Pitch: " + Buttons.ROTATION_FORMAT.format(value.xRot())))
                .item(Blocks.CYAN_STAINED_GLASS_PANE)
                .index(index);
    }

    /**
     * @return an editor field that shows the item type of an item stack, or a barrier when the stack has no item
     */
    public static Button.Builder item(String name, ConfigurableItemStack value, int index) {
        var selected = value.stack().getItem();
        if (selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }

        return Button.builder()
                .name("<aqua>" + name)
                .loreLines("<gray>" + value.originalString())
                .item(selected)
                .index(index);
    }

    /**
     * @return an editor button that shows a difficulty and its wins for a reward
     */
    public static Button.Builder difficulty(Difficulty difficulty, Item item, int index) {
        return Button.builder()
                .name(difficulty.formattedName())
                .loreLine("<white>Wins for Reward: <gray>" + difficulty.winsForReward())
                .item(item)
                .index(index);
    }

    /**
     * @return the menu button that opens the next page, with the item and colour from the settings
     */
    public static Button.Builder nextPage(int index) {
        return Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().leftRightButtonColour()))
                .item(Config.settings().rightButtonItem())
                .index(index);
    }

    /**
     * @return the menu button that opens the previous page, with the item and colour from the settings
     */
    public static Button.Builder previousPage(int index) {
        return Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().leftRightButtonColour()))
                .item(Config.settings().leftButtonItem())
                .index(index);
    }

    /**
     * @return the menu button that opens the categories
     */
    public static Button.Builder categories(int index) {
        return Button.builder()
                .name(Config.format("categories").prepend(Config.settings().categoryButtonColour()))
                .item(Config.settings().categoryButtonItem().newStack())
                .index(index);
    }

    /**
     * @return the menu button that teleports the player to the spectator position of a gym
     */
    public static Button.Builder spectateGym(int index) {
        return Button.builder()
                .name(Config.format("spectateGym").prepend("<light_purple>"))
                .item(Config.settings().warpButtonItem().newStack())
                .index(index);
    }

    /**
     * Makes the menu button that teleports the player to an Elite Four. When the player cannot use the warp, the
     * button tells them why.
     *
     * @param data the data of the Elite Four member
     * @param gp the player
     * @param index the slot
     * @return the warp button
     */
    public static Button.Builder warpE4(GymData data, Player gp, int index) {
        if (!data.parent().hasWarp()) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend("<red>"))
                    .loreLines(TextHelper.START + Config.format("warpE4Cant"))
                    .item(Config.settings().cantWarpButtonItem().newStack())
                    .index(index);
        }

        if (data.isMeetRequirementsToWarp() && !data.hasRequirements(gp)) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend("<red>"))
                    .loreLines(TextHelper.START + Config.format("warpE4Badges"))
                    .item(Config.settings().cantWarpButtonItem().newStack())
                    .index(index);
        }

        return Button.builder()
                .name(Config.format("warpE4").prepend("<light_purple>"))
                .item(Config.settings().warpButtonItem().newStack())
                .index(index);
    }

    /**
     * @return a barrier for a team slot that has no Pokémon
     */
    public static Button.Builder noPokemon(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend("<yellow>"))
                .item(Blocks.BARRIER)
                .index(index);
    }

    /**
     * @return a Poké Ball for a party slot that has no Pokémon
     */
    public static Button.Builder emptyPartySlot(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend("<yellow>"))
                .item(Mods.pokemon().pokeBallItem("poke_ball"))
                .index(index);
    }

    /**
     * @return a Pokémon with its display name, or {@link #noPokemon(int)} when there is no Pokémon
     * @throws PokemonImportException if the lore of the Pokémon cannot be made
     */
    public static Button.Builder pokemon(UPokemon<?> pokemon, int index) throws PokemonImportException {
        if (pokemon == null) {
            return Buttons.noPokemon(index);
        }

        return Button.builder()
                .name("<aqua>" + pokemon.displayName().getString())
                .loreLines(new PokemonData(pokemon).loreString())
                .item(pokemon.toItem())
                .index(index);
    }

    /**
     * @return a team member with the name from its data
     * @throws PokemonImportException if the lore of the Pokémon cannot be made
     */
    public static Button.Builder teamMember(UPokemon<?> pokemon, PokemonData data, int index) throws PokemonImportException {
        return Button.builder()
                .name("<gold>" + data.loreName())
                .loreLines(data.loreString())
                .item(pokemon.toItem())
                .index(index);
    }

    /**
     * @return the editor fields of a page, behind the permission gates of its slots
     */
    public static Gated gated(PlayerReference player, GatedPage page) {
        return Buttons.gated(player, page, 0);
    }

    /**
     * Gets the editor fields of a page of group 0, behind the permission gates of its slots.
     *
     * @param player the player that sees the page
     * @param page the page
     * @param pageNumber the page of group 0 that the fields are on
     * @return the editor fields
     */
    public static Gated gated(PlayerReference player, GatedPage page, int pageNumber) {
        return new Gated(player, page, pageNumber);
    }

    /**
     * Makes the editor fields of {@link Buttons}, and makes {@link #noPermission(int)} for a slot that the player
     * cannot use. {@link PermGates} sets the permission of each slot.
     */
    public static final class Gated {

        private final PlayerReference player;
        private final GatedPage page;
        private final int pageNumber;

        private Gated(PlayerReference player, GatedPage page, int pageNumber) {
            this.player = player;
            this.page = page;
            this.pageNumber = pageNumber;
        }

        /**
         * @return {@link Buttons#number(String, int, int)}
         */
        public Button.Builder number(String name, int value, int index) {
            return this.gate(index, () -> Buttons.number(name, value, index));
        }

        /**
         * @return {@link Buttons#toggle(String, boolean, int)}
         */
        public Button.Builder toggle(String name, boolean value, int index) {
            return this.gate(index, () -> Buttons.toggle(name, value, index));
        }

        /**
         * @return {@link Buttons#text(String, Object, int)}
         */
        public Button.Builder text(String name, Object value, int index) {
            return this.gate(index, () -> Buttons.text(name, value, index));
        }

        /**
         * @return {@link Buttons#submenu(String, int)}
         */
        public Button.Builder submenu(String name, int index) {
            return this.gate(index, () -> Buttons.submenu(name, index));
        }

        /**
         * @return {@link Buttons#submenu(String, String, int)}
         */
        public Button.Builder submenu(String name, String value, int index) {
            return this.gate(index, () -> Buttons.submenu(name, value, index));
        }

        /**
         * @return {@link Buttons#dataMenu(String, int)}
         */
        public Button.Builder dataMenu(String name, int index) {
            return this.gate(index, () -> Buttons.dataMenu(name, index));
        }

        /**
         * @return {@link Buttons#colour(String, String, int)}
         */
        public Button.Builder colour(String name, String colour, int index) {
            return this.gate(index, () -> Buttons.colour(name, colour, index));
        }

        /**
         * @return {@link Buttons#category(String, Category, int)}
         */
        public Button.Builder category(String name, Category value, int index) {
            return this.gate(index, () -> Buttons.category(name, value, index));
        }

        /**
         * @return {@link Buttons#location(String, LocalPosition, int)}
         */
        public Button.Builder location(String name, LocalPosition value, int index) {
            return this.gate(index, () -> Buttons.location(name, value, index));
        }

        /**
         * @return {@link Buttons#item(String, ConfigurableItemStack, int)}
         */
        public Button.Builder item(String name, ConfigurableItemStack value, int index) {
            return this.gate(index, () -> Buttons.item(name, value, index));
        }

        /**
         * @return {@code true} if the player can use the slot
         */
        public boolean allowed(int index) {
            return PermGates.hasPermission(this.player, this.page, this.page.gatePage(this.pageNumber), index);
        }

        private Button.Builder gate(int index, Supplier<Button.Builder> button) {
            return this.allowed(index) ? button.get() : Buttons.noPermission(index);
        }
    }
}
