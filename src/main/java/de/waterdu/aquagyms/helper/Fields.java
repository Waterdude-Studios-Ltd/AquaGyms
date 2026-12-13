package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.java.ExceptionUtils;

import java.lang.reflect.Field;

/**
 * Finds the fields that the editors change.
 */
public final class Fields {

    private Fields() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    /**
     * Gets a field that the class or one of its superclasses declares, and makes it accessible. The editors use this to
     * change private fields.
     *
     * @param type the class to start the search at
     * @param name the name of the field
     * @return the accessible field
     * @throws IllegalArgumentException if no class in the hierarchy declares the field
     */
    public static Field of(Class<?> type, String name) {
        for (var current = type; current != null; current = current.getSuperclass()) {
            for (var field : current.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        throw new IllegalArgumentException(type.getName() + " has no field " + name);
    }
}
