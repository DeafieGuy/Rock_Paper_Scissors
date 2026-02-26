import java.util.Random;

/**
 * CheatStrategy: up to 10% of the time picks the winning symbol against the player's current move,
 * otherwise picks randomly.
 *
 * External class per assignment instructions.
 */
public class CheatStrategy implements Strategy {

    private final Random random = new Random();
    private final RandomStrategy fallback = new RandomStrategy();

    /**
     * With probability 0.10 returns the winning symbol against playerMove; otherwise random.
     *
     * @param playerMove the player's current move ("R","P","S")
     * @return computer move "R","P","S"
     */
    @Override
    public String getMove(String playerMove) {
        if (playerMove == null) {
            return fallback.getMove(null);
        }
        if (random.nextDouble() < 0.10) {
            switch (playerMove) {
                case "R": return "P"; // Paper beats Rock
                case "P": return "S"; // Scissors beat Paper
                case "S": return "R"; // Rock beats Scissors
                default:  return fallback.getMove(null);
            }
        } else {
            return fallback.getMove(null);
        }
    }
}
