package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Fields;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.level.block.Blocks;

public final class TeamFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Team instance;
    private final boolean addMode;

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

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var i = 0;
        for (var pokemon : this.instance.pokemon()) {
            var slot = i++;
            buttons.collect(this.buttonForPokemon(pokemon, slot).sync().onClick(click -> this.removePokemon(player, slot, click)));
        }
        buttons.collect(Button.builder()
                .name("<yellow>Mode: <white>" + (this.addMode ? "Add to Team" : "Set Team"))
                .blankLoreLine()
                .loreLine("<dark_gray>Click to toggle mode")
                .item(Blocks.YELLOW_STAINED_GLASS_PANE)
                .index(84)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new TeamFieldUI(this, !this.addMode)))
                .build()
        );
        buttons.collect(Button.builder()
                .name("<green>Assign Team")
                .blankLoreLine()
                .loreLine("<dark_gray>Click to assign your party to this team")
                .blankLoreLine()
                .loreLine("<dark_gray>Shift click to copy this team into your party<dark_red> (will delete existing party)")
                .blankLoreLine()
                .loreLine("<dark_gray>Middle click to use a PokePaste URL")
                .item(Blocks.LIME_STAINED_GLASS_PANE)
                .index(82)
                .sync()
                .onClick(click -> this.assignTeam(player, click))
                .build()
        );
        buttons.collect(Button.builder()
                .name(this.instance.isLocked() ? "<red>Locked" : "<green>Unlocked")
                .item(this.instance.isLocked() ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE)
                .index(86)
                .sync()
                .onClick(click -> this.toggleLock(player))
                .build()
        );
        buttons.collect(Buttons.goBack(88).sync().onClick(click -> AtlantisUI.open(player, this.parent)));
    }

    private Button.Builder buttonForPokemon(PokemonData pokemon, int index) throws PokemonImportException {
        if (pokemon != null) {
                return Button.builder()
                        .name("<aqua>" + pokemon.loreName())
                        .loreLines(pokemon.loreString())
                        .blankLoreLine()
                        .loreLine("<dark_gray>Shift click to remove from team")
                        .item((pokemon.create()).toItem())
                        .index(index);
        } else {
            return Buttons.noPokemon(index);
        }
    }

    private void removePokemon(PlayerReference player, int slot, Click click) {
        if (slot <= 44 && click.style().isShift()) {
            if (slot < this.instance.pokemon().size()) {
                this.instance.pokemon().remove(slot);
                AtlantisUI.open(player, new TeamFieldUI(this));
            }
        }
    }

    private void assignTeam(PlayerReference player, Click click) {
        if (click.button().isMiddle()) {
            AquaGyms.TEXT_LISTENER.put(player, this.instance, Fields.of(this.instance.getClass(), "pokepaste"), this);
        } else if (click.style().isNormal()) {
            this.instance.copy(player, !this.addMode);
            AtlantisUI.open(player, new TeamFieldUI(this));
        }
    }

    private void toggleLock(PlayerReference player) {
        this.instance.setLocked(!this.instance.isLocked());
        AtlantisUI.open(player, new TeamFieldUI(this));
    }

    public boolean isAddMode() {
        return this.addMode;
    }
}
