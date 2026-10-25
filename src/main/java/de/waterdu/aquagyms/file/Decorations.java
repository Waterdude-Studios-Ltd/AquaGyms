package de.waterdu.aquagyms.file;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.AtlantisConfig;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.Decoration;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@AtlantisConfig(modID = AquaGyms.MODID, path = "decorations.json")
public class Decorations implements Configuration {

    private List<String> mainMenuDecorations = Lists.newArrayList();
    private List<String> categoriesDecorations = Lists.newArrayList();
    private List<String> badgesDecorations = Lists.newArrayList();
    private List<String> inQueueDecorations = Lists.newArrayList();
    private List<String> teamSelectionDecorations = Lists.newArrayList();
    private List<String> leadersDecorations = Lists.newArrayList();
    private List<String> gymsDecorations = Lists.newArrayList();
    private List<String> eliteFourDecorations = Lists.newArrayList();
    private List<String> eliteFoursDecorations = Lists.newArrayList();
    private List<String> eliteFourPreviewDecorations = Lists.newArrayList();

    public void createDecorations(Set<Button> buttons, int page) {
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
        for(String str : strings) {
            buttons.add(Decoration.from(str));
        }
    }
}
