import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PockerGame {

    public enum Suit { HEARTS, DIAMONDS, CLUBS, SPADES }
    public enum Rank {
        TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8),
        NINE(9), TEN(10), JACK(11), QUEEN(12), KING(13), ACE(14);

        private final int value;
        Rank(int value) { this.value = value; }
        public int getValue() { return value; }
    }

    public static class Card {
        private final Suit suit;
        private final Rank rank;

        public Card(Suit suit, Rank rank) {
            this.suit = suit;
            this.rank = rank;
        }
        public Rank getRank() { return rank; }
        public Suit getSuit() { return suit; }

        @Override
        public String toString() {
            String suitSymbol = switch (suit) {
                case HEARTS -> "♥"; case DIAMONDS -> "♦";
                case CLUBS -> "♣"; case SPADES -> "♠";
            };
            return rank.name() + " of " + suitSymbol;
        }
    }

    public static class Deck {
        private final List<Card> cards;

        public Deck() {
            cards = new ArrayList<>();
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    cards.add(new Card(suit, rank));
                }
            }
            shuffle();
        }

        public void shuffle() {
            Collections.shuffle(cards);
        }

        public Card drawCard() {
            if (cards.isEmpty()) return null;
            return cards.remove(cards.size() - 1);
        }
    }

    private Deck deck;
    private List<Card> playerHand;
    private List<Card> dealerHand;

    // --- New Betting Variables ---
    private int playerBalance;
    private int currentPot;

    public PockerGame() {
        deck = new Deck();
        playerHand = new ArrayList<>();
        dealerHand = new ArrayList<>();
        playerBalance = 1000; // Starting money
        currentPot = 0;
    }

    public void startNewRound() {
        deck = new Deck();
        playerHand.clear();
        dealerHand.clear();

        for (int i = 0; i < 5; i++) {
            playerHand.add(deck.drawCard());
            dealerHand.add(deck.drawCard());
        }
    }

    // --- New Betting Methods ---
    public boolean placeBet(int amount) {
        if (amount <= 0 || amount > playerBalance) {
            return false; // Invalid bet
        }
        playerBalance -= amount;
        currentPot += (amount * 2); // Dealer matches the player's bet
        return true;
    }

    public void resolvePot(String winner) {
        if (winner.equals("Player Wins!")) {
            playerBalance += currentPot;
        } else if (winner.equals("It's a Tie!")) {
            playerBalance += (currentPot / 2); // Push: return bet to player
        }
        currentPot = 0; // Reset pot for next round
    }

    public int getPlayerBalance() { return playerBalance; }
    public int getCurrentPot() { return currentPot; }
    public List<Card> getPlayerHand() { return playerHand; }
    public List<Card> getDealerHand() { return dealerHand; }

    public int evaluateHand(List<Card> hand) {
        Map<Rank, Integer> rankCounts = new HashMap<>();
        for (Card card : hand) {
            rankCounts.put(card.getRank(), rankCounts.getOrDefault(card.getRank(), 0) + 1);
        }

        int maxCount = 0;
        for (int count : rankCounts.values()) {
            if (count > maxCount) maxCount = count;
        }

        return maxCount;
    }

    public String determineWinner() {
        int playerScore = evaluateHand(playerHand);
        int dealerScore = evaluateHand(dealerHand);

        if (playerScore > dealerScore) {
            return "Player Wins!";
        } else if (dealerScore > playerScore) {
            return "Dealer Wins!";
        } else {
            return "It's a Tie!";
        }
    }
}