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
                Settings config = Config.settings();
                for (Difficulty difficulty : config.getDifficulties()) {
                    if (difficulty.getUuid() == null) {
                        difficulty.setUuid(UUID.randomUUID());
                    }
                }

                for (Difficulty difficulty : config.getE4Difficulties()) {
                    if (difficulty.getUuid() == null) {
                        difficulty.setUuid(UUID.randomUUID());
                    }
                }

                for (Category category : config.getCategories()) {
                    if (category.getUuid() == null) {
                        category.setUuid(UUID.randomUUID());
                    }
                }

                for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
                    gym.getCategoryObject();
                    for (Difficulty difficulty : config.getDifficulties()) {
                        GymData data = gym.getData(difficulty);
                        if (data != null) {
                            data.getDifficulty();
                        }
                        if (gym.getAllowedDifficultyIDs().isEmpty() || gym.getAllowedDifficultyIDs().contains(difficulty.getUuid())) {
                            if (data == null) {
                                gym.getGymData().add(new GymData(difficulty, gym));
                            }
                        }
                    }

                    if (gym.getAllowedDifficulties() != null && !gym.getAllowedDifficulties().isEmpty()) {
                        for (int difficulty : gym.getAllowedDifficulties()) {
                            gym.allowedDifficultyIDs.add(config.getDifficulties().get(difficulty).getUuid());
                        }
                        gym.setAllowedDifficulties(null);
                    }

                    if (!gym.getAllowedDifficultyIDs().isEmpty()) {
                        gym.getGymData().removeIf(data -> !gym.getAllowedDifficultyIDs().contains(data.getDifficulty().getUuid()));
                    }
                }

                for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
                    e4.getCategoryObject();
                    for (GymDataE4 gde4 : e4.getEliteFourData()) {
                        gde4.getData().getDifficulty();
                    }
                    for (GymDataChampion gdc : e4.getChampionData()) {
                        gdc.getData().getDifficulty();
                    }

                    if (e4.getAllowedDifficulties() != null && !e4.getAllowedDifficulties().isEmpty()) {
                        for (int difficulty : e4.getAllowedDifficulties()) {
                            e4.allowedDifficultyIDs.add(config.getE4Difficulties().get(difficulty).getUuid());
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
