package de.waterdu.aquagyms.gym.structures.rules;

import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.registries.PixelmonSpecies;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Optional;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpeciesAG implements Cloneable {

    private String species;
    private int ability = -1;
    private String form = "";
    private String heldItem = "";

    public SpeciesAG(String species) {
        this.species = species;
        this.form = "";
        this.heldItem = "";
    }

    public Optional<Species> getPixelmonSpecies() {
        return PixelmonSpecies.fromName(this.species).getValue();
    }

    public SpeciesAG clone() throws CloneNotSupportedException {
        SpeciesAG species = new SpeciesAG();
        species.form = this.form;
        species.heldItem = this.heldItem;
        species.ability = this.ability;
        return species;
    }
}
