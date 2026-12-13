package de.waterdu.aquagyms.gym.structures.data;

import java.util.List;

/**
 * Counts the battles of a gym against one type of leader.
 */
public final class BattleStats {

    private int wins = 0;
    private int losses = 0;
    private int draws = 0;
    private int abnormals = 0;
    private int queues = 0;
    private int matches = 0;

    public void addWin() {
        this.wins++;
    }

    public void addLoss() {
        this.losses++;
    }

    public void addDraw() {
        this.draws++;
    }

    public void addAbnormal() {
        this.abnormals++;
    }

    public void addQueue() {
        this.queues++;
    }

    public void addMatch() {
        this.matches++;
    }

    public void reset() {
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
        this.abnormals = 0;
        this.queues = 0;
        this.matches = 0;
    }

    /**
     * Gets the lore lines that show the counts.
     *
     * @param label the type of leader, for example {@code NPC}
     * @return one line for each count
     */
    public List<String> lore(String label) {
        return List.of(
                "<gray>" + label + " Wins: <white>" + this.wins,
                "<gray>" + label + " Draws: <white>" + this.draws,
                "<gray>" + label + " Losses: <white>" + this.losses,
                "<gray>" + label + " Queues: <white>" + this.queues,
                "<gray>" + label + " Matches: <white>" + this.matches,
                "<gray>" + label + " Abnormals: <white>" + this.abnormals
        );
    }
}
