package de.waterdu.aquagyms.ui.players.gym;

import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.storage.PCStorage;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.api.util.helpers.SpriteItemHelper;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class TeamSelectionUI implements Page {

    private int page;
    private final Pokemon[] team;
    private final Challenge challenge;
    private final boolean npc;
    private boolean ok = false;
    private boolean start = false;

    public TeamSelectionUI(Challenge challenge, boolean npc) {
        this(challenge, npc, 0, null);
    }

    public TeamSelectionUI(Challenge challenge, boolean npc, int page, Pokemon[] team) {
        this.challenge = challenge;
        this.npc = npc;
        this.page = page;
        if(team == null) {
            this.team = new Pokemon[challenge.getGymData().getTeamSize()];
            Arrays.fill(this.team, null);
        } else {
            this.team = team;
        }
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
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 4);
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        PCStorage pc = StorageProxy.getPCForPlayer(player.uuid());
        GymData data = this.challenge.getGymData();
        BattleRulesAG rules = this.npc ? data.getBattleRulesNPC() : data.getBattleRulesPlayer();

        List<Pokemon> validPokemon = pps.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty());
        validPokemon.addAll(pc.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty()));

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
            Pokemon pokemon = validPokemon.get(index);
            try {
                buttons.add(this.getButtonForPokemon(pokemon, i));
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
            index++;
        }

        for(int k = 0; k < data.getTeamSize(); k++) {
            int index3 = 39 + k + (k > 2 ? 6 : 0);
            Pokemon pokemon = this.team[k];
            if(pokemon != null) {
                PokemonData pd = new PokemonData(pokemon);
                try {
                    buttons.add(Button.builder()
                            .setName(ChatFormatting.GOLD + pd.getLoreName())
                            .setLore(pd.getLoreString())
                            .setItem(SpriteItemHelper.getPhoto(pokemon))
                            .setIndex(index3)
                            .build());
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.add(Button.builder()
                        .setName(Config.format("noPokemon").prepend(ChatFormatting.YELLOW.toString()))
                        .setItem(PixelmonItems.poke_ball)
                        .setIndex(index3)
                        .build());
            }
        }

        boolean validTeam = false;
        for(Pokemon pokemon : this.team) {
            if(pokemon != null) {
                validTeam = true;
                break;
            }
        }
        if(validTeam) {
            buttons.add(Button.builder()
                    .setName(Config.format("startBattle").prepend(ChatFormatting.GREEN.toString()))
                    .setLore(Config.format("startBattleDesc"))
                    .setItem(Blocks.EMERALD_BLOCK)
                    .setIndex(43)
                    .build());
        } else {
            buttons.add(Button.builder()
                    .setName(Config.format("startBattle").prepend(ChatFormatting.RED.toString()))
                    .setLore(Config.format("startBattleError"))
                    .setItem(Blocks.REDSTONE_BLOCK)
                    .setIndex(43)
                    .build());
        }

        buttons.add(Button.builder()
                .setName(Config.format("forfeit").prepend(ChatFormatting.DARK_RED.toString()))
                .setLore(Config.format("forfeitDesc"))
                .setItem(Blocks.TNT)
                .setIndex(52)
                .build());

        NPCGym parent = data.getParent();
        EliteFour e4 = null;
        Text title = Config.format("leader");
        if(parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
            title = Config.format("eliteFour");
        } else if(parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
            title = Config.format("champion");
        }

        buttons.add(Button.builder()
                .setName(parent.getQualifiedName())
                .setLore(Config.format("typing").append((e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString())))
                .setItem(this.challenge.getGymData().generateBadge())
                .setIndex(37)
                .build());
        buttons.add(Button.builder()
                .setName(Text.of(this.npc ? Config.format("npc").get() : this.challenge.getLeaderName()).prepend(title + " ").prepend(ChatFormatting.AQUA.toString()))
                .setItem(this.npc ? new ItemStack(Blocks.COMMAND_BLOCK) : this.challenge.getLeaderPlayerObject().getSkull())
                .setIndex(46)
                .build());

        buttons.add(Button.builder()
                .setName(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .setItem(Config.settings().getLeftButtonItem())
                .setIndex(size)
                .build());
        buttons.add(Button.builder()
                .setName(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .setItem(Config.settings().getRightButtonItem())
                .setIndex(size + 8)
                .build());
    }

    private Button getButtonForPokemon(Pokemon pokemon, int index) throws PokemonImportException {
        if(pokemon != null) {
            PokemonData pd = new PokemonData(pokemon);
            return Button.builder()
                    .setName(ChatFormatting.AQUA + pokemon.getDisplayName())
                    .setLore(pd.getLoreString())
                    .setItem(SpriteItemHelper.getPhoto(pokemon))
                    .setIndex(index)
                    .build();
        } else {
            return Button.builder()
                    .setName(Config.format("noPokemon").prepend(ChatFormatting.YELLOW.toString()))
                    .setItem(Blocks.BARRIER)
                    .setIndex(index)
                    .build();
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        PCStorage pc = StorageProxy.getPCForPlayer(player.uuid());
        GymData data = this.challenge.getGymData();

        BattleRulesAG rules = this.npc ? data.getBattleRulesNPC() : data.getBattleRulesPlayer();

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 3);
        if(index == size) {
            this.refresh(player, -1);
        } else if(index == size + 8) {
            this.refresh(player, 1);
        } else if(index == 43) {
            boolean validTeam = false;
            for(Pokemon pokemon : this.team) {
                if(pokemon != null) {
                    validTeam = true;
                    break;
                }
            }
            if(validTeam) {
                this.start = true;
                this.close(player);
            }
        } else if(index == 52) {
            ServerPlayer leader = this.challenge.getLeaderPlayer();
            if(leader != null) {
                MessageUtils.send(Config.neutral("forfeitL", player.uuid()), leader);
            }
            MessageUtils.send(Config.neutral("forfeitC"), player);
            AquaGyms.QUEUE.cancelChallenges(player.uuid());
            this.close(player);
        }
        else if(index == 39 || index == 40 || index == 41 || index == 48 || index == 49 || index == 50) {
            int i = index - 39 - (index > 41 ? 6 : 0);
            if(i < data.getTeamSize()) {
                this.team[i] = null;
                this.refresh(player);
            }
        } else if(index <= size - 1) {
            int i = (this.page * size) + index;
            List<Pokemon> validPokemon = pps.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty());
            validPokemon.addAll(pc.findAll(p -> !p.isEgg() && rules.validateSingle(p).isEmpty()));
            if(i < validPokemon.size() && i >= 0) {
                Pokemon pokemon = validPokemon.get(i);
                if(pokemon != null) {
                    this.setPokemonOnTeam(pokemon);
                    this.refresh(player);
                }
            }
        }
    }

    private void setPokemonOnTeam(Pokemon pokemon) {
        GymData data = this.challenge.getGymData();
        boolean set = false;
        for(int t = 0; t < data.getTeamSize(); t++) {
            if(this.team[t] == pokemon) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if(!set) {
            for(int t = 0; t < data.getTeamSize(); t++) {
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

    private void refresh(PlayerReference player, int pageChange) {
        this.ok = true;
        player.open(new TeamSelectionUI(this.challenge, this.npc, this.page + pageChange, this.team));
    }

    private void close(PlayerReference player) {
        this.ok = true;
        AtlantisUI.open(player, null);
    }

    private void refresh(PlayerReference player) {
        this.refresh(player, 0);
    }

    @Override
    public boolean onClose(PlayerReference player) {
        if(!this.ok) {
            AtlantisUI.open(player, this, true);
        }
        return true;
    }

    @Override
    public void afterClose(PlayerReference player) {
        if(this.start) {
            this.start = false;
            GymData data = this.challenge.getGymData();
            NPCGym parent = data.getParent();
            EliteFour eliteFour = null;
            if(parent instanceof GymDataE4) {
                eliteFour = ((GymDataE4) parent).getParent();
            } else if(parent instanceof GymDataChampion) {
                eliteFour = ((GymDataChampion) parent).getParent();
            }
            EliteFour finalEliteFour = eliteFour;
            AquaGyms.CONFIG.getFor(Player.class, player.uuid()).whenComplete((p, err) -> {
                if(p != null) {
                    Concurrency.mainThread(() -> {
                        try {
                            AquaGyms.QUEUE.startBattle(this.challenge, this.team, this.npc, p, finalEliteFour);
                        } catch (PokemonImportException e) {
                            e.printStackTrace();
                        }
                    });
                }
            });
        }
    }
}
