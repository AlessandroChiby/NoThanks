public class Card {
    private int value;
    private int coinsCount;

    // construct
    public Card(int value) {
        this.value = value;
        this.coinsCount = 0;
    }

    // getters
    public int getValue() {
        return this.value;
    }
    public int getCoins() {
        return this.coinsCount;
    }
    // used by bots for determing net value of cards
    public int getNetValue() {
        return this.value - this.coinsCount;
    }

    // misc
    public void addCoin() {
        this.coinsCount++;
    }

    public int takeCoins() {
        int coins = this.coinsCount;
        this.coinsCount = 0;
        return coins;
    }

    // toString
    public String toString() {
        return Integer.toString(this.value);
    }
}