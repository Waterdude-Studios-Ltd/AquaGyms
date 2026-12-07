package de.waterdu.aquagyms.gym.structures.rules;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.PokemonItems;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Allowance implements Cloneable {

    private int count = 0;
    private List<SpeciesAG> species = Lists.newArrayList();

    public Allowance(int count, SpeciesAG... species) {
        this.count = count;
        this.species.addAll(Lists.newArrayList(species));
    }

    public Allowance clone() throws CloneNotSupportedException {
        Allowance allowance = new Allowance();
        allowance.count = this.count;
        List<SpeciesAG> species = Lists.newCopyOnWriteArrayList(this.species);
        for (SpeciesAG speciesAG : species) {
            allowance.species.add(speciesAG.clone());
        }
        return allowance;
    }

    public String checkValidity(List<? extends UPokemon<?>> team) {
        int seen = 0;
        outer:
        for (var pokemon : team) {
            if (!pokemon.isEgg()) {
                for (SpeciesAG species : this.species) {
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
        StringBuilder builder = new StringBuilder();
        for (SpeciesAG species : this.species) {
            if (species.getPokemonSpecies().isPresent()) {
                if (builder.length() != 0) {
                    builder.append(", ");
                }
                if (!species.getAbility().isEmpty()) {
                    var ability = Mods.pokemon().ability(species.getAbility());
                    builder.append(ability == null ? species.getAbility() : ability.displayName().getString()).append(" ");
                }
                builder.append(species.getSpecies());
                if (!species.getForm().isEmpty()) {
                    builder.append("-").append(species.getForm());
                }
                if (!species.getHeldItem().isEmpty()) {
                    var item = ConfigurableItemStack.of(PokemonItems.namespace() + ":" + species.getHeldItem()).stack();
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
