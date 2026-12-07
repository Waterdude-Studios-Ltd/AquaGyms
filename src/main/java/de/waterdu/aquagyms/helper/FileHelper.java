package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.atlantis.trident.TridentLogger;

import java.io.File;
import java.util.UUID;

public class FileHelper {

    public static File LOG_FILE;

    private FileHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void tidyGyms() {
        AquaGyms.CONFIG.enqueue(() -> {
            try {
                var config = Config.settings();
                for (var difficulty : config.difficulties()) {
                    if (difficulty.uuid() == null) {
                        difficulty.setUuid(UUID.randomUUID());
                    }
                }

                for (var difficulty : config.e4Difficulties()) {
                    if (difficulty.uuid() == null) {
                        difficulty.setUuid(UUID.randomUUID());
                    }
                }

                for (var category : config.categories()) {
                    if (category.uuid() == null) {
                        category.setUuid(UUID.randomUUID());
                    }
                }

                for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
                    gym.categoryObject();
                    for (var difficulty : config.difficulties()) {
                        var data = gym.data(difficulty);
                        if (data != null) {
                            data.difficulty();
                        }
                        if (gym.allowedDifficultyIDs().isEmpty() || gym.allowedDifficultyIDs().contains(difficulty.uuid())) {
                            if (data == null) {
                                gym.gymData().add(new GymData(difficulty, gym));
                            }
                        }
                    }

                    if (gym.allowedDifficulties() != null && !gym.allowedDifficulties().isEmpty()) {
                        for (int difficulty : gym.allowedDifficulties()) {
                            gym.allowedDifficultyIDs.add(config.difficulties().get(difficulty).uuid());
                        }
                        gym.setAllowedDifficulties(null);
                    }

                    if (!gym.allowedDifficultyIDs().isEmpty()) {
                        gym.gymData().removeIf(data -> !gym.allowedDifficultyIDs().contains(data.difficulty().uuid()));
                    }
                }

                for (var e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
                    e4.categoryObject();
                    for (var gde4 : e4.eliteFourData()) {
                        gde4.data().difficulty();
                    }
                    for (var gdc : e4.championData()) {
                        gdc.data().difficulty();
                    }

                    if (e4.allowedDifficulties() != null && !e4.allowedDifficulties().isEmpty()) {
                        for (int difficulty : e4.allowedDifficulties()) {
                            e4.allowedDifficultyIDs.add(config.e4Difficulties().get(difficulty).uuid());
                        }
                        e4.setAllowedDifficulties(null);
                    }
                }

                AquaGyms.CONFIG.save(Settings.class);
                AquaGyms.CONFIG.save(Gym.class);
                AquaGyms.CONFIG.save(EliteFour.class);
            } catch (Exception e) {
                TridentLogger.error("Failed to tidy gyms: difficulties/categories need reassignment!");
            }
        });
    }
}
