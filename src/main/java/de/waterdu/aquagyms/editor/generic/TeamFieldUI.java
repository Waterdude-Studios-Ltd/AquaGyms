package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class TeamFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Team instance;
    public final boolean addMode;

    public TeamFieldUI(String name, Page parent, Team instance, boolean addMode) {
        this.name = name;
        this.parent = parent;
        this.instance = instance;
        this.addMode = addMode;
    }

    public TeamFieldUI(TeamFieldUI copy, boolean addMode) {
        this(copy.name, copy.parent, copy.instance, addMode);
    }

    public TeamFieldUI(TeamFieldUI copy) {
        this(copy, copy.addMode);
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Team Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (PokemonData pokemon : this.instance.getPokemon()) {
            int slot = i++;
            buttons.collect(this.getButtonForPokemon(pokemon, slot).sync().onClick(click -> this.removePokemon(player, slot, click)));
        }
        buttons.collect(Button.builder()
                .name(ChatFormatting.YELLOW + "Mode: " + ChatFormatting.WHITE + (this.addMode ? "Add to Team" : "Set Team"))
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to toggle mode")
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(84)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new TeamFieldUI(this, !this.addMode)))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Assign Team")
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to assign your party to this team")
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to copy this team into your party" + ChatFormatting.DARK_RED + " (will delete existing party)")
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to use a PokePaste URL")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(82)
                .sync()
                .onClick(click -> this.assignTeam(player, click))
                .build()
        );
        buttons.collect(Button.builder()
                .name(this.instance.isLocked() ? ChatFormatting.RED + "Locked" : ChatFormatting.GREEN + "Unlocked")
                .item(new ItemStack(this.instance.isLocked() ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE))
                .index(86)
                .sync()
                .onClick(click -> this.toggleLock(player))
                .build()
        );
        buttons.collect(Buttons.goBack(88).sync().onClick(click -> AtlantisUI.open(player, this.parent)));
    }

    private Button.Builder getButtonForPokemon(PokemonData pokemon, int index) throws PokemonImportException {
        if (pokemon != null) {
                return Button.builder()
                        .name(ChatFormatting.AQUA + pokemon.getLoreName())
                        .loreLines(pokemon.getLoreString())
                        .blankLoreLine()
                        .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove from team")
                        .item((pokemon.create()).toItem())
                        .index(index);
        } else {
            return Buttons.noPokemon(index);
        }
    }

    private void removePokemon(PlayerReference player, int slot, Click click) {
        if (slot <= 44 && click.style().isShift()) {
            if (slot < this.instance.pokemon.size()) {
                this.instance.pokemon.remove(slot);
                AtlantisUI.open(player, new TeamFieldUI(this));
            }
        }
    }

    private void assignTeam(PlayerReference player, Click click) {
        if (click.button().isMiddle()) {
            AquaGyms.TEXT_LISTENER.put(player, this.instance, ReflectionHelper.field(this.instance.getClass(), "pokepaste"), this);
        } else if (click.style().isNormal()) {
            this.instance.copy(player, !this.addMode);
            AtlantisUI.open(player, new TeamFieldUI(this));
        }
    }

    private void toggleLock(PlayerReference player) {
        this.instance.setLocked(!this.instance.isLocked());
        AtlantisUI.open(player, new TeamFieldUI(this));
    }
}
