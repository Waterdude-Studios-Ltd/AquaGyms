package de.waterdu.aquagyms.gym.structures.pokemon;

import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.entity.UTrainer;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Team {

    public List<PokemonData> pokemon = new ArrayList<>();
    public String pokepaste = "";
    public boolean locked = false;

    public Team() {}

    public Team(List<PokemonData> pokemon, boolean locked) {
        this.pokemon = pokemon;
        this.pokepaste = "";
        this.locked = locked;
    }

    public static Team of(List<? extends UPokemon<?>> team, boolean locked) {
        var pokemon = new ArrayList<PokemonData>();
        for (var member : team) {
            pokemon.add(new PokemonData(member));
        }
        return new Team(pokemon, locked);
    }

    public Team(Team copyTeam) {
        this(copyTeam, copyTeam);
    }

    public Team(Team copyTeam, Team copySettings) {
        this.pokemon = new ArrayList<>();
        for (var data : copyTeam.pokemon) {
            this.pokemon.add(new PokemonData(data));
        }
        this.pokepaste = "";
        this.locked = copySettings.locked;
    }

    public void parsePokepaste(boolean clear) {
        if (!this.pokepaste.isEmpty()) {
            if (this.pokepaste.matches("https:\\/\\/.+") && !this.pokepaste.matches("https:\\/\\/.+\\/raw")) {
                this.pokepaste = this.pokepaste + "/raw";
            }
            if (this.pokepaste.endsWith("/raw")) {
                try (var stream = URI.create(this.pokepaste).toURL().openStream()) {
                    var text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                    if (clear) {
                        this.pokemon.clear();
                    }
                    for (var pokemon : PokemonData.importAll(text)) {
                        this.pokemon.add(new PokemonData(pokemon));
                    }
                    this.pokepaste = "";
                } catch (Exception ex) {
                    TridentLogger.error("Unable to read PokePaste " + this.pokepaste, ex);
                }
            } else {
                TridentLogger.error("Invalid PokePaste URL!");
            }
        }
    }

    public void set(int index, PokemonData data) {
        this.pokemon.set(index, data);
    }

    public void add(PokemonData data) {
        this.pokemon.add(data);
    }

    public List<UPokemon<?>> get(GymData data) throws PokemonImportException {
        var pokemon = new ArrayList<UPokemon<?>>();
        for (var pd : this.pokemon) {
            if (pokemon.size() >= data.teamSize()) {
                break;
            }
            pokemon.add(pd.create(data));
        }
        return pokemon;
    }

    public void apply(UTrainer<?> trainer, GymData gymData) throws PokemonImportException {
        trainer.setTeam(this.get(gymData));
    }

    public void copy(PlayerReference player, boolean clear) {
        if (clear) {
            this.pokemon.clear();
        }
        for (var pokemon : Mods.pokemon().party(player).all()) {
            this.pokemon.add(new PokemonData(pokemon));
        }
    }

    public boolean valid() {
        return !this.pokemon.isEmpty();
    }

    public List<PokemonData> pokemon() {
        return this.pokemon;
    }

    public void setPokepaste(String pokepaste) {
        this.pokepaste = pokepaste;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
