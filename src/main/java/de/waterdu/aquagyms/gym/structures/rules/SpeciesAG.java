package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.USpecies;
import de.waterdu.atlantis.util.item.ItemUtils;

import java.util.Locale;
import java.util.Optional;

/**
 * A species that a rule bans or limits. An empty ability, form or held item matches any.
 *
 * @param species the name of the species
 * @param ability the ability, or an empty string
 * @param form the form, or an empty string
 * @param heldItem the held item without its namespace, or an empty string
 */
public record SpeciesAG(String species, String ability, String form, String heldItem) {

    public SpeciesAG {
        ability = ability == null ? "" : ability;
        form = form == null ? "" : form;
        heldItem = heldItem == null ? "" : heldItem;
    }

    public SpeciesAG(String species) {
        this(species, "", "", "");
    }

    public Optional<USpecies<?>> pokemonSpecies() {
        return this.species != null && Mods.pokemon().hasSpecies(this.species) ? Optional.of(Mods.pokemon().species(this.species)) : Optional.empty();
    }

    public boolean matches(UPokemon<?> pokemon) {
        var species = this.pokemonSpecies();
        if (species.isEmpty() || !pokemon.species().is(species.get())) {
            return false;
        }
        if (!this.form.isEmpty() && !SpeciesAG.normalise(this.form).equals(SpeciesAG.normalise(pokemon.form().name()))) {
            return false;
        }
        if (!this.heldItem.isEmpty()) {
            var held = pokemon.heldItem();
            if (held.isEmpty() || !SpeciesAG.normalise(ItemUtils.id(held.getItem()).replaceFirst(".*:", "")).equals(SpeciesAG.normalise(this.heldItem))) {
                return false;
            }
        }
        return this.ability.isEmpty() || SpeciesAG.normalise(this.ability).equals(SpeciesAG.normalise(pokemon.ability().name()));
    }

    private static String normalise(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
