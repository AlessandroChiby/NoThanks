public class Player {
    private String name;
    private Pile bank;
    private int coins;
    private PlayerType type;
    private Center center;

    // construct
    public Player(String name, PlayerType type, int coins, Center center) {
        this.name = name;
        this.type = type;
        this.coins = coins;
        this.center = center;
        this.bank = new Pile();
    }

    // getters
    public int getCoins() {
        return this.coins;
    }
    public PlayerType getType() {
        return this.type;
    }
    public String getName() {
        return this.name;
    }
    public int getPoints() {
        int points = 0;
        // -1 point per coin
        points -= this.coins;
        // in each sequence, add first card value
        Card[][] sequences = this.getSequences();
        for (int i = 0; i < sequences.length; i++) {
            points += sequences[i][0].getValue();
        }
        return points;
    }

    // getSequences
    public Card[][] getSequences() {
        return bank.breakCards();
    }

    // game
    public void centerOption() {
        // bot strategy variables
        // if value - coins is less than magic diff, take card
        final int MAGIC_DIFFERENCE_BASE = 2;
        // coefficient magic difference goes up per card
        final double MAGIC_DIFFERENCE_SLOPE = 0.6;
        // if human
        if (this.type == PlayerType.PLAYER) {
            if (this.coins == 0) {
                System.out.println("Insufficient coins to pass! Taking...");
                this.take();
            } else {
                switch(NoThanks.prompt("1: Take\n2: Pass", new int[]{1, 2})) {
                    case 1:
                        this.take();
                        break;
                    case 2:
                        this.pass();
                        break;
                }
            }
        // for bots
        } else {
            boolean taking = false;
            if (this.coins == 0) {
                System.out.println("Insufficient coins to pass! Taking...");
                this.take();
            } else {
                // if card is 1 above or 1 below, take (forms a sequence)
                if (this.bank.checkIfSubsequent(this.center.getTopCard())) {
                    taking = true;
                // if card net value is less than <BASE + POWER*value>
                } else if (this.center.getTopCard().getNetValue() <= MAGIC_DIFFERENCE_BASE + (MAGIC_DIFFERENCE_SLOPE * this.center.getTopCard().getValue())) {
                    taking = true;
                }

                if (taking) {
                    System.out.println("Taking...");
                    this.take();
                } else {
                    System.out.println("Passing...");
                    this.pass();
                }
            }
        }
    }
    private void take() {
        this.bank.add(this.center.take());
        this.coins += this.bank.getTopCard().takeCoins();
    }
    private void pass() {
        this.coins -= 1;
        center.pass();
    }
    
    // toString
    public String toString() {
        StringBuilder output = new StringBuilder();
        output.append("<" + this.name + "> Coins: " + this.coins + "\n");
        Card[][] sequences = this.bank.breakCards();
        for (Card[] individualSequence : sequences) {
            output.append("[ ");
            for (Card individualCard : individualSequence) {
                output.append(individualCard.getValue() + " ");
            }
            output.append("] ");
        }
        return output.toString();
    }
}