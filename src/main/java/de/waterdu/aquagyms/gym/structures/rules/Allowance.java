package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.PokemonItems;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Limits how many Pokémon of some species a team can have.
 *
 * @param count the most Pokémon of the species that a team can have
 * @param species the species that the limit counts
 */
public record Allowance(int count, List<SpeciesAG> species) {

    public Allowance {
        species = species == null ? new ArrayList<>() : species;
    }

    public Allowance(int count, SpeciesAG... species) {
        this(count, new ArrayList<>(Arrays.asList(species)));
    }

    /**
     * @return a copy with its own list of species
     */
    public Allowance copy() {
        return new Allowance(this.count, new ArrayList<>(this.species));
    }

    public String checkValidity(List<? extends UPokemon<?>> team) {
        var seen = 0;
        outer:
        for (var pokemon : team) {
            if (!pokemon.isEgg()) {
                for (var species : this.species) {
                    if (species.matches(pokemon)) {
                        seen++;
                        if (seen > this.count) {
                            break outer;
                        }
                    }
                }
            }
        }
        return seen > this.count ? Config.format("allowanceViolation", this.count, this.list()).get() : "";
    }

    public String list() {
        var builder = new StringBuilder();
        for (var species : this.species) {
            if (species.pokemonSpecies().isPresent()) {
                if (builder.length() != 0) {
                    builder.append(", ");
                }
                if (!species.ability().isEmpty()) {
                    var ability = Mods.pokemon().ability(species.ability());
                    builder.append(ability == null ? species.ability() : ability.displayName().getString()).append(" ");
                }
                builder.append(species.species());
                if (!species.form().isEmpty()) {
                    builder.append("-").append(species.form());
                }
                if (!species.heldItem().isEmpty()) {
                    var item = ConfigurableItemStack.of(PokemonItems.namespace() + ":" + species.heldItem()).stack();
                    if (!item.isEmpty()) {
                        builder.append(" w/ ").append(item.getHoverName().getString());
                    }
                }
            } else {
                TridentLogger.warn("Invalid allowance spotted!");
            }
        }
        return builder.toString();
    }
}
