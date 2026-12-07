package de.waterdu.aquagyms.gym.structures.pokemon;

import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.util.ShowdownFormat;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.stats.UStat;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.stats.UStatsStore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PokemonData {

    private static final String[] STAT_COLOURS = {
            ChatFormatting.RED.toString(), ChatFormatting.GOLD.toString(), ChatFormatting.YELLOW.toString(),
            ChatFormatting.BLUE.toString(), ChatFormatting.GREEN.toString(), ChatFormatting.LIGHT_PURPLE.toString()
    };
    private static final String[] STATS = {UStat.HP, UStat.ATTACK, UStat.DEFENSE, UStat.SPECIAL_ATTACK, UStat.SPECIAL_DEFENSE, UStat.SPEED};

    public String data = "";

    public PokemonData(UPokemon<?> copy) {
        this.data = ShowdownFormat.write(copy);
    }

    public PokemonData(PokemonData copy) {
        this.data = copy.data;
    }

    public UPokemon<?> create(GymData data) throws PokemonImportException {
        var pokemon = this.create();
        if (data.isRaiseToLevelCap() || data.isRaiseToLevelCapLeadersOnly()) {
            pokemon.setLevel(data.getLevelCap());
        }
        for (var move : pokemon.moveset().moves()) {
            if (data.isMaxPP()) {
                move.setPPUps(3);
            }
            move.restorePP();
        }
        pokemon.setTradeable(false);
        return pokemon;
    }

    public UPokemon<?> create() throws PokemonImportException {
        return PokemonData.importAll(this.data).getFirst();
    }

    /**
     * Imports every set in Showdown text, throwing if none could be read.
     */
    public static List<UPokemon<?>> importAll(String text) throws PokemonImportException {
        var pokemon = ShowdownFormat.read(Mods.pokemon(), text, Config.settings().getFormRemappings());
        if (pokemon.isEmpty()) {
            throw new PokemonImportException(text);
        }
        return pokemon;
    }

    public String getLoreName() throws PokemonImportException {
        var pokemon = this.create();
        var form = pokemon.form();
        var defaultForm = pokemon.species().defaultForm();
        return pokemon.species().displayName().getString() + (form.name().equalsIgnoreCase(defaultForm.name()) ? "" : "-" + form.name());
    }

    public String getLoreString() throws PokemonImportException {
        var pokemon = this.create();
        var moves = new StringBuilder();
        var moveList = pokemon.moveset().moves();
        for (var i = 0; i < 4; i++) {
            if (!moves.isEmpty()) {
                moves.append(ChatFormatting.GRAY);
                moves.append(", ");
            }
            if (i < moveList.size()) {
                var move = moveList.get(i);
                moves.append(TypeHelper.getElementForType(move.template().elementalType()).getChatFormattingCode());
                moves.append(move.template().displayName().getString());
            } else {
                moves.append(ChatFormatting.DARK_GRAY).append("---");
            }
        }
        var held = pokemon.heldItem();
        var item = held.isEmpty() ? Config.format("none").get() : held.getHoverName().getString();

        var types = pokemon.types();
        var type = types.isEmpty() ? "" : TypeHelper.getElementForType(types.getFirst()).getName().get();
        if (types.size() > 1) {
            type += ChatFormatting.GRAY + " + " + TypeHelper.getElementForType(types.get(1)).getName();
        }

        return TextHelper.START + type +
                TextHelper.NEWLINE + Config.format("level", pokemon.level()) + TextHelper.NEWLINE +
                (pokemon.isShiny() ? TextHelper.NEWLINE + ChatFormatting.GOLD +
                        Config.format("shiny") + TextHelper.NEWLINE : "") +
                TextHelper.NEWLINE + Config.format("heldItem", item) +
                TextHelper.NEWLINE + Config.format("ability", pokemon.ability().displayName().getString()) +
                TextHelper.NEWLINE + Config.format("nature", pokemon.effectiveNature().displayName().getString()) +
                TextHelper.NEWLINE + TextHelper.NEWLINE +
                Config.format("ivs") + PokemonData.stats(pokemon.ivs()) + TextHelper.NEWLINE +
                Config.format("evs") + PokemonData.stats(pokemon.evs()) +
                TextHelper.NEWLINE + TextHelper.NEWLINE +
                Config.format("moves") + ChatFormatting.WHITE + moves;
    }

    private static String stats(UStatsStore<?> store) {
        var builder = new StringBuilder();
        for (var i = 0; i < STATS.length; i++) {
            var stat = Mods.pokemon().stat(STATS[i]);
            if (stat != null) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append(STAT_COLOURS[i]).append(store.get(stat));
            }
        }
        return builder.toString();
    }
}
