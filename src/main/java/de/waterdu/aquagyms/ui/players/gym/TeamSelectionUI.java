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
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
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
        var data = this.challenge.getGymData();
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

        for (var k = 0; k < data.getTeamSize(); k++) {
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

        var validTeam = false;
        for (var pokemon : this.team) {
            if (pokemon != null) {
                validTeam = true;
                break;
            }
        }
        if (validTeam) {
            buttons.collect(Button.builder()
                    .name(Config.format("startBattle").prepend("<green>"))
                    .loreLines(Config.format("startBattleDesc"))
                    .item(Blocks.EMERALD_BLOCK)
                    .index(43)
                    .sync()
                    .onClick(click -> this.startBattle(player))
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("startBattle").prepend("<red>"))
                    .loreLines(Config.format("startBattleError"))
                    .item(Blocks.REDSTONE_BLOCK)
                    .index(43)
                    .sync()
                    .onClick(click -> this.startBattle(player))
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(Config.format("forfeit").prepend("<dark_red>"))
                .loreLines(Config.format("forfeitDesc"))
                .item(Blocks.TNT)
                .index(52)
                .sync()
                .onClick(click -> this.forfeit(player))
                .build()
        );

        var parent = data.getParent();
        EliteFour e4 = null;
        var title = Config.format("leader");
        if (parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
            title = Config.format("eliteFour");
        } else if (parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
            title = Config.format("champion");
        }

        buttons.collect(Button.builder()
                .name(parent.getQualifiedName())
                .loreLines(Config.format("typing").append((e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString())))
                .item(this.challenge.getGymData().generateBadge())
                .index(37)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Text.of(this.npc ? Config.format("npc").get() : this.challenge.getLeaderName()).prepend(title + " ").prepend("<aqua>"))
                .item(this.npc ? new ItemStack(Blocks.COMMAND_BLOCK) : this.challenge.getLeaderPlayerObject().getSkull())
                .index(46)
                .build()
        );

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> this.refresh(player, -1)));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> this.refresh(player, 1)));
    }

    private void startBattle(PlayerReference player) {
        var validTeam = false;
        for (var pokemon : this.team) {
            if (pokemon != null) {
                validTeam = true;
                break;
            }
        }

        if (validTeam) {
            this.start = true;
            this.close(player);
        }
    }

    private void forfeit(PlayerReference player) {
        var leader = this.challenge.getLeaderPlayer();
        if (leader != null) {
            MessageUtils.send(Config.neutral("forfeitL", player.uuid()), leader);
        }

        MessageUtils.send(Config.neutral("forfeitC"), player);
        AquaGyms.QUEUE.cancelChallenges(player.uuid());
        this.close(player);
    }

    private void removeFromTeam(PlayerReference player, int index) {
        var data = this.challenge.getGymData();
        if (index < data.getTeamSize()) {
            this.team[index] = null;
            this.refresh(player);
        }
    }

    private void selectPokemon(PlayerReference player, int slot) {
        var size = 9 * (this.options(player).rows() - 3);
        var i = (this.page * size) + slot;
        var validPokemon = this.validPokemon(player);
        if (i < validPokemon.size() && i >= 0) {
            var pokemon = validPokemon.get(i);
            if (pokemon != null) {
                this.setPokemonOnTeam(pokemon);
                this.refresh(player);
            }
        }
    }

    private List<UPokemon<?>> validPokemon(PlayerReference player) {
        var data = this.challenge.getGymData();
        var rules = this.npc ? data.getBattleRulesNPC() : data.getBattleRulesPlayer();
        return PlayerHelper.allPokemon(player.uuid()).stream().filter(p -> !p.isEgg() && rules.validateSingle(p).isEmpty()).toList();
    }

    private static boolean same(UPokemon<?> a, UPokemon<?> b) {
        return a != null && b != null && a.uuid().equals(b.uuid());
    }

    private void setPokemonOnTeam(UPokemon<?> pokemon) {
        var data = this.challenge.getGymData();
        var set = false;
        for (var t = 0; t < data.getTeamSize(); t++) {
            if (TeamSelectionUI.same(this.team[t], pokemon)) {
                this.team[t] = null;
                set = true;
                break;
            }
        }
        if (!set) {
            for (var t = 0; t < data.getTeamSize(); t++) {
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
            var data = this.challenge.getGymData();
            var parent = data.getParent();
            EliteFour eliteFour = null;
            if (parent instanceof GymDataE4) {
                eliteFour = ((GymDataE4) parent).getParent();
            } else if (parent instanceof GymDataChampion) {
                eliteFour = ((GymDataChampion) parent).getParent();
            }
            var finalEliteFour = eliteFour;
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
