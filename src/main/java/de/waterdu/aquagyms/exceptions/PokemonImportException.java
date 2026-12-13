package de.waterdu.aquagyms.exceptions;

public final class PokemonImportException extends RuntimeException {

    public PokemonImportException(String text) {
        super("Unable to import Pokémon from: " + text);
    }
}
