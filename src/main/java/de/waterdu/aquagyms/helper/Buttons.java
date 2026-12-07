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
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Supplier;

/**
 * Makes the buttons that more than one page uses. Each method gives a builder, so that the page can add its click
 * handlers.
 */
public final class Buttons {

    private Buttons() {
        throw new IllegalStateException("Cannot instantiate this class");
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
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return the editor button that opens the previous page
     */
    public static Button.Builder goBack(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return the editor button that deletes the selection on a shift click
     */
    public static Button.Builder deleteAndGoBack(int index) {
        return Button.builder()
                .name(ChatFormatting.RED + "Delete and Go Back")
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click")
                .item(new ItemStack(Blocks.BARRIER))
                .index(index);
    }

    /**
     * @return the editor button that clears a value
     */
    public static Button.Builder clear(int index) {
        return Button.builder()
                .name(ChatFormatting.RED + "Clear")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return the editor button that opens the next page of a list
     */
    public static Button.Builder editorNextPage(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Next Page")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return the editor button that opens the previous page of a list
     */
    public static Button.Builder editorPreviousPage(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Prev Page")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that shows a number
     */
    public static Button.Builder number(String name, int value, int index) {
        return Button.builder()
                .name(ChatFormatting.YELLOW + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that shows yes or no
     */
    public static Button.Builder toggle(String name, boolean value, int index) {
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"))
                .item(new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that shows a value as text
     */
    public static Button.Builder text(String name, Object value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that opens a sub-editor
     */
    public static Button.Builder submenu(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that opens a sub-editor and shows its current value
     */
    public static Button.Builder submenu(String name, String value, int index) {
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return the editor field that opens the data of a gym or an Elite Four
     */
    public static Button.Builder dataMenu(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .item(new ItemStack(Items.NETHER_STAR))
                .index(index);
    }

    /**
     * @return an editor field that shows a colour
     */
    public static Button.Builder colour(String name, ChatFormatting colour, int index) {
        return Button.builder()
                .name(colour + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + colour.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(colour.getMetadata())))
                .index(index);
    }

    /**
     * @return an editor field that shows a colour and goes to the next colour on a click
     */
    public static Button.Builder colourCycle(ChatFormatting colour, int index) {
        return Button.builder()
                .name(colour + colour.getFriendlyName())
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                .item(new ItemStack(GuiHelper.getWoolForMetadata(colour.getMetadata())))
                .index(index);
    }

    /**
     * @return an editor field that shows a category, or a barrier when there is no category
     */
    public static Button.Builder category(String name, Category value, int index) {
        if (value == null) {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category")
                    .item(new ItemStack(Blocks.BARRIER))
                    .index(index);
        }

        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName())
                .item(value.generateDisplayItem())
                .index(index);
    }

    /**
     * @return an editor field that shows a position
     */
    public static Button.Builder location(String name, Position value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index);
    }

    /**
     * @return an editor field that shows the item type of an item stack, or a barrier when the stack has no item
     */
    public static Button.Builder item(String name, ConfigurableItemStack value, int index) {
        Item selected = value.stack().getItem();
        if (selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }

        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString())
                .item(new ItemStack(selected))
                .index(index);
    }

    /**
     * @return an editor button that shows a difficulty and its wins for a reward
     */
    public static Button.Builder difficulty(Difficulty difficulty, Item item, int index) {
        return Button.builder()
                .name(difficulty.getFormattedName())
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Wins for Reward: " + ChatFormatting.GRAY + difficulty.getWinsForReward())
                .item(new ItemStack(item))
                .index(index);
    }

    /**
     * @return the menu button that opens the next page, with the item and colour from the settings
     */
    public static Button.Builder nextPage(int index) {
        return Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem())
                .index(index);
    }

    /**
     * @return the menu button that opens the previous page, with the item and colour from the settings
     */
    public static Button.Builder previousPage(int index) {
        return Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem())
                .index(index);
    }

    /**
     * @return the menu button that opens the categories
     */
    public static Button.Builder categories(int index) {
        return Button.builder()
                .name(Config.format("categories").prepend(Config.settings().getCategoryButtonColour()))
                .item(Config.settings().getCategoryButtonItem().newStack())
                .index(index);
    }

    /**
     * @return the menu button that teleports the player to the spectator position of a gym
     */
    public static Button.Builder spectateGym(int index) {
        return Button.builder()
                .name(Config.format("spectateGym").prepend(ChatFormatting.LIGHT_PURPLE))
                .item(Config.settings().getWarpButtonItem().newStack())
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
        if (!data.getParent().hasWarp()) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                    .loreLines(TextHelper.START + Config.format("warpE4Cant"))
                    .item(Config.settings().getCantWarpButtonItem().newStack())
                    .index(index);
        }

        if (data.isMeetRequirementsToWarp() && !data.hasRequirements(gp)) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                    .loreLines(TextHelper.START + Config.format("warpE4Badges"))
                    .item(Config.settings().getCantWarpButtonItem().newStack())
                    .index(index);
        }

        return Button.builder()
                .name(Config.format("warpE4").prepend(ChatFormatting.LIGHT_PURPLE))
                .item(Config.settings().getWarpButtonItem().newStack())
                .index(index);
    }

    /**
     * @return a barrier for a team slot that has no Pokémon
     */
    public static Button.Builder noPokemon(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                .item(new ItemStack(Blocks.BARRIER))
                .index(index);
    }

    /**
     * @return a Poké Ball for a party slot that has no Pokémon
     */
    public static Button.Builder emptyPartySlot(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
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
                .name(ChatFormatting.AQUA + pokemon.displayName().getString())
                .loreLines(new PokemonData(pokemon).getLoreString())
                .item(pokemon.toItem())
                .index(index);
    }

    /**
     * @return a team member with the name from its data
     * @throws PokemonImportException if the lore of the Pokémon cannot be made
     */
    public static Button.Builder teamMember(UPokemon<?> pokemon, PokemonData data, int index) throws PokemonImportException {
        return Button.builder()
                .name(ChatFormatting.GOLD + data.getLoreName())
                .loreLines(data.getLoreString())
                .item(pokemon.toItem())
                .index(index);
    }

    /**
     * @return the editor fields of a page, behind the permission gates of its slots
     */
    public static Gated gated(PlayerReference player, GatedPage page) {
        return new Gated(player, page);
    }

    /**
     * Makes the editor fields of {@link Buttons}, and makes {@link #noPermission(int)} for a slot that the player
     * cannot use. {@link PermGates} sets the permission of each slot.
     */
    public static final class Gated {

        private final PlayerReference player;
        private final GatedPage page;

        private Gated(PlayerReference player, GatedPage page) {
            this.player = player;
            this.page = page;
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
         * @return {@link Buttons#colour(String, ChatFormatting, int)}
         */
        public Button.Builder colour(String name, ChatFormatting colour, int index) {
            return this.gate(index, () -> Buttons.colour(name, colour, index));
        }

        /**
         * @return {@link Buttons#category(String, Category, int)}
         */
        public Button.Builder category(String name, Category value, int index) {
            return this.gate(index, () -> Buttons.category(name, value, index));
        }

        /**
         * @return {@link Buttons#location(String, Position, int)}
         */
        public Button.Builder location(String name, Position value, int index) {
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
            return PermGates.hasPermission(this.player, this.page, this.page.gatePage(), index);
        }

        private Button.Builder gate(int index, Supplier<Button.Builder> button) {
            return this.allowed(index) ? button.get() : Buttons.noPermission(index);
        }
    }
}
