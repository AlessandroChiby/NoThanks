import java.util.Random;

public class Pile {
    private Card[] cards;
    private int pointer;
    // min and max are the smallest and biggest card value (every card in between inclusive is created)
    private final int MINIMUM = 3;
    private final int MAXIMUM = 35;
    // discards is the amount of random cards removed upon creation of a deck
    private final int DISCARDS = 9;

    // construct
    public Pile() {
        this.cards = new Card[this.MAXIMUM - this.MINIMUM + 1];
        this.pointer = 0;
    }
    public Pile(Card[] cards) {
        this.cards = new Card[this.MAXIMUM - this.MINIMUM + 1];
        for (int i = 0; i < cards.length && i < this.cards.length; i++) {
            this.cards[i] = cards[i];
            this.pointer++;
        }
    }

    // create fresh
    public void freshDeck() {
        this.empty();
        for (int i = 0; i < (this.MAXIMUM - this.MINIMUM + 1); i++) {
            add(new Card(this.MINIMUM + i));
        }
        this.removeRandom();
        this.shuffle();
    }
    // used to empty deck in when creating fresh
    private void empty() {
        for (int i = 0; i < this.pointer; i++) {
            this.cards[i] = null;
        }
        this.pointer = 0;
    }
    // used to remove 3 random cards
    private void removeRandom() {
        Random rng = new Random();
        for (int i = 0; i < this.DISCARDS; i++) {
            this.removeAtIndex(rng.nextInt(this.pointer));
        }
    }
    // remove for 
    private void removeAtIndex(int index) {
        if (index >= 0 || index < this.pointer) {
            for (int i = index; i < this.pointer - 1; i++) {
                this.cards[i] = this.cards[i + 1];
            }
            this.pointer--;
            this.cards[this.pointer] = null;
        }
    }

    // getters
    public int length() {
        return this.pointer;
    }
    public Card getTopCard() {
        if (this.pointer > 0) {
            return this.cards[this.pointer - 1];
        }
        return null;
    }

    // add
    public void add(Card card) {
        if (this.pointer < this.cards.length) {
            this.cards[this.pointer] = card;
            this.pointer++;
        }
    }

    // take
    public Card take() {
        if (this.pointer > 0) {
            pointer--;
            return this.cards[this.pointer];
        } else {
            return null;
        }
    }

    // shuffle
    public void shuffle() {
        Random rng = new Random();
        for (int i = 0; i < this.pointer; i++) {
            // get random number
            int rngIndex = rng.nextInt(this.pointer);
            // swap indexed card with random card
            this.swap(i, rngIndex);
        }
    }

    // sort (selectionm sort)
    public void sort() {
        // loops length of array times
        if (this.pointer > 0) {
            for (int i = 0; i < this.pointer; i++) {
                Card lowestCard = this.cards[i];
                // each loop only goes from [number of loops (i)] onwards
                for (int j = i; j < this.pointer; j++) {
                    if (this.cards[j].getValue() < lowestCard.getValue()) {
                        lowestCard = this.cards[j];
                        this.swap(i, j);
                    }
                }
            }
        }
    }

    // consec
    public Card[][] breakCards() {
        // make sure it's all sorted
        this.sort();
        Card[][] brokenArray = this.setBreakLengths();
        // index going through all the values in this.cards
        int offset = 0;
        // in big array
        for (int i = 0; i < brokenArray.length; i++) {
            // in each subarray 
            for (int j = 0; j < brokenArray[i].length; j++) {
                brokenArray[i][j] = this.cards[offset];
                offset++;
            }
        }
        return brokenArray;
    }
    private int getSequences() { // {2, 5, 7, 8, 9, 11, 13} -> 5 sequences
        if (this.pointer == 0) {
            return 0;
        } else {
            int sequences = 1;
            for (int i = 0; i < this.pointer - 1; i++) {
                // if item in isn't consequetive with next item, add 1 to sequences as there is break
                if (this.cards[i].getValue() + 1 != (this.cards[i + 1].getValue())) {
                    sequences++;
                }
            }
            return sequences;
        }
    }
    private Card[][] setBreakLengths() { // {2, 5, 7, 8, 9, 11, 13} -> {{_}, {_}, {_ _ _}, {_}, {_}}
        Card[][] brokenArray = new Card[this.getSequences()][];
        int offset = 0;
        // in each big array
        for (int i = 0; i < brokenArray.length; i++) {
            // set up for consecutive length check
            int lengthOfConsec = 1;
            boolean isConsecutive = true;
            // as long as it's consecutive [next item is 1 bigger], add one more and check if next is also
            while (isConsecutive) {
                // if index is last item
                if (offset + 1 == this.pointer) {
                    isConsecutive = false;
                // if next item is consecutive
                } else if (this.cards[offset].getValue() + 1 == this.cards[offset + 1].getValue()) {
                    lengthOfConsec++;
                    offset++;
                // once it's no longer consecutive, set the offset to + 1 so they start from there next time
                } else {
                    isConsecutive = false;
                    offset++;
                }
            }
            brokenArray[i] = new Card[lengthOfConsec];
        }
        return brokenArray;
    }

    // check if card is subsequent to another card (for bots)
    public boolean checkIfSubsequent(Card centerCard) {
        for (int i = 0; i < this.pointer; i++) {
            // if card is 1 above or 1 below, return true
            if (this.cards[i].getValue() == centerCard.getValue() + 1 || this.cards[i].getValue() == centerCard.getValue() - 1) return true; 
        }
        return false;
    }

    // swap (universal helper function to simply swap two card positions)
    private void swap(int i, int j) {
        Card placeholder = this.cards[i];
        this.cards[i] = this.cards[j];
        this.cards[j] = placeholder;
    }

    // toString
    public String toString() {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < this.pointer; i++) {
            output.append(this.cards[i].toString() + " ");
        }
        return output.toString();
    }
}