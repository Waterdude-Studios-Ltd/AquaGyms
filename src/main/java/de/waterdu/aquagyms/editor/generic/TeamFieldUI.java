package de.waterdu.aquagyms.editor.generic;

import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.util.helpers.SpriteItemHelper;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("Team Field").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        int i = 0;
        for (PokemonData pokemon : this.instance.getPokemon()) {
            buttons.add(this.getButtonForPokemon(pokemon, i++));
        }
        buttons.add(Button.of(ChatFormatting.YELLOW + "Mode: " + ChatFormatting.WHITE + (this.addMode ? "Add to Team" : "Set Team"),
                "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to toggle mode", new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE),
                84).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Assign Team",
                "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to assign your party to this team\n\n" +
                        ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to copy this team into your party" + ChatFormatting.DARK_RED + " (will delete existing party)\n\n" +
                        ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to use a PokePaste URL",
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 82).build());
        buttons.add(Button.of(this.instance.isLocked() ? ChatFormatting.RED + "Locked" : ChatFormatting.GREEN + "Unlocked",
                null, new ItemStack(this.instance.isLocked() ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE), 86).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 88).build());
    }

    private Button getButtonForPokemon(PokemonData pokemon, int index) throws PokemonImportException {
        if(pokemon != null) {
                return Button.of(ChatFormatting.AQUA + pokemon.getLoreName(),
                        pokemon.getLoreString() + "\n\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to remove from team",
                        SpriteItemHelper.getPhoto(pokemon.create()), index).build();
        } else {
            return Button.of(Config.format("noPokemon").prepend(ChatFormatting.YELLOW),
                    null, new ItemStack(Blocks.BARRIER), index).build();
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
        } else if(index >= 0 && index <= 44 && clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
            if(index < this.instance.pokemon.size()) {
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
                    if (clickState.getButton() == ClickState.MouseButton.MIDDLE) {
                        AquaGyms.TEXT_LISTENER.put(player, this.instance, this.instance.getClass().getDeclaredField("pokepaste"), this);
                    } else if (clickState.getStyle() == ClickState.ClickStyle.NORMAL) {
                        this.instance.copy(player, !this.addMode);
                        AtlantisUI.open(player, new TeamFieldUI(this));
                    } else if (clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                        this.instance.apply(player);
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
