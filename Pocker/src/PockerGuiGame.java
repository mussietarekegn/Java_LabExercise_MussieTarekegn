import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PockerGuiGame extends JFrame {

    private final PockerGame game;

    private JPanel dealerPanel;
    private JPanel playerPanel;
    private JLabel statusLabel;
    private JLabel balanceLabel;
    private JLabel potLabel;
    private JTextField betField;
    private JButton dealButton;
    private JButton showdownButton;

    public PockerGuiGame() {
        game = new PockerGame();

        setTitle("Java Poker Game with Betting");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- Top Stats Panel (Money & Pot) ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 2));
        statsPanel.setBackground(new Color(34, 139, 34)); // Casino green tint

        balanceLabel = new JLabel("Balance: $" + game.getPlayerBalance(), SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(Color.WHITE);

        potLabel = new JLabel("Pot: $0", SwingConstants.CENTER);
        potLabel.setFont(new Font("Arial", Font.BOLD, 16));
        potLabel.setForeground(Color.YELLOW);

        statsPanel.add(balanceLabel);
        statsPanel.add(potLabel);

        // --- Card Panels ---
        dealerPanel = new JPanel(new FlowLayout());
        dealerPanel.setBorder(BorderFactory.createTitledBorder("Dealer's Hand"));
        dealerPanel.setPreferredSize(new Dimension(600, 90));

        playerPanel = new JPanel(new FlowLayout());
        playerPanel.setBorder(BorderFactory.createTitledBorder("Your Hand"));
        playerPanel.setPreferredSize(new Dimension(600, 90));

        statusLabel = new JLabel("Enter your bet and click Deal!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        // --- Bottom Control Panel (Buttons & Bet Field) ---
        JPanel controlPanel = new JPanel(new FlowLayout());

        controlPanel.add(new JLabel("Bet Amount: $"));
        betField = new JTextField("50", 5); // Default bet is 50
        controlPanel.add(betField);

        dealButton = new JButton("Deal & Bet");
        showdownButton = new JButton("Showdown");
        showdownButton.setEnabled(false);

        controlPanel.add(dealButton);
        controlPanel.add(showdownButton);

        // --- Layout Layout Assembly ---
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.add(dealerPanel, BorderLayout.NORTH);
        centerContainer.add(statusLabel, BorderLayout.CENTER);
        centerContainer.add(playerPanel, BorderLayout.SOUTH);

        add(statsPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        // --- Actions ---
        dealButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBetAndDeal();
            }
        });

        showdownButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleShowdown();
            }
        });
    }

    private void handleBetAndDeal() {
        try {
            int betAmount = Integer.parseInt(betField.getText().trim());

            // Try to place the bet in the game engine
            if (!game.placeBet(betAmount)) {
                JOptionPane.showMessageDialog(this, "Invalid bet amount! Check your balance.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update UI Balance and Pot display
            balanceLabel.setText("Balance: $" + game.getPlayerBalance());
            potLabel.setText("Pot: $" + game.getCurrentPot());

            // Deal cards
            game.startNewRound();
            updateCardPanel(playerPanel, game.getPlayerHand(), true);
            updateCardPanel(dealerPanel, game.getDealerHand(), false);

            statusLabel.setText("Cards dealt! Click Showdown to see who wins.");
            dealButton.setEnabled(false);
            betField.setEnabled(false);
            showdownButton.setEnabled(true);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid whole number for the bet.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleShowdown() {
        // Reveal Dealer's Hand
        updateCardPanel(dealerPanel, game.getDealerHand(), true);

        // Check winner and settle financials
        String result = game.determineWinner();
        game.resolvePot(result);

        // Update Labels
        statusLabel.setText(result);
        balanceLabel.setText("Balance: $" + game.getPlayerBalance());
        potLabel.setText("Pot: $0");

        // Reset button states for next round
        dealButton.setEnabled(true);
        dealButton.setText("Next Round");
        betField.setEnabled(true);
        showdownButton.setEnabled(false);

        // Game over check
        if (game.getPlayerBalance() <= 0) {
            JOptionPane.showMessageDialog(this, "You've gone bankrupt! Restart the game to try again.", "Game Over", JOptionPane.INFORMATION_MESSAGE);
            dealButton.setEnabled(false);
            betField.setEnabled(false);
        }
    }

    private void updateCardPanel(JPanel panel, List<PockerGame.Card> hand, boolean reveal) {
        panel.removeAll();
        for (PockerGame.Card card : hand) {
            String cardText = reveal ? card.toString() : "[ Hidden ]";
            JLabel cardLabel = new JLabel(cardText);

            cardLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            cardLabel.setPreferredSize(new Dimension(110, 60));
            cardLabel.setHorizontalAlignment(SwingConstants.CENTER);
            cardLabel.setOpaque(true);
            cardLabel.setBackground(Color.WHITE);

            if (reveal && (card.getSuit() == PockerGame.Suit.HEARTS || card.getSuit() == PockerGame.Suit.DIAMONDS)) {
                cardLabel.setForeground(Color.RED);
            } else {
                cardLabel.setForeground(Color.BLACK);
            }

            panel.add(cardLabel);
        }
        panel.revalidate();
        panel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PockerGuiGame gui = new PockerGuiGame();
            gui.setLocationRelativeTo(null);
            gui.setVisible(true);
        });
    }
}