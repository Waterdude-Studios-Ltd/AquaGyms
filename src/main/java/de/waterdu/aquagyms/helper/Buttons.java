package de.waterdu.aquagyms.helper;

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
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Supplier;

/**
 * Makes the buttons that more than one page uses.
 */
public final class Buttons {

    private Buttons() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    /**
     * @return a barrier that tells the player that they do not have the permission for the slot
     */
    public static Button noPermission(int index) {
        return Button.builder()
                .name(Config.format("configNoPerms"))
                .item(Blocks.BARRIER)
                .index(index)
                .build();
    }

    /**
     * @return the editor button that saves the changes and opens the previous page
     */
    public static Button saveAndGoBack(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return the editor button that opens the previous page
     */
    public static Button goBack(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return the editor button that deletes the selection on a shift click
     */
    public static Button deleteAndGoBack(int index) {
        return Button.builder()
                .name(ChatFormatting.RED + "Delete and Go Back")
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click")
                .item(new ItemStack(Blocks.BARRIER))
                .index(index)
                .build();
    }

    /**
     * @return the editor button that clears a value
     */
    public static Button clear(int index) {
        return Button.builder()
                .name(ChatFormatting.RED + "Clear")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return the editor button that opens the next page of a list
     */
    public static Button editorNextPage(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Next Page")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return the editor button that opens the previous page of a list
     */
    public static Button editorPreviousPage(int index) {
        return Button.builder()
                .name(ChatFormatting.BLUE + "Prev Page")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a number
     */
    public static Button number(String name, int value, int index) {
        return Button.builder()
                .name(ChatFormatting.YELLOW + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows yes or no
     */
    public static Button toggle(String name, boolean value, int index) {
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"))
                .item(new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a value as text
     */
    public static Button text(String name, Object value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that opens a sub-editor
     */
    public static Button submenu(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that opens a sub-editor and shows its current value
     */
    public static Button submenu(String name, String value, int index) {
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return the editor field that opens the data of a gym or an Elite Four
     */
    public static Button dataMenu(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .item(new ItemStack(Items.NETHER_STAR))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a colour
     */
    public static Button colour(String name, ChatFormatting colour, int index) {
        return Button.builder()
                .name(colour + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + colour.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(colour.getMetadata())))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a colour and goes to the next colour on a click
     */
    public static Button colourCycle(ChatFormatting colour, int index) {
        return Button.builder()
                .name(colour + colour.getFriendlyName())
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                .item(new ItemStack(GuiHelper.getWoolForMetadata(colour.getMetadata())))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a category, or a barrier when there is no category
     */
    public static Button category(String name, Category value, int index) {
        if (value == null) {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category")
                    .item(new ItemStack(Blocks.BARRIER))
                    .index(index)
                    .build();
        }

        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName())
                .item(value.generateDisplayItem())
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows a position
     */
    public static Button location(String name, Position value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    /**
     * @return an editor field that shows the item type of an item stack, or a barrier when the stack has no item
     */
    public static Button item(String name, ConfigurableItemStack value, int index) {
        Item selected = value.stack().getItem();
        if (selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }

        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString())
                .item(new ItemStack(selected))
                .index(index)
                .build();
    }

    /**
     * @return an editor button that shows a difficulty and its wins for a reward
     */
    public static Button difficulty(Difficulty difficulty, Item item, int index) {
        return Button.builder()
                .name(difficulty.getFormattedName())
                .lore(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Wins for Reward: " + ChatFormatting.GRAY + difficulty.getWinsForReward())
                .item(new ItemStack(item))
                .index(index)
                .build();
    }

    /**
     * @return the menu button that opens the next page, with the item and colour from the settings
     */
    public static Button nextPage(int index) {
        return Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem())
                .index(index)
                .build();
    }

    /**
     * @return the menu button that opens the previous page, with the item and colour from the settings
     */
    public static Button previousPage(int index) {
        return Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem())
                .index(index)
                .build();
    }

    /**
     * @return the menu button that opens the categories
     */
    public static Button categories(int index) {
        return Button.builder()
                .name(Config.format("categories").prepend(Config.settings().getCategoryButtonColour()))
                .item(Config.settings().getCategoryButtonItem().newStack())
                .index(index)
                .build();
    }

    /**
     * @return the menu button that teleports the player to the spectator position of a gym
     */
    public static Button spectateGym(int index) {
        return Button.builder()
                .name(Config.format("spectateGym").prepend(ChatFormatting.LIGHT_PURPLE))
                .item(Config.settings().getWarpButtonItem().newStack())
                .index(index)
                .build();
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
    public static Button warpE4(GymData data, Player gp, int index) {
        if (!data.getParent().hasWarp()) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                    .lore(TextHelper.START + Config.format("warpE4Cant"))
                    .item(Config.settings().getCantWarpButtonItem().newStack())
                    .index(index)
                    .build();
        }

        if (data.isMeetRequirementsToWarp() && !data.hasRequirements(gp)) {
            return Button.builder()
                    .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                    .lore(TextHelper.START + Config.format("warpE4Badges"))
                    .item(Config.settings().getCantWarpButtonItem().newStack())
                    .index(index)
                    .build();
        }

        return Button.builder()
                .name(Config.format("warpE4").prepend(ChatFormatting.LIGHT_PURPLE))
                .item(Config.settings().getWarpButtonItem().newStack())
                .index(index)
                .build();
    }

    /**
     * @return a barrier for a team slot that has no Pokémon
     */
    public static Button noPokemon(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                .item(new ItemStack(Blocks.BARRIER))
                .index(index)
                .build();
    }

    /**
     * @return a Poké Ball for a party slot that has no Pokémon
     */
    public static Button emptyPartySlot(int index) {
        return Button.builder()
                .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                .item(Mods.pokemon().pokeBallItem("poke_ball"))
                .index(index)
                .build();
    }

    /**
     * @return a Pokémon with its display name, or {@link #noPokemon(int)} when there is no Pokémon
     * @throws PokemonImportException if the lore of the Pokémon cannot be made
     */
    public static Button pokemon(UPokemon<?> pokemon, int index) throws PokemonImportException {
        if (pokemon == null) {
            return Buttons.noPokemon(index);
        }

        return Button.builder()
                .name(ChatFormatting.AQUA + pokemon.displayName().getString())
                .lore(new PokemonData(pokemon).getLoreString())
                .item(pokemon.toItem())
                .index(index)
                .build();
    }

    /**
     * @return a team member with the name from its data
     * @throws PokemonImportException if the lore of the Pokémon cannot be made
     */
    public static Button teamMember(UPokemon<?> pokemon, PokemonData data, int index) throws PokemonImportException {
        return Button.builder()
                .name(ChatFormatting.GOLD + data.getLoreName())
                .lore(data.getLoreString())
                .item(pokemon.toItem())
                .index(index)
                .build();
    }

    /**
     * @return the editor fields of a page, behind the permission gates of slots on the first page of the gates
     */
    public static Gated gated(PlayerReference player, Page page) {
        return new Gated(player, page, 0);
    }

    /**
     * @return the editor fields of a page, behind the permission gates of slots on a page of the gates
     */
    public static Gated gated(PlayerReference player, Page page, int pageNumber) {
        return new Gated(player, page, pageNumber);
    }

    /**
     * Makes the editor fields of {@link Buttons}, and makes {@link #noPermission(int)} for a slot that the player
     * cannot use. {@link PermGates} sets the permission of each slot.
     */
    public static final class Gated {

        private final PlayerReference player;
        private final Page page;
        private final int pageNumber;

        private Gated(PlayerReference player, Page page, int pageNumber) {
            this.player = player;
            this.page = page;
            this.pageNumber = pageNumber;
        }

        /**
         * @return {@link Buttons#number(String, int, int)}
         */
        public Button number(String name, int value, int index) {
            return this.gate(index, () -> Buttons.number(name, value, index));
        }

        /**
         * @return {@link Buttons#toggle(String, boolean, int)}
         */
        public Button toggle(String name, boolean value, int index) {
            return this.gate(index, () -> Buttons.toggle(name, value, index));
        }

        /**
         * @return {@link Buttons#text(String, Object, int)}
         */
        public Button text(String name, Object value, int index) {
            return this.gate(index, () -> Buttons.text(name, value, index));
        }

        /**
         * @return {@link Buttons#submenu(String, int)}
         */
        public Button submenu(String name, int index) {
            return this.gate(index, () -> Buttons.submenu(name, index));
        }

        /**
         * @return {@link Buttons#submenu(String, String, int)}
         */
        public Button submenu(String name, String value, int index) {
            return this.gate(index, () -> Buttons.submenu(name, value, index));
        }

        /**
         * @return {@link Buttons#dataMenu(String, int)}
         */
        public Button dataMenu(String name, int index) {
            return this.gate(index, () -> Buttons.dataMenu(name, index));
        }

        /**
         * @return {@link Buttons#colour(String, ChatFormatting, int)}
         */
        public Button colour(String name, ChatFormatting colour, int index) {
            return this.gate(index, () -> Buttons.colour(name, colour, index));
        }

        /**
         * @return {@link Buttons#category(String, Category, int)}
         */
        public Button category(String name, Category value, int index) {
            return this.gate(index, () -> Buttons.category(name, value, index));
        }

        /**
         * @return {@link Buttons#location(String, Position, int)}
         */
        public Button location(String name, Position value, int index) {
            return this.gate(index, () -> Buttons.location(name, value, index));
        }

        /**
         * @return {@link Buttons#item(String, ConfigurableItemStack, int)}
         */
        public Button item(String name, ConfigurableItemStack value, int index) {
            return this.gate(index, () -> Buttons.item(name, value, index));
        }

        /**
         * @return {@code true} if the player can use the slot
         */
        public boolean allowed(int index) {
            return PermGates.hasPermission(this.player, this.page, this.pageNumber, index);
        }

        private Button gate(int index, Supplier<Button> button) {
            return this.allowed(index) ? button.get() : Buttons.noPermission(index);
        }
    }
}
