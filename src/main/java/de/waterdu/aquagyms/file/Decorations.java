package de.waterdu.aquagyms.file;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Decoration;

import java.util.ArrayList;
import java.util.List;

@FileBackedObject(mod = AquaGyms.ID, path = "decorations.json")
public class Decorations implements Configuration {

    private List<String> mainMenuDecorations = new ArrayList<>();
    private List<String> categoriesDecorations = new ArrayList<>();
    private List<String> badgesDecorations = new ArrayList<>();
    private List<String> inQueueDecorations = new ArrayList<>();
    private List<String> teamSelectionDecorations = new ArrayList<>();
    private List<String> leadersDecorations = new ArrayList<>();
    private List<String> gymsDecorations = new ArrayList<>();
    private List<String> eliteFourDecorations = new ArrayList<>();
    private List<String> eliteFoursDecorations = new ArrayList<>();
    private List<String> eliteFourPreviewDecorations = new ArrayList<>();

    public void createDecorations(ButtonCollector buttons, int page) {
        List<String> strings;
        switch (page) {
            case 0:
                strings = this.mainMenuDecorations;
                break;
            case 1:
                strings = this.categoriesDecorations;
                break;
            case 2:
                strings = this.badgesDecorations;
                break;
            case 3:
                strings = this.inQueueDecorations;
                break;
            case 4:
                strings = this.teamSelectionDecorations;
                break;
            case 5:
                strings = this.leadersDecorations;
                break;
            case 6:
                strings = this.gymsDecorations;
                break;
            case 7:
                strings = this.eliteFourDecorations;
                break;
            case 8:
                strings = this.eliteFoursDecorations;
                break;
            case 9:
                strings = this.eliteFourPreviewDecorations;
                break;
            default:
                return;
        }
        for (var str : strings) {
            buttons.collect(Decoration.from(str));
        }
    }
}
