package de.waterdu.aquagyms.exceptions;

public class GymTimeoutException extends Exception {

    public GymTimeoutException() {
        super("Gym failed to spawn NPC");
    }

    public GymTimeoutException(String message) {
        super(message);
    }
}
