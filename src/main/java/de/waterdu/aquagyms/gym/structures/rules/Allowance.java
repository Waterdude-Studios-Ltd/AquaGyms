package de.waterdu.aquagyms.gym.structures.rules;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.ability.Ability;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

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

    public String checkValidity(PlayerPartyStorage pps) {
        int seen = 0;
        outer:
        for(Pokemon pokemon : pps.getAll()) {
            if(pokemon != null && !pokemon.isEgg()) {
                for(SpeciesAG species : this.species) {
                    if(species.getSpecies() != null) {
                        if (pokemon.getSpecies().is(species.getPixelmonSpecies())) {
                            if (species.getForm().isEmpty() ||
                                    species.getForm().equalsIgnoreCase(pokemon.getForm().getName().replace("-", ""))) {
                                String heldItem = pokemon.getHeldItem().getItem().builtInRegistryHolder().key().location().getPath();
                                if (species.getHeldItem().isEmpty() ||
                                        species.getHeldItem().equalsIgnoreCase(heldItem.replace("-", ""))) {
                                    if (species.getAbility() == -1 || species.getAbility() == pokemon.getForm().getAbilities().getAbilitySlot(pokemon.getAbility())) {
                                        seen++;
                                        if (seen > this.count) {
                                            break outer;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return seen > this.count ? Config.format("allowanceViolation", this.count, this.getList()).get() : "";
    }

    public String getList() {
        StringBuilder builder = new StringBuilder();
        for(SpeciesAG species : this.species) {
            if(species.getSpecies() != null) {
                species.getPixelmonSpecies().ifPresent(s -> {
                    if (builder.length() != 0) {
                        builder.append(", ");
                    }
                    if (species.getAbility() > -1) {
                        Ability ability = s.getForm(species.getForm()).getAbilities().resolveFromOldStyleSlot(species.getAbility());
                        if(ability != null) {
                            builder.append(ability.getLocalizedName()).append(" ");
                        }
                    }
                    builder.append(species.getSpecies());
                    if (!species.getForm().isEmpty()) {
                        builder.append("-").append(species.getForm());
                    }
                    if (!species.getHeldItem().isEmpty()) {
                        Item item = ParsedItemStack.of("pixelmon:" + species.getHeldItem()).stack().getItem();
                        if(item != null) {
                            builder.append(" w/ ").append(Component.translatable(item.getDescriptionId()).getString());
                        }
                    }
                });
            } else {
                AquaGyms.LOG.warn("Invalid allowance spotted!");
            }
        }
        return builder.toString();
    }
}
