package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.USpecies;
import de.waterdu.atlantis.util.item.ItemUtils;

import java.util.Locale;
import java.util.Optional;

public class SpeciesAG implements Cloneable {

    private String species;
    private String ability = "";
    private String form = "";
    private String heldItem = "";

    public SpeciesAG() {}

    public SpeciesAG(String species, String ability, String form, String heldItem) {
        this.species = species;
        this.ability = ability;
        this.form = form;
        this.heldItem = heldItem;
    }

    public SpeciesAG(String species) {
        this.species = species;
    }

    public Optional<USpecies<?>> getPokemonSpecies() {
        return this.species != null && Mods.pokemon().hasSpecies(this.species) ? Optional.of(Mods.pokemon().species(this.species)) : Optional.empty();
    }

    public boolean matches(UPokemon<?> pokemon) {
        var species = this.getPokemonSpecies();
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

    public SpeciesAG clone() throws CloneNotSupportedException {
        return new SpeciesAG(this.species, this.ability, this.form, this.heldItem);
    }

    public String species() {
        return this.species;
    }

    public String ability() {
        return this.ability;
    }

    public String form() {
        return this.form;
    }

    public String heldItem() {
        return this.heldItem;
    }
}
