import java.util.Random;

/**
 * RandomStrategy chooses uniformly among R, P, S.
 *
 * External class per assignment instructions.
 */
public class RandomStrategy implements Strategy {

    private final Random random = new Random();

    /**
     * Returns "R", "P", or "S" chosen uniformly at random.
     *
     * @param playerMove ignored
     * @return "R","P", or "S"
     */
    @Override
    public String getMove(String playerMove) {
        int pick = random.nextInt(3);
        switch (pick) {
            case 0: return "R";
            case 1: return "P";
            default: return "S";
        }
    }
}
