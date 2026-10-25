package de.waterdu.aquagyms.ui.leaders;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Element;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.storage.PCStorage;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.api.util.helpers.SpriteItemHelper;
import de.waterdu.aquagyms.AquaGyms;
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
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

public class TeamManagerUI implements Page {

    private int page;
    private final Object[] team;
    private final GymData data;
    private final boolean virtual;

    public TeamManagerUI(GymData data, Player player) throws PokemonImportException {
        this(data, 0, player);
    }

    public TeamManagerUI(GymData data, int page, Player player) throws PokemonImportException {
        this.data = data;
        this.page = page;
        this.team = PlayerHelper.getMarkedTeam(player, data, true);
        NPCGym parent = this.data.getParent();
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
        this.virtual = this.data.getParent().hasVirtualPokemon() || !canEdit;
    }

    public TeamManagerUI(GymData data, int page, Object[] team, boolean virtual) {
        this.data = data;
        this.page = page;
        this.team = team;
        this.virtual = virtual;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setRows(6)
                .setTitle(Config.format("selectTeam"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        PCStorage pc = StorageProxy.getPCForPlayer(player.uuid());
        BattleRulesAG rules = this.data.getBattleRulesPlayer();
        NPCGym parent = this.data.getParent();
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4());
        Player playerData = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);

        List<Object> validPokemon = Lists.newArrayList();
        if(this.virtual) {
            for(PokemonData data : this.data.getTeam().getPokemon()) {
                if(data != null) {
                    Pokemon p = null;
                    try {
                        p = data.create(this.data);
                        if (!p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)) {
                            validPokemon.add(data);
                        }
                    } catch (PokemonImportException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else {
            validPokemon.addAll(pps.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)));
            validPokemon.addAll(pc.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)));
        }

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 3);
        int count = validPokemon.size();
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = 0;
        }
        if(this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            Object pokemon = validPokemon.get(index);
            try {
                buttons.add(this.getButtonForPokemon(pokemon, i));
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
            index++;
        }

        for(int k = 0; k < this.data.getTeamSize(); k++) {
            int index3 = 39 + k + (k > 2 ? 6 : 0);
            Object obj = this.team[k];
            Pokemon pokemon = (Pokemon) obj;
            if(pokemon != null) {
                PokemonData pd = new PokemonData(pokemon);
                try {
                    buttons.add(Button.of(ChatFormatting.GOLD + pd.getLoreName(), pd.getLoreString(), SpriteItemHelper.getPhoto(pokemon), index3).build());
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.add(Button.of(Config.format("noPokemon").prepend(ChatFormatting.YELLOW),
                        null, new ItemStack(PixelmonItems.poke_ball), index3).build());
            }
        }

        if(!canEdit) {
            buttons.add(Button.of(Config.format("saveTeam").prepend(ChatFormatting.DARK_GRAY),
                    TextHelper.START + Config.format("saveTeamChampError"),
                    new ItemStack(Blocks.BEDROCK), 52).build());
        } else {
            if(this.isLocked(playerData)) {
                buttons.add(Button.of(Config.format("saveTeam").prepend(ChatFormatting.DARK_GRAY),
                        TextHelper.START + Config.format("saveTeamLockedError"),
                        new ItemStack(Blocks.BEDROCK), 52).build());
            } else {
                boolean validTeam = false;
                for (Object pokemon : this.team) {
                    if (pokemon != null) {
                        validTeam = true;
                        break;
                    }
                }
                if (validTeam) {
                    buttons.add(Button.of(Config.format("saveTeam").prepend(ChatFormatting.GREEN),
                            TextHelper.START + Config.format("saveTeamOK", this.data.getVenueName()),
                            new ItemStack(Blocks.EMERALD_BLOCK), 52).build());
                } else {
                    buttons.add(Button.of(Config.format("saveTeam").prepend(ChatFormatting.RED),
                            TextHelper.START + Config.format("saveTeamEmptyError"),
                            new ItemStack(Blocks.REDSTONE_BLOCK), 52).build());
                }
            }
        }

        EliteFour e4 = null;
        if(parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
        } if(parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
        }
        buttons.add(Button.of(this.data.getVenueName(), TextHelper.START + Config.format("typing") +
                (e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString()), this.data.generateBadge(), 46).build());

        buttons.add(Button.of(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()), null,
                Config.settings().getLeftButtonItem(), size).build());
        buttons.add(Button.of(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()), null,
                Config.settings().getRightButtonItem(), size + 8).build());

        if(playerData.isOpen(this.data)) {
            buttons.add(Button.of(Config.format("gymsOpen").prepend(Config.settings().getGymsOpenButtonColour()),
                    TextHelper.START + Config.format("gymsOpenDesc"),
                    Config.settings().getGymsOpenButtonItem(), size + 3).build());
        } else {
            buttons.add(Button.of(Config.format("gymsClosed").prepend(Config.settings().getGymsClosedButtonColour()),
                    TextHelper.START + Config.format("gymsClosedDesc"),
                    Config.settings().getGymsClosedButtonItem(), size + 3).build());
        }

        buttons.add(Button.of(Config.format("goBack").prepend(ChatFormatting.BLUE), null,
                new ItemStack(PixelmonItems.eject_button), size + 5).build());
    }

    private Button getButtonForPokemon(Object pokemon, int index) throws PokemonImportException {
        if(pokemon != null) {
            if(pokemon instanceof Pokemon) {
                Pokemon pd = (Pokemon)pokemon;
                return Button.of(ChatFormatting.AQUA + pd.getDisplayName(),
                        new PokemonData(pd).getLoreString(), SpriteItemHelper.getPhoto(pd), index).build();
            } else {
                PokemonData pd = (PokemonData) pokemon;
                return Button.of(ChatFormatting.AQUA + pd.getLoreName(),
                        pd.getLoreString(), SpriteItemHelper.getPhoto(pd.create(this.data)), index).build();
            }
        } else {
            return Button.of(Config.format("noPokemon").prepend(ChatFormatting.YELLOW), null, new ItemStack(Blocks.BARRIER), index).build();
        }
    }

    private boolean checkTyping(Pokemon pokemon) {
        NPCGym parent = this.data.getParent();
        for(Element type : pokemon.getForm().getTypes()) {
            if(type != null) {
                if(parent instanceof Gym) {
                    Gym gym = (Gym) parent;
                    if(gym.getTypes().contains(type) || gym.getTypes().isEmpty() || !this.data.isEnforceTyping()) {
                        return true;
                    }
                } else if(parent instanceof GymDataE4) {
                    GymDataE4 gde4 = (GymDataE4) parent;
                    List<Element> e4Types = gde4.getParent().getTypes().get(gde4.getOrdinal());
                    if(e4Types.contains(type) || e4Types.isEmpty() || !this.data.isEnforceTyping()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isLocked(Player leader) {
        if(this.virtual) {
            return this.data.getTeam().isLocked() || this.data.isCopyBaseTeam();
        }
        return this.data.getLeaderPlayerObject(leader).getTeam().isLocked();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        PCStorage pc = StorageProxy.getPCForPlayer(player.uuid());
        BattleRulesAG rules = this.data.getBattleRulesPlayer();
        NPCGym parent = this.data.getParent();
        Player playerData = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
        boolean canEdit = !(parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4()) &&
                !this.isLocked(playerData);

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 3);
        if(index == size) {
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page - 1, this.team, this.virtual));
        } else if(index == size + 3) {
            playerData.toggleOpen(this.data, true);
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page, this.team, this.virtual));
        } else if(index == size + 5) {
            AtlantisUI.open(player, new GymManagerUI());
        } else if(index == size + 8) {
            AtlantisUI.open(player, new TeamManagerUI(this.data, this.page + 1, this.team, this.virtual));
        } else if(index == 52) {
            if(canEdit) {
                boolean validTeam = false;
                for (Object pokemon : this.team) {
                    if (pokemon != null) {
                        validTeam = true;
                        break;
                    }
                }
                if (validTeam) {
                    PlayerHelper.markTeam(this.team, playerData, this.data, true);
                    MessageUtils.send(Config.format("prefixNeutral").append("Updated your team!"), player);
                    AtlantisUI.open(player, new GymManagerUI());
                }
            }
        }
        else if(index == 39 || index == 40 || index == 41 || index == 48 || index == 49 || index == 50) {
            if(canEdit) {
                int i = index - 39 - (index > 41 ? 6 : 0);
                if(i < this.data.getTeamSize()) {
                    this.team[i] = null;
                    AtlantisUI.open(player, this);
                }
            }
        } else if(index <= size - 1) {
            if(canEdit) {
                int i = (this.page * size) + index;
                List<Object> validPokemon = Lists.newArrayList();

                if (this.virtual) {
                    for (PokemonData data : this.data.getTeam().getPokemon()) {
                        if(data != null) {
                            Pokemon p = data.create(this.data);
                            if (!p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)) {
                                validPokemon.add(data);
                            }
                        }
                    }
                } else {
                    validPokemon.addAll(pps.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)));
                    validPokemon.addAll(pc.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty() && this.checkTyping(p)));
                }

                if (i < validPokemon.size() && i >= 0) {
                    Object pokemon = validPokemon.get(i);
                    if (pokemon != null) {
                        this.setPokemonOnTeam(pokemon);
                        AtlantisUI.open(player, this);
                    }
                }
            }
        }
    }

    private void setPokemonOnTeam(Object o) throws PokemonImportException {
        Pokemon pokemon = o instanceof Pokemon ? (Pokemon) o : ((PokemonData) o).create(this.data);
        boolean set = false;
        for(int t = 0; t < this.data.getTeamSize(); t++) {
            if(this.team[t] == pokemon) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if(!set) {
            for(int t = 0; t < this.data.getTeamSize(); t++) {
                if(this.team[t] == null) {
                    this.team[t] = pokemon;
                    set = true;
                    break;
                }
            }
            if(!set) {
                for(int i = 0; i < this.team.length; i++) {
                    int index = (this.team.length - 1) - i;
                    if(index == 0) {
                        this.team[index] = pokemon;
                    } else {
                        this.team[index] = this.team[index - 1];
                    }
                }
            }
        }
    }
}
