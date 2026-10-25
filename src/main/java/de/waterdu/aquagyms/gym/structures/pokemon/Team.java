package de.waterdu.aquagyms.gym.structures.pokemon;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.PokemonConverterFactory;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.api.storage.TrainerPartyStorage;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    public List<PokemonData> pokemon = Lists.newArrayList();
    public String pokepaste = "";
    public boolean locked = false;

    public Team(List<PokemonData> pokemon, boolean locked) {
        this.pokemon = pokemon;
        this.pokepaste = "";
        this.locked = locked;
    }

    public Team(Pokemon[] team, boolean locked) {
        for(Pokemon pokemon : team) {
            if(pokemon != null) {
                this.pokemon.add(new PokemonData(pokemon));
            }
        }
        this.locked = locked;
    }

    public Team(Team copyTeam) {
        this(copyTeam, copyTeam);
    }

    public Team(Team copyTeam, Team copySettings) {
        this.pokemon = Lists.newArrayList();
        for(PokemonData data : copyTeam.pokemon) {
            this.pokemon.add(new PokemonData(data));
        }
        this.pokepaste = "";
        this.locked = copySettings.locked;
    }

    public void parsePokepaste(boolean clear) {
        if(!this.pokepaste.isEmpty()) {
            if(this.pokepaste.matches("https:\\/\\/.+") && !this.pokepaste.matches("https:\\/\\/.+\\/raw")) {
                this.pokepaste = this.pokepaste + "/raw";
            }
            if(this.pokepaste.endsWith("/raw")) {
                try {
                    if(clear) {
                        this.pokemon.clear();
                    }
                    URL url = new URL(this.pokepaste);
                    try(BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()))) {
                        String line;
                        StringBuilder builder = new StringBuilder();
                        while ((line = reader.readLine()) != null) {
                            if (line.trim().isEmpty()) {
                                Pokemon pokemon = PokemonConverterFactory.importText(builder.toString());
                                if (pokemon != null) {
                                    this.pokemon.add(new PokemonData(pokemon));
                                }
                                builder = new StringBuilder();
                            } else {
                                if (builder.length() > 0) {
                                    builder.append("\n");
                                }
                                builder.append(line);
                            }
                        }
                        String last = builder.toString();
                        if(!last.isEmpty() && last.split("\n").length > 0) {
                            Pokemon pokemon = PokemonConverterFactory.importText(builder.toString());
                            if (pokemon != null) {
                                this.pokemon.add(new PokemonData(pokemon));
                            }
                        }
                        this.pokepaste = "";
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                AquaGyms.LOG.error("Invalid PokePaste URL!");
            }
        }
    }

    public void set(int index, PokemonData data) {
        this.pokemon.set(index, data);
    }

    public void add(PokemonData data) {
        this.pokemon.add(data);
    }

    public Pokemon[] get(GymData data) throws PokemonImportException {
        Pokemon[] pokemon = new Pokemon[data.getTeamSize()];
        Arrays.fill(pokemon, null);
        int index = 0;
        for(PokemonData pd : this.pokemon) {
            pokemon[index] = pd.create(data);
            index++;
            if(index >= data.getTeamSize()) {
                break;
            }
        }
        return pokemon;
    }

    public void apply(NPCTrainer trainer, GymData gymData) throws PokemonImportException {
        TrainerPartyStorage tps = trainer.getPokemonStorage();
        tps.set(5, null);
        tps.set(4, null);
        tps.set(3, null);
        tps.set(2, null);
        tps.set(1, null);
        tps.set(0, null);
        int index = 0;
        for(PokemonData data : this.pokemon) {
            Pokemon pokemon = data.create(gymData);
            tps.set(index, pokemon);
            index++;
            if(index >= gymData.getTeamSize()) {
                break;
            }
        }
    }

    public void apply(PlayerReference player) throws PokemonImportException {
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        Pokemon[] pokemon = new Pokemon[this.pokemon.size()];
        for(int i = 0; i < this.pokemon.size(); i++) {
            pokemon[i] = this.pokemon.get(i).create();
        }
        pps.setInTemporaryMode(true, Color.CYAN, pokemon);
    }

    public void copy(PlayerReference player, boolean clear) {
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        if(clear) {
            this.pokemon.clear();
        }
        for(Pokemon pokemon : pps.getTeam()) {
            this.pokemon.add(new PokemonData(pokemon));
        }
    }

    public boolean valid() {
        return !this.pokemon.isEmpty();
    }
}
