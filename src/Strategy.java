/**
 * Strategy interface for selecting the computer's move in Rock Paper Scissors.
 *
 * Implementations must return "R", "P", or "S".
 */
public interface Strategy {
    /**
     * Return the computer's move as "R", "P", or "S".
     *
     * @param playerMove the player's current move ("R","P","S")
     * @return the computer move ("R","P","S")
     */
    String getMove(String playerMove);
}
