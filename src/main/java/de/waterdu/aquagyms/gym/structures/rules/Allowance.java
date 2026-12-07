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
import java.util.concurrent.CopyOnWriteArrayList;

public class Allowance implements Cloneable {

    private int count = 0;
    private List<SpeciesAG> species = new ArrayList<>();

    public Allowance() {}

    public Allowance(int count, SpeciesAG... species) {
        this.count = count;
        this.species.addAll(Arrays.asList(species));
    }

    public Allowance clone() throws CloneNotSupportedException {
        var allowance = new Allowance();
        allowance.count = this.count;
        List<SpeciesAG> species = new CopyOnWriteArrayList<>(this.species);
        for (var speciesAG : species) {
            allowance.species.add(speciesAG.clone());
        }
        return allowance;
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
        return seen > this.count ? Config.format("allowanceViolation", this.count, this.getList()).get() : "";
    }

    public String getList() {
        var builder = new StringBuilder();
        for (var species : this.species) {
            if (species.getPokemonSpecies().isPresent()) {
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

    public int count() {
        return this.count;
    }

    public List<SpeciesAG> species() {
        return this.species;
    }
}
