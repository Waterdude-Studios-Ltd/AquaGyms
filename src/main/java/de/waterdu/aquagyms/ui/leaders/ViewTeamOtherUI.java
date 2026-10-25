package de.waterdu.aquagyms.ui.leaders;

import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.util.helpers.SpriteItemHelper;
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
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setRows(6)
                .setTitle(this.getDisplayName())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        for(int k = 0; k < this.data.getTeamSize(); k++) {
            int index = 30 + k + (k > 2 ? 6 : 0);
            PokemonData data = null;
            if(this.team.getPokemon().size() > k) {
                data = this.team.getPokemon().get(k);
            }
            if(data != null) {
                try {
                    buttons.add(Button.of(ChatFormatting.GOLD + data.getLoreName(),
                            data.getLoreString(), SpriteItemHelper.getPhoto(data.create()), index).build());
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            } else {
                buttons.add(Button.of(Config.format("noPokemon").prepend(ChatFormatting.YELLOW),
                        null, new ItemStack(PixelmonItems.poke_ball), index).build());
            }
        }

        NPCGym parent = this.data.getParent();
        EliteFour e4 = null;
        Text title = Config.format("leader");
        if(parent instanceof GymDataE4) {
            e4 = ((GymDataE4) parent).getParent();
            title = Config.format("eliteFour");
        } else if(parent instanceof GymDataChampion) {
            e4 = ((GymDataChampion) parent).getParent();
            title = Config.format("champion");
        }
        buttons.add(Button.of(parent.getQualifiedName(), TextHelper.START + Config.format("typing") +
                (e4 == null ? ((Gym) parent).getTypeString() : e4.getTypeString()), this.data.generateBadge(), 14).build());
        buttons.add(Button.of(TextHelper.START + ChatFormatting.AQUA + title + " " +
                (this.player == null ? Config.format("npc") : this.player.getName()), null,
                (this.player == null ? new ItemStack(Blocks.COMMAND_BLOCK) : this.player.getSkull()), 12).build());
    }

    public Text getDisplayName() {
        NPCGym parent = this.data.getParent();
        String name = this.player == null ? Config.format("npc").get() : this.player.getName();
        String facility = parent.getFacilityName().get();
        String ownership = "'" + (name.toCharArray()[name.length() - 1] == 's' ? "" : "s");
        return Config.format("viewTeam", name, ownership, facility);
    }
}
