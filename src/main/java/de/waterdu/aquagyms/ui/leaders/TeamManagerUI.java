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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ModItems;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.util.ShowdownFormat;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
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
        for (int i = 0; i < Math.min(marked.size(), this.team.length); i++) {
            this.team[i] = marked.get(i);
        }
        NPCGym parent = this.data.getParent();
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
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
        NPCGym parent = this.data.getParent();
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
        Player playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);

        List<UPokemon<?>> validPokemon = this.validPokemon(player);

        int rows = this.options(player).rows();
        int size = 9 * (rows - 3);
        int count = validPokemon.size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            UPokemon<?> pokemon = validPokemon.get(index);
            try {
                buttons.collect(this.getButtonForPokemon(pokemon, i));
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
            index++;
        }

        for (int k = 0; k < this.data.getTeamSize(); k++) {
            int index3 = 39 + k + (k > 2 ? 6 : 0);
            UPokemon<?> pokemon = this.team[k];
            if (pokemon != null) {
                PokemonData pd = new PokemonData(pokemon);
                try {
                    buttons.collect(Button.builder()
                            .name(ChatFormatting.GOLD + pd.getLoreName())
                            .lore(pd.getLoreString())
                            .item(pokemon.toItem())
                            .index(index3)
                            .build()
                    );
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                        .item(Mods.pokemon().pokeBallItem("poke_ball"))
                        .index(index3)
                        .build()
                );
            }
        }

        if (!canEdit) {
            buttons.collect(Button.builder()
                    .name(Config.format("saveTeam").prepend(ChatFormatting.DARK_GRAY))
                    .lore(TextHelper.START + Config.format("saveTeamChampError"))
                    .item(new ItemStack(Blocks.BEDROCK))
                    .index(52)
                    .build()
            );
        } else {
            if (this.isLocked(playerData)) {
                buttons.collect(Button.builder()
                        .name(Config.format("saveTeam").prepend(ChatFormatting.DARK_GRAY))
                        .lore(TextHelper.START + Config.format("saveTeamLockedError"))
                        .item(new ItemStack(Blocks.BEDROCK))
                        .index(52)
                        .build()
                );
            } else {
                boolean validTeam = false;
                for (UPokemon<?> pokemon : this.team) {
                    if (pokemon != null) {
                        validTeam = true;
                        break;
                    }
                }
                if (validTeam) {
                    buttons.collect(Button.builder()
                            .name(Config.format("saveTeam").prepend(ChatFormatting.GREEN))
                            .lore(TextHelper.START + Config.format("saveTeamOK", this.data.getVenueName()))
                            .item(new ItemStack(Blocks.EMERALD_BLOCK))
                            .index(52)
                            .build()
                    );
                } else {
                    buttons.collect(Button.builder()
                            .name(Config.format("saveTeam").prepend(ChatFormatting.RED))
                            .lore(TextHelper.START + Config.format("saveTeamEmptyError"))
                            .item(new ItemStack(Blocks.REDSTONE_BLOCK))
                            .index(52)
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
                .lore(TextHelper.START + Config.format("typing") + (e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString()))
                .item(this.data.generateBadge())
                .index(46)
                .build()
        );

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem())
                .index(size)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem())
                .index(size + 8)
                .build()
        );

        if (playerData.isOpen(this.data)) {
            buttons.collect(Button.builder()
                    .name(Config.format("gymsOpen").prepend(Config.settings().getGymsOpenButtonColour()))
                    .lore(TextHelper.START + Config.format("gymsOpenDesc"))
                    .item(Config.settings().getGymsOpenButtonItem())
                    .index(size + 3)
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("gymsClosed").prepend(Config.settings().getGymsClosedButtonColour()))
                    .lore(TextHelper.START + Config.format("gymsClosedDesc"))
                    .item(Config.settings().getGymsClosedButtonItem())
                    .index(size + 3)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(Config.format("goBack").prepend(ChatFormatting.BLUE))
                .item(ModItems.shared("eject_button", "minecraft:red_dye").newStack())
                .index(size + 5)
                .build()
        );
    }

    private Button getButtonForPokemon(UPokemon<?> pokemon, int index) throws PokemonImportException {
        if (pokemon != null) {
            return Button.builder()
                    .name(ChatFormatting.AQUA + pokemon.displayName().getString())
                    .lore(new PokemonData(pokemon).getLoreString())
                    .item(pokemon.toItem())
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

    private List<UPokemon<?>> validPokemon(PlayerReference player) {
        BattleRulesAG rules = this.data.getBattleRulesPlayer();
        var candidates = new ArrayList<UPokemon<?>>();
        if (this.virtual) {
            for (PokemonData data : this.data.getTeam().getPokemon()) {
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
        NPCGym parent = this.data.getParent();
        for (var elementalType : pokemon.types()) {
            var type = TypeHelper.getElementForType(elementalType);
            if (parent instanceof Gym gym) {
                if (gym.getTypes().contains(type) || gym.getTypes().isEmpty() || !this.data.isEnforceTyping()) {
                    return true;
                }
            } else if (parent instanceof GymDataE4 gde4) {
                List<TypeHelper> e4Types = gde4.getParent().getTypes().get(gde4.getOrdinal());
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

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        NPCGym parent = this.data.getParent();
        Player playerData = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4()) &&
                !this.isLocked(playerData);

        int rows = this.options(player).rows();
        int size = 9 * (rows - 3);
        if (index == size) {
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page - 1, this.team, this.virtual));
        } else if (index == size + 3) {
            playerData.toggleOpen(this.data, true);
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page, this.team, this.virtual));
        } else if (index == size + 5) {
            AtlantisUI.open(player, new GymManagerUI());
        } else if (index == size + 8) {
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page + 1, this.team, this.virtual));
        } else if (index == 52) {
            if (canEdit) {
                boolean validTeam = false;
                for (UPokemon<?> pokemon : this.team) {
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
        }
        else if (index == 39 || index == 40 || index == 41 || index == 48 || index == 49 || index == 50) {
            if (canEdit) {
                int i = index - 39 - (index > 41 ? 6 : 0);
                if (i < this.data.getTeamSize()) {
                    this.team[i] = null;
                    AtlantisUI.open(player, this);
                }
            }
        } else if (index <= size - 1) {
            if (canEdit) {
                int i = (this.page * size) + index;
                List<UPokemon<?>> validPokemon = this.validPokemon(player);

                if (i < validPokemon.size() && i >= 0) {
                    UPokemon<?> pokemon = validPokemon.get(i);
                    if (pokemon != null) {
                        this.setPokemonOnTeam(pokemon);
                        AtlantisUI.open(player, this);
                    }
                }
            }
        }
    }

    private void setPokemonOnTeam(UPokemon<?> pokemon) {
        boolean set = false;
        for (int t = 0; t < this.data.getTeamSize(); t++) {
            if (this.team[t] != null && this.key(this.team[t]).equals(this.key(pokemon))) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if (!set) {
            for (int t = 0; t < this.data.getTeamSize(); t++) {
                if (this.team[t] == null) {
                    this.team[t] = pokemon;
                    set = true;
                    break;
                }
            }
            if (!set) {
                for (int i = 0; i < this.team.length; i++) {
                    int index = (this.team.length - 1) - i;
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
