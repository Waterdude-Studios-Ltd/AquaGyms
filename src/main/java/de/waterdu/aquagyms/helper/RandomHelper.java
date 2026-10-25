package de.waterdu.aquagyms.helper;

import java.util.Collection;
import java.util.Iterator;
import java.util.Random;

public class RandomHelper {

    private static final Random RANDOM = new Random();

    private RandomHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static int nextInt(int bound) {
        return RANDOM.nextInt(bound);
    }

    public static float nextFloat() { return RANDOM.nextFloat(); }

    public static <T> T getRandomElementFromCollection(Collection<T> set) {
        int index = RandomHelper.nextInt(set.size());
        Iterator<T> iterator = set.iterator();
        for (int i = 0; i < index; i++) {
            iterator.next();
        }
        return iterator.next();
    }
}
