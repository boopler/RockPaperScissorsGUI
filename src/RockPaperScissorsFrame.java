import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class RockPaperScissorsFrame extends JFrame {
    private static final int ICON_SIZE = 64;

    private final JButton btnRock;
    private final JButton btnPaper;
    private final JButton btnScissors;
    private final JButton btnQuit = new JButton("Quit");

    private final JTextField txtPlayerWins = new JTextField(4);
    private final JTextField txtComputerWins = new JTextField(4);
    private final JTextField txtTies = new JTextField(4);
    private final JTextArea txtResults = new JTextArea(14, 36);

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    private int pRock = 0, pPaper = 0, pScissors = 0;
    private String lastPlayerMove = null;

    private final Random rand = new Random();

    public RockPaperScissorsFrame() {
        setTitle("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Rock Paper Scissors Game", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        add(center, BorderLayout.CENTER);

        JPanel stats = new JPanel(new GridLayout(3, 2, 6, 6));
        stats.setBorder(BorderFactory.createTitledBorder("Stats"));
        txtPlayerWins.setEditable(false);
        txtComputerWins.setEditable(false);
        txtTies.setEditable(false);
        stats.add(new JLabel("Player Wins:"));
        stats.add(txtPlayerWins);
        stats.add(new JLabel("Computer Wins:"));
        stats.add(txtComputerWins);
        stats.add(new JLabel("Ties:"));
        stats.add(txtTies);
        center.add(stats, BorderLayout.WEST);

        txtResults.setEditable(false);
        txtResults.setLineWrap(true);
        txtResults.setWrapStyleWord(true);
        JScrollPane scroller = new JScrollPane(txtResults);
        scroller.setBorder(BorderFactory.createTitledBorder("Round Results"));
        center.add(scroller, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        add(south, BorderLayout.SOUTH);

        JPanel moves = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        moves.setBorder(BorderFactory.createTitledBorder("Your Move"));
        btnRock     = makeMoveButton("Rock",     "images/rock.png");
        btnPaper    = makeMoveButton("Paper",    "images/paper.png");
        btnScissors = makeMoveButton("Scissors", "images/scissors.png");
        moves.add(btnRock);
        moves.add(btnPaper);
        moves.add(btnScissors);
        south.add(moves, BorderLayout.CENTER);

        JPanel quitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        quitPanel.add(btnQuit);
        south.add(quitPanel, BorderLayout.EAST);

        ActionListener moveListener = new PlayerMoveListener();
        btnRock.addActionListener(moveListener);
        btnPaper.addActionListener(moveListener);
        btnScissors.addActionListener(moveListener);

        btnQuit.addActionListener(e -> System.exit(0));

        refreshTotals();
        pack();
        setLocationRelativeTo(null);
    }

    private JButton makeMoveButton(String text, String iconPath) {
        JButton b = new JButton(text);
        b.setFocusable(false);
        ImageIcon icon = loadIcon(iconPath);
        if (icon != null && icon.getIconWidth() > 0) {
            b.setIcon(icon);
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setPreferredSize(new Dimension(100, 110));
        } else {
            b.setPreferredSize(new Dimension(90, 36));
        }
        return b;
    }

    private ImageIcon loadIcon(String path) {
        try {
            java.net.URL url = getClass().getResource("/" + path.replaceFirst("^/+", ""));
            Image img = null;
            if (url != null) img = new ImageIcon(url).getImage();
            else {
                ImageIcon viaFile = new ImageIcon(path);
                if (viaFile.getIconWidth() > 0) img = viaFile.getImage();
            }
            if (img != null) {
                Image scaled = img.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private class PlayerMoveListener implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) {
            String playerMove;
            Object src = e.getSource();
            if (src == btnRock) { playerMove = "R"; pRock++; }
            else if (src == btnPaper) { playerMove = "P"; pPaper++; }
            else { playerMove = "S"; pScissors++; }

            int p = rand.nextInt(100) + 1;
            Strategy strat;
            String stratName;
            if (p <= 10) { strat = new Cheat(); stratName = "Cheat"; }
            else if (p <= 30) { strat = new LeastUsed(); stratName = "LeastUsed"; }
            else if (p <= 50) { strat = new MostUsed(); stratName = "MostUsed"; }
            else if (p <= 70) { strat = new LastUsed(); stratName = "LastUsed"; }
            else { strat = new RandomStrategy(); stratName = "Random"; }

            String compMove = strat.getMove(playerMove);
            playRound(playerMove, compMove, stratName);
            lastPlayerMove = playerMove;
        }
    }

    private class LeastUsed implements Strategy {
        @Override public String getMove(String playerMove) {
            return beats(leastUsedSymbol());
        }
    }

    private class MostUsed implements Strategy {
        @Override public String getMove(String playerMove) {
            return beats(mostUsedSymbol());
        }
    }

    private class LastUsed implements Strategy {
        @Override public String getMove(String playerMove) {
            if (lastPlayerMove == null) return new RandomStrategy().getMove(playerMove);
            return beats(lastPlayerMove);
        }
    }

    private String leastUsedSymbol() {
        int r = pRock, p = pPaper, s = pScissors;
        String sym = "R";
        int min = r;
        if (p < min) { min = p; sym = "P"; }
        if (s < min) sym = "S";
        return sym;
    }

    private String mostUsedSymbol() {
        int r = pRock, p = pPaper, s = pScissors;
        String sym = "R";
        int max = r;
        if (p > max) { max = p; sym = "P"; }
        if (s > max) sym = "S";
        return sym;
    }

    private void playRound(String player, String comp, String strategyName) {
        int outcome = compare(player, comp);
        String line;
        if (outcome == 0) {
            ties++;
            line = toWord(player) + " vs " + toWord(comp) + " (Tie). [Computer: " + strategyName + "]";
        } else if (outcome > 0) {
            playerWins++;
            line = outcomePhrase(player, comp) + " (Player wins). [Computer: " + strategyName + "]";
        } else {
            computerWins++;
            line = outcomePhrase(comp, player) + " (Computer wins). [Computer: " + strategyName + "]";
        }
        txtResults.append(line + "\n");
        txtResults.setCaretPosition(txtResults.getDocument().getLength());
        refreshTotals();
    }

    private void refreshTotals() {
        txtPlayerWins.setText(String.valueOf(playerWins));
        txtComputerWins.setText(String.valueOf(computerWins));
        txtTies.setText(String.valueOf(ties));
    }

    private String toWord(String m) {
        if (m.equals("R")) return "Rock";
        if (m.equals("P")) return "Paper";
        return "Scissors";
    }

    private String beats(String m) {
        if (m.equals("R")) return "P";
        if (m.equals("P")) return "S";
        return "R";
    }

    private int compare(String player, String comp) {
        if (player.equals(comp)) return 0;
        if (player.equals("R") && comp.equals("S")) return 1;
        if (player.equals("P") && comp.equals("R")) return 1;
        if (player.equals("S") && comp.equals("P")) return 1;
        return -1;
    }

    private String outcomePhrase(String winnerMove, String loserMove) {
        if (winnerMove.equals("R") && loserMove.equals("S")) return "Rock breaks Scissors";
        if (winnerMove.equals("P") && loserMove.equals("R")) return "Paper covers Rock";
        if (winnerMove.equals("S") && loserMove.equals("P")) return "Scissors cut Paper";
        return toWord(winnerMove) + " beats " + toWord(loserMove);
    }
}
