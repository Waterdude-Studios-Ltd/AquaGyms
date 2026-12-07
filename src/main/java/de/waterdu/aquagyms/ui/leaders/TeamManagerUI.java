package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.mod.impl.util.ShowdownFormat;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.PokemonItems;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class TeamManagerUI implements Page {

    private int page;
    private final UPokemon<?>[] team;
    private final GymData data;
    private final boolean virtual;

    public TeamManagerUI(GymData data, Player player) throws PokemonImportException {
        this(data, 0, player);
    }

    public TeamManagerUI(GymData data, int page, Player player) throws PokemonImportException {
        this.data = data;
        this.page = page;
        this.team = new UPokemon<?>[6];
        var marked = PlayerHelper.getMarkedTeam(player, data, true);
        for (var i = 0; i < Math.min(marked.size(), this.team.length); i++) {
            this.team[i] = marked.get(i);
        }
        var parent = this.data.getParent();
        var canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
        this.virtual = this.data.getParent().hasVirtualPokemon() || !canEdit;
    }

    public TeamManagerUI(GymData data, int page, UPokemon<?>[] team, boolean virtual) {
        this.data = data;
        this.page = page;
        this.team = team;
        this.virtual = virtual;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(6)
                .title(Config.format("selectTeam"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var parent = this.data.getParent();
        var canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
        var playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);

        var validPokemon = this.validPokemon(player);

        var rows = this.options(player).rows();
        var size = 9 * (rows - 3);
        var count = validPokemon.size();
        var maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        var index = this.page * size;
        for (var i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            var pokemon = validPokemon.get(index);
            var slot = i;
            try {
                buttons.collect(Buttons.pokemon(pokemon, i).sync().onClick(click -> this.selectPokemon(player, slot)));
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
            index++;
        }

        for (var k = 0; k < this.data.getTeamSize(); k++) {
            var index3 = 39 + k + (k > 2 ? 6 : 0);
            var teamIndex = k;
            var pokemon = this.team[k];
            if (pokemon != null) {
                var pd = new PokemonData(pokemon);
                try {
                    buttons.collect(Buttons.teamMember(pokemon, pd, index3).sync().onClick(click -> this.removeFromTeam(player, teamIndex)));
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.collect(Buttons.emptyPartySlot(index3).sync().onClick(click -> this.removeFromTeam(player, teamIndex)));
            }
        }

        if (!canEdit) {
            buttons.collect(Button.builder()
                    .name(Config.format("saveTeam").prepend("<dark_gray>"))
                    .loreLines(TextHelper.START + Config.format("saveTeamChampError"))
                    .item(Blocks.BEDROCK)
                    .index(52)
                    .sync()
                    .onClick(click -> this.saveTeam(player))
                    .build()
            );
        } else {
            if (this.isLocked(playerData)) {
                buttons.collect(Button.builder()
                        .name(Config.format("saveTeam").prepend("<dark_gray>"))
                        .loreLines(TextHelper.START + Config.format("saveTeamLockedError"))
                        .item(Blocks.BEDROCK)
                        .index(52)
                        .sync()
                        .onClick(click -> this.saveTeam(player))
                        .build()
                );
            } else {
                var validTeam = false;
                for (var pokemon : this.team) {
                    if (pokemon != null) {
                        validTeam = true;
                        break;
                    }
                }
                if (validTeam) {
                    buttons.collect(Button.builder()
                            .name(Config.format("saveTeam").prepend("<green>"))
                            .loreLines(TextHelper.START + Config.format("saveTeamOK", this.data.getVenueName()))
                            .item(Blocks.EMERALD_BLOCK)
                            .index(52)
                            .sync()
                            .onClick(click -> this.saveTeam(player))
                            .build()
                    );
                } else {
                    buttons.collect(Button.builder()
                            .name(Config.format("saveTeam").prepend("<red>"))
                            .loreLines(TextHelper.START + Config.format("saveTeamEmptyError"))
                            .item(Blocks.REDSTONE_BLOCK)
                            .index(52)
                            .sync()
                            .onClick(click -> this.saveTeam(player))
                            .build()
                    );
                }
            }
        }

        EliteFour e4 = null;
        if (parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
        } if (parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
        }
        buttons.collect(Button.builder()
                .name(this.data.getVenueName())
                .loreLines(TextHelper.START + Config.format("typing") + (e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString()))
                .item(this.data.generateBadge())
                .index(46)
                .build()
        );

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> AtlantisUI.open(player, new TeamManagerUI(this.data, this.page - 1, this.team, this.virtual))));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> AtlantisUI.open(player, new TeamManagerUI(this.data, this.page + 1, this.team, this.virtual))));

        if (playerData.isOpen(this.data)) {
            buttons.collect(Button.builder()
                    .name(Config.format("gymsOpen").prepend(Config.settings().getGymsOpenButtonColour()))
                    .loreLines(TextHelper.START + Config.format("gymsOpenDesc"))
                    .item(Config.settings().getGymsOpenButtonItem())
                    .index(size + 3)
                    .sync()
                    .onClick(click -> this.toggleOpen(player))
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("gymsClosed").prepend(Config.settings().getGymsClosedButtonColour()))
                    .loreLines(TextHelper.START + Config.format("gymsClosedDesc"))
                    .item(Config.settings().getGymsClosedButtonItem())
                    .index(size + 3)
                    .sync()
                    .onClick(click -> this.toggleOpen(player))
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(Config.format("goBack").prepend("<blue>"))
                .item(PokemonItems.shared("eject_button", "minecraft:red_dye").newStack())
                .index(size + 5)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new GymManagerUI()))
                .build()
        );
    }

    private List<UPokemon<?>> validPokemon(PlayerReference player) {
        var rules = this.data.getBattleRulesPlayer();
        var candidates = new ArrayList<UPokemon<?>>();
        if (this.virtual) {
            for (var data : this.data.getTeam().getPokemon()) {
                try {
                    candidates.add(data.create(this.data));
                } catch (PokemonImportException e) {
                    TridentLogger.error("Unable to read a virtual team member", e);
                }
            }
        } else {
            candidates.addAll(PlayerHelper.allPokemon(player.uuid()));
        }
        return candidates.stream().filter(p -> !p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)).toList();
    }

    /**
     * Virtual Pokémon are recreated with new UUIDs each time, so they are told apart by their Showdown text.
     */
    private String key(UPokemon<?> pokemon) {
        return this.virtual ? ShowdownFormat.write(pokemon) : pokemon.uuid().toString();
    }

    private boolean checkTyping(UPokemon<?> pokemon) {
        var parent = this.data.getParent();
        for (var elementalType : pokemon.types()) {
            var type = TypeHelper.getElementForType(elementalType);
            if (parent instanceof Gym gym) {
                if (gym.getTypes().contains(type) || gym.getTypes().isEmpty() || !this.data.isEnforceTyping()) {
                    return true;
                }
            } else if (parent instanceof GymDataE4 gde4) {
                var e4Types = gde4.getParent().getTypes().get(gde4.getOrdinal());
                if (e4Types.contains(type) || e4Types.isEmpty() || !this.data.isEnforceTyping()) {
                    return true;
                }
            } else {
                return true;
            }
        }
        return false;
    }

    private boolean isLocked(Player leader) {
        if (this.virtual) {
            return this.data.getTeam().isLocked() || this.data.isCopyBaseTeam();
        }
        return this.data.getLeaderPlayerObject(leader).getTeam().isLocked();
    }

    private boolean canEdit(Player playerData) {
        var parent = this.data.getParent();
        return !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4()) && !this.isLocked(playerData);
    }

    private void toggleOpen(PlayerReference player) {
        var playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        playerData.toggleOpen(this.data, true);
        AtlantisUI.open(player, new TeamManagerUI(this.data, this.page, this.team, this.virtual));
    }

    private void saveTeam(PlayerReference player) {
        var playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        if (!this.canEdit(playerData)) {
            return;
        }

        var validTeam = false;
        for (var pokemon : this.team) {
            if (pokemon != null) {
                validTeam = true;
                break;
            }
        }

        if (validTeam) {
            PlayerHelper.markTeam(Arrays.stream(this.team).filter(Objects::nonNull).toList(), playerData, this.data, true);
            MessageUtils.send(Config.format("prefixNeutral").append("Updated your team!"), player);
            AtlantisUI.open(player, new GymManagerUI());
        }
    }

    private void removeFromTeam(PlayerReference player, int index) {
        var playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        if (!this.canEdit(playerData)) {
            return;
        }

        if (index < this.data.getTeamSize()) {
            this.team[index] = null;
            AtlantisUI.open(player, this);
        }
    }

    private void selectPokemon(PlayerReference player, int slot) {
        var playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        if (!this.canEdit(playerData)) {
            return;
        }

        var size = 9 * (this.options(player).rows() - 3);
        var i = (this.page * size) + slot;
        var validPokemon = this.validPokemon(player);
        if (i < validPokemon.size() && i >= 0) {
            var pokemon = validPokemon.get(i);
            if (pokemon != null) {
                this.setPokemonOnTeam(pokemon);
                AtlantisUI.open(player, this);
            }
        }
    }

    private void setPokemonOnTeam(UPokemon<?> pokemon) {
        var set = false;
        for (var t = 0; t < this.data.getTeamSize(); t++) {
            if (this.team[t] != null && this.key(this.team[t]).equals(this.key(pokemon))) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if (!set) {
            for (var t = 0; t < this.data.getTeamSize(); t++) {
                if (this.team[t] == null) {
                    this.team[t] = pokemon;
                    set = true;
                    break;
                }
            }
            if (!set) {
                for (var i = 0; i < this.team.length; i++) {
                    var index = (this.team.length - 1) - i;
                    if (index == 0) {
                        this.team[index] = pokemon;
                    } else {
                        this.team[index] = this.team[index - 1];
                    }
                }
            }
        }
    }
}
