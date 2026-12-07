package de.waterdu.aquagyms.ui.players.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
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
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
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
import java.util.Objects;

public class TeamSelectionUI implements Page {

    private int page;
    private final UPokemon<?>[] team;
    private final Challenge challenge;
    private final boolean npc;
    private boolean ok = false;
    private boolean start = false;

    public TeamSelectionUI(Challenge challenge, boolean npc) {
        this(challenge, npc, 0, null);
    }

    public TeamSelectionUI(Challenge challenge, boolean npc, int page, UPokemon<?>[] team) {
        this.challenge = challenge;
        this.npc = npc;
        this.page = page;
        if (team == null) {
            this.team = new UPokemon<?>[challenge.getGymData().getTeamSize()];
            Arrays.fill(this.team, null);
        } else {
            this.team = team;
        }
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
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 4);
        GymData data = this.challenge.getGymData();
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

        for (int k = 0; k < data.getTeamSize(); k++) {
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
                        .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW.toString()))
                        .item(Mods.pokemon().pokeBallItem("poke_ball"))
                        .index(index3)
                        .build()
                );
            }
        }

        boolean validTeam = false;
        for (UPokemon<?> pokemon : this.team) {
            if (pokemon != null) {
                validTeam = true;
                break;
            }
        }
        if (validTeam) {
            buttons.collect(Button.builder()
                    .name(Config.format("startBattle").prepend(ChatFormatting.GREEN.toString()))
                    .lore(Config.format("startBattleDesc"))
                    .item(Blocks.EMERALD_BLOCK)
                    .index(43)
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("startBattle").prepend(ChatFormatting.RED.toString()))
                    .lore(Config.format("startBattleError"))
                    .item(Blocks.REDSTONE_BLOCK)
                    .index(43)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(Config.format("forfeit").prepend(ChatFormatting.DARK_RED.toString()))
                .lore(Config.format("forfeitDesc"))
                .item(Blocks.TNT)
                .index(52)
                .build()
        );

        NPCGym parent = data.getParent();
        EliteFour e4 = null;
        Text title = Config.format("leader");
        if (parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
            title = Config.format("eliteFour");
        } else if (parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
            title = Config.format("champion");
        }

        buttons.collect(Button.builder()
                .name(parent.getQualifiedName())
                .lore(Config.format("typing").append((e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString())))
                .item(this.challenge.getGymData().generateBadge())
                .index(37)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Text.of(this.npc ? Config.format("npc").get() : this.challenge.getLeaderName()).prepend(title + " ").prepend(ChatFormatting.AQUA.toString()))
                .item(this.npc ? new ItemStack(Blocks.COMMAND_BLOCK) : this.challenge.getLeaderPlayerObject().getSkull())
                .index(46)
                .build()
        );

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .item(Config.settings().getLeftButtonItem())
                .index(size)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .item(Config.settings().getRightButtonItem())
                .index(size + 8)
                .build()
        );
    }

    private Button getButtonForPokemon(UPokemon<?> pokemon, int index) throws PokemonImportException {
        if (pokemon != null) {
            PokemonData pd = new PokemonData(pokemon);
            return Button.builder()
                    .name(ChatFormatting.AQUA + pokemon.displayName().getString())
                    .lore(pd.getLoreString())
                    .item(pokemon.toItem())
                    .index(index)
                    .build();
        } else {
            return Button.builder()
                    .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW.toString()))
                    .item(Blocks.BARRIER)
                    .index(index)
                    .build();
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        GymData data = this.challenge.getGymData();

        int rows = this.options(player).rows();
        int size = 9 * (rows - 3);
        if (index == size) {
            this.refresh(player, -1);
        } else if (index == size + 8) {
            this.refresh(player, 1);
        } else if (index == 43) {
            boolean validTeam = false;
            for (UPokemon<?> pokemon : this.team) {
                if (pokemon != null) {
                    validTeam = true;
                    break;
                }
            }
            if (validTeam) {
                this.start = true;
                this.close(player);
            }
        } else if (index == 52) {
            ServerPlayer leader = this.challenge.getLeaderPlayer();
            if (leader != null) {
                MessageUtils.send(Config.neutral("forfeitL", player.uuid()), leader);
            }
            MessageUtils.send(Config.neutral("forfeitC"), player);
            AquaGyms.QUEUE.cancelChallenges(player.uuid());
            this.close(player);
        }
        else if (index == 39 || index == 40 || index == 41 || index == 48 || index == 49 || index == 50) {
            int i = index - 39 - (index > 41 ? 6 : 0);
            if (i < data.getTeamSize()) {
                this.team[i] = null;
                this.refresh(player);
            }
        } else if (index <= size - 1) {
            int i = (this.page * size) + index;
            List<UPokemon<?>> validPokemon = this.validPokemon(player);
            if (i < validPokemon.size() && i >= 0) {
                UPokemon<?> pokemon = validPokemon.get(i);
                if (pokemon != null) {
                    this.setPokemonOnTeam(pokemon);
                    this.refresh(player);
                }
            }
        }
    }

    private List<UPokemon<?>> validPokemon(PlayerReference player) {
        GymData data = this.challenge.getGymData();
        BattleRulesAG rules = this.npc ? data.getBattleRulesNPC() : data.getBattleRulesPlayer();
        return PlayerHelper.allPokemon(player.uuid()).stream().filter(p -> !p.isEgg() && rules.validateSingle(p).isEmpty()).toList();
    }

    private static boolean same(UPokemon<?> a, UPokemon<?> b) {
        return a != null && b != null && a.uuid().equals(b.uuid());
    }

    private void setPokemonOnTeam(UPokemon<?> pokemon) {
        GymData data = this.challenge.getGymData();
        boolean set = false;
        for (int t = 0; t < data.getTeamSize(); t++) {
            if (TeamSelectionUI.same(this.team[t], pokemon)) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if (!set) {
            for (int t = 0; t < data.getTeamSize(); t++) {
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
        if (!this.ok) {
            AtlantisUI.open(player, this, true);
        }
        return true;
    }

    @Override
    public void afterClose(PlayerReference player) {
        if (this.start) {
            this.start = false;
            GymData data = this.challenge.getGymData();
            NPCGym parent = data.getParent();
            EliteFour eliteFour = null;
            if (parent instanceof GymDataE4) {
                eliteFour = ((GymDataE4) parent).getParent();
            } else if (parent instanceof GymDataChampion) {
                eliteFour = ((GymDataChampion) parent).getParent();
            }
            EliteFour finalEliteFour = eliteFour;
            AquaGyms.CONFIG.get(Player.class, player.uuid()).whenComplete((p, err) -> {
                if (p != null) {
                    Concurrency.sync(() -> {
                        try {
                            AquaGyms.QUEUE.startBattle(this.challenge, Arrays.stream(this.team).filter(Objects::nonNull).toList(), this.npc, p, finalEliteFour);
                        } catch (PokemonImportException e) {
                            e.printStackTrace();
                        }
                    });
                }
            });
        }
    }
}
