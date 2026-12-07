package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class ViewTeamOtherUI implements Page {

    private final Team team;
    private final Player player;
    private final GymData data;

    public ViewTeamOtherUI(Team team, Player player, GymData data) {
        this.team = team;
        this.player = player;
        this.data = data;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(6)
                .title(this.getDisplayName())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        for (int k = 0; k < this.data.getTeamSize(); k++) {
            int index = 30 + k + (k > 2 ? 6 : 0);
            PokemonData data = null;
            if (this.team.getPokemon().size() > k) {
                data = this.team.getPokemon().get(k);
            }
            if (data != null) {
                try {
                    buttons.collect(Button.builder()
                            .name(ChatFormatting.GOLD + data.getLoreName())
                            .lore(data.getLoreString())
                            .item((data.create()).toItem())
                            .index(index)
                            .build()
                    );
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("noPokemon").prepend(ChatFormatting.YELLOW))
                        .item(Mods.pokemon().pokeBallItem("poke_ball"))
                        .index(index)
                        .build()
                );
            }
        }

        NPCGym parent = this.data.getParent();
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
                .lore(TextHelper.START + Config.format("typing") + (e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString()))
                .item(this.data.generateBadge())
                .index(14)
                .build()
        );
        buttons.collect(Button.builder()
                .name(TextHelper.START + ChatFormatting.AQUA + title + " " + (this.player == null ? Config.format("npc") : this.player.getName()))
                .item((this.player == null ? new ItemStack(Blocks.COMMAND_BLOCK) : this.player.getSkull()))
                .index(12)
                .build()
        );
    }

    public Text getDisplayName() {
        NPCGym parent = this.data.getParent();
        String name = this.player == null ? Config.format("npc").get() : this.player.getName();
        String facility = parent.getFacilityName().get();
        String ownership = "'" + (name.toCharArray()[name.length() - 1] == 's' ? "" : "s");
        return Config.format("viewTeam", name, ownership, facility);
    }
}
