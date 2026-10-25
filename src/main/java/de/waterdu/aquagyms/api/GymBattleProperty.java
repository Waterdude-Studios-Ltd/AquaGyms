package de.waterdu.aquagyms.api;

import com.pixelmonmod.pixelmon.battles.api.rules.BattleProperty;
import com.pixelmonmod.pixelmon.battles.api.rules.BattleRuleRegistry;
import com.pixelmonmod.pixelmon.battles.api.rules.PropertyValue;
import com.pixelmonmod.pixelmon.battles.api.rules.property.type.AbstractBooleanProperty;
import com.pixelmonmod.pixelmon.battles.api.rules.value.BooleanValue;

import java.util.Optional;

public class GymBattleProperty extends AbstractBooleanProperty {

    public static BattleProperty<Boolean> PROPERTY;

    @Override
    public String getId() {
        return "AquaGymsBattle";
    }

    @Override
    public boolean requiredByClient() {
        return false;
    }

    @Override
    public Optional<PropertyValue<Boolean>> getDefault() {
        return Optional.of(new BooleanValue(false));
    }

    public static void register() {
        GymBattleProperty.PROPERTY = BattleRuleRegistry.register(new GymBattleProperty());
    }
}
