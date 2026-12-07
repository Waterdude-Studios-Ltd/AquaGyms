package de.waterdu.aquagyms.helper;

import lombok.SneakyThrows;

import java.lang.reflect.Field;

public final class ReflectionHelper {

    private ReflectionHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    /**
     * Gets a field that a class declares. Click handlers use it, because they cannot throw a checked exception.
     *
     * @param type the class that declares the field
     * @param name the name of the field
     * @return the field
     */
    @SneakyThrows
    public static Field field(Class<?> type, String name) {
        return type.getDeclaredField(name);
    }
}
