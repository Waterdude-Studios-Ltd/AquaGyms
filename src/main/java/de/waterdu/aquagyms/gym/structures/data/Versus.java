package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the battle rules, commands and stats of a gym against one type of leader: a player or an NPC.
 */
public final class Versus {

    private BattleRulesAG rules = new BattleRulesAG();
    private List<RewardCommand> challengeCommands = new ArrayList<>();
    private List<RewardCommand> startCommands = new ArrayList<>();
    private List<RewardCommand> challengerWinCommands = new ArrayList<>();
    private List<RewardCommand> challengerLoseCommands = new ArrayList<>();
    private BattleStats stats = new BattleStats();

    public Versus() {}

    /**
     * Copies the rules and the commands. The copy starts with no stats.
     *
     * @param copy the settings to copy
     */
    public Versus(Versus copy) {
        this.rules = copy.rules.copy();
        this.challengeCommands = Versus.copy(copy.challengeCommands);
        this.startCommands = Versus.copy(copy.startCommands);
        this.challengerWinCommands = Versus.copy(copy.challengerWinCommands);
        this.challengerLoseCommands = Versus.copy(copy.challengerLoseCommands);
    }

    private static List<RewardCommand> copy(List<RewardCommand> commands) {
        var copy = new ArrayList<RewardCommand>();
        for (var command : commands) {
            copy.add(new RewardCommand(command));
        }
        return copy;
    }

    public BattleRulesAG rules() {
        return this.rules;
    }

    public void setRules(BattleRulesAG rules) {
        this.rules = rules;
    }

    /**
     * @return the commands that run when a challenger joins the queue
     */
    public List<RewardCommand> challengeCommands() {
        return this.challengeCommands;
    }

    /**
     * @return the commands that run when the battle starts
     */
    public List<RewardCommand> startCommands() {
        return this.startCommands;
    }

    /**
     * @return the commands that run when the challenger wins
     */
    public List<RewardCommand> challengerWinCommands() {
        return this.challengerWinCommands;
    }

    /**
     * @return the commands that run when the challenger loses
     */
    public List<RewardCommand> challengerLoseCommands() {
        return this.challengerLoseCommands;
    }

    public BattleStats stats() {
        return this.stats;
    }
}
