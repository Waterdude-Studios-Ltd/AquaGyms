package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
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
        return PageOptions.builder().rows(6).title("Team Field").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        for (PokemonData pokemon : this.instance.getPokemon()) {
            buttons.collect(this.getButtonForPokemon(pokemon, i++));
        }
        buttons.collect(Button.builder()
                .name(ChatFormatting.YELLOW + "Mode: " + ChatFormatting.WHITE + (this.addMode ? "Add to Team" : "Set Team"))
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to toggle mode")
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(84)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Assign Team")
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to assign your party to this team")
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to copy this team into your party" + ChatFormatting.DARK_RED + " (will delete existing party)")
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to use a PokePaste URL")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(82)
                .build()
        );
        buttons.collect(Button.builder()
                .name(this.instance.isLocked() ? ChatFormatting.RED + "Locked" : ChatFormatting.GREEN + "Unlocked")
                .item(new ItemStack(this.instance.isLocked() ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE))
                .index(86)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(88)
                .build()
        );
    }

    private Button getButtonForPokemon(PokemonData pokemon, int index) throws PokemonImportException {
        if (pokemon != null) {
                return Button.builder()
                        .name(ChatFormatting.AQUA + pokemon.getLoreName())
                        .lore(pokemon.getLoreString())
                        .blankLoreLine()
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove from team")
                        .item((pokemon.create()).toItem())
                        .index(index)
                        .build();
        } else {
            return Button.builder()
                    .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                    .item(new ItemStack(Blocks.BARRIER))
                    .index(index)
                    .build();
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
        } else if (index >= 0 && index <= 44 && click.style().isShift()) {
            if (index < this.instance.pokemon.size()) {
                this.instance.pokemon.remove(index);
                AtlantisUI.open(player, new TeamFieldUI(this));
            }
        } else {
            switch (index) {
                case 84:
                    AtlantisUI.open(player, new TeamFieldUI(this, !this.addMode));
                    break;
                case 88:
                    AtlantisUI.open(player, this.parent);
                    break;
                case 82:
                    if (click.button().isMiddle()) {
                        AquaGyms.TEXT_LISTENER.put(player, this.instance, this.instance.getClass().getDeclaredField("pokepaste"), this);
                    } else if (click.style().isNormal()) {
                        this.instance.copy(player, !this.addMode);
                        AtlantisUI.open(player, new TeamFieldUI(this));
                    }
                    break;
                case 86:
                    this.instance.setLocked(!this.instance.isLocked());
                    AtlantisUI.open(player, new TeamFieldUI(this));
                    break;
            }
        }
    }
}
