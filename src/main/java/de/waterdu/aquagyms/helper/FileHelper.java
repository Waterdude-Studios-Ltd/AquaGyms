package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.java.ExceptionUtils;

import java.io.File;
import java.util.UUID;

public final class FileHelper {

    public static File LOG_FILE;

    private FileHelper() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static void tidyGyms() {
        AquaGyms.CONFIG.enqueue(() -> {
            try {
                var config = Config.settings();
                for (var category : config.categories()) {
                    if (category.uuid() == null) {
                        category.setUuid(UUID.randomUUID());
                    }
                }

                for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
                    var allowed = gym.allowedDifficultyIds();
                    for (var difficulty : config.difficulties()) {
                        if ((allowed.isEmpty() || allowed.contains(difficulty.uuid())) && gym.data(difficulty) == null) {
                            gym.gymData().add(new GymData(difficulty, gym));
                        }
                    }

                    if (!allowed.isEmpty()) {
                        gym.gymData().removeIf(data -> !allowed.contains(data.difficultyId()));
                    }
                }

                AquaGyms.CONFIG.save(Settings.class);
                AquaGyms.CONFIG.save(Gym.class);
            } catch (Exception e) {
                TridentLogger.error("Failed to tidy gyms: difficulties/categories need reassignment!");
            }
        });
    }
}
