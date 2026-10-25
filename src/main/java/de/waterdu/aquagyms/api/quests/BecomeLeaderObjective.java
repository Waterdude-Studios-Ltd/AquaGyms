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

import java.util.UUID;

public class BecomeLeaderObjective implements IObjective {

    private static final String ZERO_UUID_STRING = "00000000-0000-0000-0000-000000000000";
    private static final UUID ZERO_UUID = UUID.fromString(ZERO_UUID_STRING);

    public static final String IDENTIFIER = "BECOME_LEADER";

    @Override
    public String identifier() {
        return IDENTIFIER;
    }

    @Override
    public Arguments parse(Quest quest, Stage stage, ArgsIn argsIn) {
        boolean hasArg = !argsIn.get(0).equalsIgnoreCase("-");
        return Arguments.create(
                Argument.from(hasArg ? argsIn.get(0) : ZERO_UUID_STRING, UUID::fromString)
        );
    }

    @Override
    public boolean test(Stage stage, QuestData data, QuestProgress progress, Objective objective,
                        Arguments arguments, Context context) {
        UUID aUUID = arguments.value(0, progress);
        UUID cUUID = context.get(0);
        return aUUID.equals(ZERO_UUID) || aUUID.equals(cUUID);
    }
}
