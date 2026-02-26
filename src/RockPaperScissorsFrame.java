import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * RockPaperScissorsFrame builds the GUI and coordinates play between the player
 * and the computer strategies. It uses a single random integer 1-100 to select
 * the strategy according to the specified probability ranges.
 */
public class RockPaperScissorsFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField playerWinsField = new JTextField("0", 5);
    private final JTextField computerWinsField = new JTextField("0", 5);
    private final JTextField tiesField = new JTextField("0", 5);

    private final JTextArea resultsArea = new JTextArea(12, 40);

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    /* Player move counts used by inner strategies */
    private int playerRockCount = 0;
    private int playerPaperCount = 0;
    private int playerScissorsCount = 0;

    /* Last player move (null until first round) */
    private String lastPlayerMove = null; // "R","P","S"

    private final Random random = new Random();

    /* External strategy instances (single instances created once) */
    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy cheatStrategy = new CheatStrategy();

    /**
     * Constructs the frame and builds the GUI first.
     */
    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(createTopButtonPanel(), BorderLayout.NORTH);
        add(createStatsPanel(), BorderLayout.EAST);

        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(resultsArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Game Results"));
        add(scrollPane, BorderLayout.CENTER);

        JLabel copyright = new JLabel(
                "Copyright \u00A9 2021-present, University of Cincinnati, Ohio. All rights reserved.",
                SwingConstants.CENTER);
        copyright.setFont(copyright.getFont().deriveFont(Font.PLAIN, 11f));
        add(copyright, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Create the top panel with four buttons. The R/P/S buttons share one ActionListener.
     *
     * @return configured JPanel
     */
    private JPanel createTopButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Make your choice", TitledBorder.CENTER, TitledBorder.TOP));

        JButton rockButton = makeIconButton("Rock", "rock.png");
        JButton paperButton = makeIconButton("Paper", "paper.png");
        JButton scissorsButton = makeIconButton("Scissors", "scissors.png");
        JButton quitButton = makeIconButton("Quit", "quit.png");

        // Single ActionListener for R, P, S
        ActionListener choiceListener = new ChoiceActionListener();

        rockButton.setActionCommand("R");
        paperButton.setActionCommand("P");
        scissorsButton.setActionCommand("S");

        rockButton.addActionListener(choiceListener);
        paperButton.addActionListener(choiceListener);
        scissorsButton.addActionListener(choiceListener);

        quitButton.addActionListener(e -> handleQuit());

        panel.add(rockButton);
        panel.add(paperButton);
        panel.add(scissorsButton);
        panel.add(quitButton);

        return panel;
    }

    /**
     * Create a JButton and attempt to load an ImageIcon from the classpath.
     * If not found, the button remains text-only.
     *
     * @param text         button text
     * @param resourceName resource filename on classpath (e.g., "rock.png")
     * @return configured JButton
     */
    private JButton makeIconButton(String text, String resourceName) {
        JButton button = new JButton(text);
        try {
            java.net.URL url = getClass().getResource("/" + resourceName);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage();
                Image scaled = img.getScaledInstance(64, 64, Image.SCALE_SMOOTH);
                button.setIcon(new ImageIcon(scaled));
                button.setHorizontalTextPosition(SwingConstants.CENTER);
                button.setVerticalTextPosition(SwingConstants.BOTTOM);
                button.setPreferredSize(new Dimension(100, 100));
            } else {
                button.setPreferredSize(new Dimension(110, 40));
            }
        } catch (Exception ex) {
            button.setPreferredSize(new Dimension(110, 40));
        }
        return button;
    }

    /**
     * Create the statistics panel with read-only text fields.
     *
     * @return configured JPanel
     */
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Statistics"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Player Wins:"), gbc);

        gbc.gridx = 1;
        playerWinsField.setEditable(false);
        panel.add(playerWinsField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Computer Wins:"), gbc);

        gbc.gridx = 1;
        computerWinsField.setEditable(false);
        panel.add(computerWinsField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Ties:"), gbc);

        gbc.gridx = 1;
        tiesField.setEditable(false);
        panel.add(tiesField, gbc);

        return panel;
    }

    /**
     * Single ActionListener used by the three choice buttons. Uses ActionEvent.getActionCommand()
     * to determine which button was clicked ("R","P","S").
     */
    private class ChoiceActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent ae) {
            String playerMove = ae.getActionCommand(); // "R","P","S"
            if (playerMove == null) return;

            // update player counts
            switch (playerMove) {
                case "R": playerRockCount++; break;
                case "P": playerPaperCount++; break;
                case "S": playerScissorsCount++; break;
                default: break;
            }

            // choose strategy using a single random integer 1..100 inclusive
            int r = random.nextInt(100) + 1; // 1..100
            StrategySelection selection;
            if (r <= 10) { // 1-10 Cheat
                selection = new StrategySelection(cheatStrategy, "Cheat");
            } else if (r <= 30) { // 11-30 Least Used
                selection = new StrategySelection(new LeastUsedStrategy(), "Least Used");
            } else if (r <= 50) { // 31-50 Most Used
                selection = new StrategySelection(new MostUsedStrategy(), "Most Used");
            } else if (r <= 70) { // 51-70 Last Used
                selection = new StrategySelection(new LastUsedStrategy(), "Last Used");
            } else { // 71-100 Random
                selection = new StrategySelection(randomStrategy, "Random");
            }

            String strategyName = selection.name;
            Strategy strategy = selection.strategy;

            // get computer move from chosen strategy
            String computerMove = strategy.getMove(playerMove);

            // determine outcome and update stats
            int outcome = determineOutcome(playerMove, computerMove); // 1 player, -1 computer, 0 tie
            String resultText;
            if (outcome == 1) {
                playerWins++;
                playerWinsField.setText(String.valueOf(playerWins));
                resultText = describeResult(playerMove, computerMove, "Player wins", strategyName);
            } else if (outcome == -1) {
                computerWins++;
                computerWinsField.setText(String.valueOf(computerWins));
                resultText = describeResult(playerMove, computerMove, "Computer wins", strategyName);
            } else {
                ties++;
                tiesField.setText(String.valueOf(ties));
                resultText = describeResult(playerMove, computerMove, "Tie", strategyName);
            }

            appendResult(resultText);

            // update last player move
            lastPlayerMove = playerMove;
        }
    }

    /**
     * Encapsulates a chosen strategy and its display name.
     */
    private static class StrategySelection {
        final Strategy strategy;
        final String name;

        StrategySelection(Strategy strategy, String name) {
            this.strategy = strategy;
            this.name = name;
        }
    }

    /**
     * Determine outcome using short codes "R","P","S".
     *
     * @param player   "R","P","S"
     * @param computer "R","P","S"
     * @return 1 if player wins, -1 if computer wins, 0 if tie
     */
    private int determineOutcome(String player, String computer) {
        if (player.equals(computer)) return 0;
        if (player.equals("R")) return computer.equals("S") ? 1 : -1;
        if (player.equals("P")) return computer.equals("R") ? 1 : -1;
        return computer.equals("P") ? 1 : -1; // player == S
    }

    /**
     * Format result string and include strategy name.
     *
     * Example: "Rock breaks Scissors. (Player wins! Computer: Least Used)"
     *
     * @param playerMove   "R","P","S"
     * @param computerMove "R","P","S"
     * @param outcomeText  "Player wins" / "Computer wins" / "Tie"
     * @param strategyName strategy used
     * @return formatted string
     */
    private String describeResult(String playerMove, String computerMove, String outcomeText, String strategyName) {
        String playerWord = fullName(playerMove);
        String computerWord = fullName(computerMove);

        String action;
        if (playerMove.equals(computerMove)) {
            action = String.format("%s ties %s", playerWord, computerWord);
        } else if ((playerMove.equals("R") && computerMove.equals("S")) ||
                (computerMove.equals("R") && playerMove.equals("S"))) {
            action = "Rock breaks Scissors";
        } else if ((playerMove.equals("P") && computerMove.equals("R")) ||
                (computerMove.equals("P") && playerMove.equals("R"))) {
            action = "Paper covers Rock";
        } else {
            action = "Scissors cut Paper";
        }

        String winnerPhrase;
        if ("Tie".equals(outcomeText)) {
            winnerPhrase = "Tie!";
        } else if ("Player wins".equals(outcomeText)) {
            winnerPhrase = "Player wins!";
        } else {
            winnerPhrase = "Computer wins!";
        }

        return String.format("%s. (%s Computer: %s)", action, winnerPhrase, strategyName);
    }

    /**
     * Append a line to the results area and scroll to bottom.
     *
     * @param text line to append
     */
    private void appendResult(String text) {
        resultsArea.append(text + System.lineSeparator());
        resultsArea.setCaretPosition(resultsArea.getDocument().getLength());
    }

    /**
     * Convert short code to full name.
     *
     * @param code "R","P","S"
     * @return "Rock","Paper","Scissors"
     */
    private static String fullName(String code) {
        switch (code) {
            case "R": return "Rock";
            case "P": return "Paper";
            default:  return "Scissors";
        }
    }

    /**
     * Confirm and quit.
     */
    private void handleQuit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit?", "Confirm Quit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    /* ===========================
       Inner strategy implementations
       =========================== */

    /**
     * LeastUsed strategy: pick the symbol that will beat the player's least-used symbol.
     * Implemented as an inner class to access player counts.
     */
    private class LeastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int min = Math.min(playerRockCount, Math.min(playerPaperCount, playerScissorsCount));
            if (min == playerRockCount) {
                return "P"; // beat Rock
            } else if (min == playerPaperCount) {
                return "S"; // beat Paper
            } else {
                return "R"; // beat Scissors
            }
        }
    }

    /**
     * MostUsed strategy: pick the symbol that will beat the player's most-used symbol.
     * Implemented as an inner class to access player counts.
     */
    private class MostUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int max = Math.max(playerRockCount, Math.max(playerPaperCount, playerScissorsCount));
            if (max == playerRockCount) {
                return "P"; // beat Rock
            } else if (max == playerPaperCount) {
                return "S"; // beat Paper
            } else {
                return "R"; // beat Scissors
            }
        }
    }

    /**
     * LastUsed strategy: use the symbol that the player used on the last round.
     * Implemented as an inner class to access lastPlayerMove.
     */
    private class LastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                return randomStrategy.getMove(playerMove);
            }
            // Mirror the player's last move (per assignment description).
            return lastPlayerMove;
        }
    }

    /**
     * Main entry point. Launches the GUI on the Swing Event Dispatch Thread.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(RockPaperScissorsFrame::new);
    }
}
