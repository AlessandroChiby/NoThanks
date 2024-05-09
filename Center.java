public class Center {
    private Pile deck;

    // construct
    public Center() {
        this.deck = new Pile();
        this.deck.freshDeck();
    }

    // take
    public Card take() {
        return this.deck.take();
    }

    // pass
    public void pass() {
        this.deck.getTopCard().addCoin();
    }

    // getter
    public int length() {
        return this.deck.length();
    }
    public boolean isEmpty() {
        return (this.length() == 0);
    }
    public Card getTopCard() {
        if (this.length() > 0) {
            return this.deck.getTopCard();
        } else {
            return null;
        }
    }

    // toString
    public String toString() {
        return "Center:\n\u001B[44m\u001B[37m[ " + getTopCard().toString() + " ]\u001B[40m\u001B[0m\n(coins: " + getTopCard().getCoins() + ") (cards left: " + length() + ")\n";
    }
}