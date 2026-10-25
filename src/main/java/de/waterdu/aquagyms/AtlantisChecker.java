package de.waterdu.aquagyms;

public class AtlantisChecker {

    private AtlantisChecker() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void check() throws AtlantisNotFoundException {
        try {
            Class.forName("de.waterdu.atlantis.Atlantis");
        } catch (ClassNotFoundException e) {
            throw new AtlantisNotFoundException();
        }
    }

    public static class AtlantisNotFoundException extends Exception {
        private AtlantisNotFoundException() {
            super("Atlantis not found! Please get it at https://www.curseforge.com/minecraft/mc-mods/atlantis-api");
        }
    }
}
