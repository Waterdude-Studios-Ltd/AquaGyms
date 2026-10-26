package de.waterdu.aquagyms.exceptions;

public class PokemonImportException extends Exception {

    public PokemonImportException(String text) {
        super("Unable to import Pokémon from: " + text);
    }
}
