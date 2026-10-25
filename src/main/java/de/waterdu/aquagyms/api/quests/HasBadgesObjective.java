package de.waterdu.aquagyms.api.quests;

import com.pixelmonmod.pixelmon.quests.QuestProgress;
import com.pixelmonmod.pixelmon.quests.objectives.IObjective;
import com.pixelmonmod.pixelmon.quests.objectives.Objective;
import com.pixelmonmod.pixelmon.quests.quest.ArgsIn;
import com.pixelmonmod.pixelmon.quests.quest.Argument;
import com.pixelmonmod.pixelmon.quests.quest.Arguments;
import com.pixelmonmod.pixelmon.quests.quest.Context;
import com.pixelmonmod.pixelmon.quests.quest.Quest;
import com.pixelmonmod.pixelmon.quests.quest.Stage;
import com.pixelmonmod.pixelmon.storage.playerData.QuestData;
import de.waterdu.aquagyms.file.Player;

public class HasBadgesObjective implements IObjective {

    public static final String IDENTIFIER = "HAS_BADGES";

    @Override
    public String identifier() {
        return IDENTIFIER;
    }

    @Override
    public Arguments parse(Quest quest, Stage stage, ArgsIn argsIn) {
        return Arguments.create(
                Argument.from(argsIn.get(0), Integer::parseInt)
        );
    }

    @Override
    public boolean test(Stage stage, QuestData data, QuestProgress progress, Objective objective,
                        Arguments arguments, Context context) {
        Player pd = context.get(0);
        int badges = arguments.value(0, progress);
        return pd.getBadgeStrings().size() >= badges;
    }
}
