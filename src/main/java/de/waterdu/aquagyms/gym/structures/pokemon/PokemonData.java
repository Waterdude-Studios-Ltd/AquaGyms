package de.waterdu.aquagyms.gym.structures.pokemon;

import com.pixelmonmod.api.Flags;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.PokemonConverterFactory;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.pokemon.species.Stats;
import com.pixelmonmod.pixelmon.api.pokemon.stats.BattleStatsType;
import com.pixelmonmod.pixelmon.api.registries.PixelmonForms;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.battles.attacks.Attack;
import com.pixelmonmod.pixelmon.items.HeldItem;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.world.item.ItemStack;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PokemonData {

    public String data = "";

    public PokemonData(Pokemon copy) {
        this.data = PokemonConverterFactory.getExportText(copy);
    }

    public PokemonData(PokemonData copy) {
        this.data = copy.data;
    }

    public Pokemon create(GymData data) throws PokemonImportException {
        Pokemon pokemon = this.create();
        if(pokemon != null) {
            if(data.isRaiseToLevelCap() || data.isRaiseToLevelCapLeadersOnly()) {
                pokemon.setLevel(data.getLevelCap());
            }
            for(Attack attack : pokemon.getMoveset()) {
                if(attack != null) {
                    if (data.isMaxPP()) {
                        attack.ppLevel = 3;
                    }
                    attack.pp = attack.getMaxPP();
                }
            }
            pokemon.addFlag(Flags.NO_DROPS);
            pokemon.addFlag(Flags.UNTRADEABLE);
            pokemon.addFlag(Flags.UNBREEDABLE);
            pokemon.addFlag(Flags.UNCATCHABLE);
        }
        return pokemon;
    }

    public Pokemon create() throws PokemonImportException {
        return PokemonConverterFactory.importText(this.data);
    }

    public String getLoreName() throws PokemonImportException {
        Pokemon pokemon = this.create();
        if(pokemon == null) {
            return Config.format("noPokemon").get();
        }
        Species species = pokemon.getSpecies();
        Stats form = pokemon.getForm();
        return species.getLocalizedName() + (form.isForm(PixelmonForms.NONE) ? "" : "-" + form.getLocalizedName());
    }

    public String getLoreString() throws PokemonImportException {
        Pokemon pokemon = this.create();
        if(pokemon == null) {
            return "";
        }
        Stats stats = pokemon.getForm();
        StringBuilder moves = new StringBuilder();
        for(Attack attack : pokemon.getMoveset().attacks) {
            if(moves.length() > 0) {
                moves.append(ChatFormatting.GRAY);
                moves.append(", ");
            }
            if(attack != null) {
                moves.append(TypeHelper.getElementForType(attack.getActualMove().getAttackType()).getChatFormattingCode());
                moves.append(attack.getActualMove().getAttackName());
            } else {
                moves.append(ChatFormatting.DARK_GRAY).append("---");
            }
        }
        String item;
        HeldItem heldItem = pokemon.getHeldItemAsItemHeld();
        if(heldItem == null || heldItem == PixelmonItems.no_item) {
            item = Config.format("none").get();
        } else {
            ItemStack stack = new ItemStack(heldItem);
            item = stack.getHoverName().getString();
        }

        String type = TypeHelper.getElementForType(stats.getTypes().get(0)).getName().get();
        if(stats.getTypes().size() > 1) {
            type += ChatFormatting.GRAY + " + " + TypeHelper.getElementForType(stats.getTypes().get(1)).getName();
        }

        return TextHelper.START + type +
                TextHelper.NEWLINE + Config.format("level", pokemon.getPokemonLevel()) + TextHelper.NEWLINE +
                (pokemon.isShiny() ? TextHelper.NEWLINE + ChatFormatting.GOLD +
                        Config.format("shiny") + TextHelper.NEWLINE : "") +
                TextHelper.NEWLINE + Config.format("heldItem", item) +
                TextHelper.NEWLINE + Config.format("ability", pokemon.getAbility().getLocalizedName()) +
                TextHelper.NEWLINE + Config.format("nature", pokemon.getNature().getLocalizedName()) +
                TextHelper.NEWLINE + TextHelper.NEWLINE +
                Config.format("ivs") +
                ChatFormatting.RED + pokemon.getIVs().getStat(BattleStatsType.HP) + " " + 
                ChatFormatting.GOLD + pokemon.getIVs().getStat(BattleStatsType.ATTACK) + " " +
                ChatFormatting.YELLOW + pokemon.getIVs().getStat(BattleStatsType.DEFENSE) + " " +
                ChatFormatting.BLUE + pokemon.getIVs().getStat(BattleStatsType.SPECIAL_ATTACK) + " " +
                ChatFormatting.GREEN + pokemon.getIVs().getStat(BattleStatsType.SPECIAL_DEFENSE) + " " +
                ChatFormatting.LIGHT_PURPLE + pokemon.getIVs().getStat(BattleStatsType.SPEED) + TextHelper.NEWLINE +
                Config.format("evs") +
                ChatFormatting.RED + pokemon.getEVs().getStat(BattleStatsType.HP) + " " +
                ChatFormatting.GOLD + pokemon.getEVs().getStat(BattleStatsType.ATTACK) + " " +
                ChatFormatting.YELLOW + pokemon.getEVs().getStat(BattleStatsType.DEFENSE) + " " +
                ChatFormatting.BLUE + pokemon.getEVs().getStat(BattleStatsType.SPECIAL_ATTACK) + " " +
                ChatFormatting.GREEN + pokemon.getEVs().getStat(BattleStatsType.SPECIAL_DEFENSE) + " " +
                ChatFormatting.LIGHT_PURPLE + pokemon.getEVs().getStat(BattleStatsType.SPEED) +
                TextHelper.NEWLINE + TextHelper.NEWLINE +
                Config.format("moves") + ChatFormatting.WHITE + moves;
    }
}
