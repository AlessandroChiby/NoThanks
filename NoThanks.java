import java.util.Scanner;

public class NoThanks {
    private static Player[] players;
    private static Center center;
    private final static int MIN_PLAYERS = 3;
    private final static Scanner reader = new Scanner(System.in);

    public static void main(String[] args) {
        mainMenu();
        reader.close();
    }
    // mainMenu
    private static void mainMenu() {
        boolean inGame = true;
        while (inGame) {
            wipe();
            System.out.println("Welcome!\n");
            switch(prompt("0: Exit\n1: Start Game\n2: View Rules\n", new int[]{0, 1, 2})) {
                case 0:
                    System.out.println("Exiting...");
                    inGame = false;
                    break;
                case 1:
                    setupGame();
                    break;
                case 2:
                    rules();
                    break;
            }
        }
    }
    // initlize game
    private static void setupGame() {
        wipe();
        // get player count
        int playerCount = setUpPlayers();
        // get player names
        String[] names = setUpNames(playerCount);
        // set up player array (if smaller than minimum, replace rest with bots)
        if (playerCount >= MIN_PLAYERS) {
            players = new Player[playerCount];
        } else {
            players = new Player[MIN_PLAYERS];
        }
        // get coins amount
        int coinsAmount = setUpCoinsAmount(playerCount);
        // make center
        center = new Center();
        // add players
        for (int i = 0; i < players.length; i++) {
            // if it's a real player
            if (i < playerCount) {
                players[i] = new Player(names[i], PlayerType.PLAYER, coinsAmount, center);
            } else {
                players[i] = new Player("bot" + (i + 1 - playerCount), PlayerType.BOT, coinsAmount, center);
            }
        }
        startGame();
        results();
    }
    private static int setUpPlayers() {
        boolean confirmed = false;
        int playerCount = 0;
        while (!confirmed) {
            wipe();
            playerCount = prompt("Enter player count (1-7) [anything under " + MIN_PLAYERS + " will be compensated by adding bots!]", new int[]{1, 2, 3, 4, 5, 6, 7});
            String confirmText = ("\nYou entered " + playerCount + " players. Is that correct?");
            confirmed = confirm(confirmText);
        }
        return playerCount;
    }
    private static String[] setUpNames(int playerCount) {
        wipe();
        String[] names = new String[playerCount];

        for (int i = 0; i < playerCount; i++) {
            boolean answered = false;
            String name = "";
            System.out.println("Enter name (" + (i + 1) + "/" + playerCount + "):");
            while (!answered) {
                name = reader.next();
                // if no duplicates, add
                if (name.length() >= 3) {
                    if (name.charAt(0) == 'b' && name.charAt(1) == 'o' && name.charAt(2) == 't') {
                        System.out.println("\u001B[31mName cannot begin with 'bot'!\u001B[0m");
                    } else if (!checkForDuplicates(name, names, i)) {
                        answered = true;
                        wipe();
                    } else {
                        System.out.println("\u001B[31m" + name + " is already taken!\u001B[0m");
                    }
                } else {
                    System.out.println("\u001B[31mName must be atleast 3 characters!\u001B[0m");
                }
            }
            names[i] = name.toLowerCase();
        }
        return names;
    }
    private static boolean checkForDuplicates(String name, String[] names, int i) {
        for (int j = 0; j < i + 1; j++) {
            if (name.toLowerCase().equals(names[j])) {
                return true;
            }
        }
        return false;
    }
    private static int setUpCoinsAmount(int playerCount) {
        // determine amount of coins per person as per official rules
        switch(playerCount) {
            case 6:
                return 9;
            case 7:
                return 7;
            default:
                return 11;
        }
    }

    // game loop
    private static void startGame() {
        boolean gameInProgress = true;
        // speed for bots turn (and for message when player has no coins) in MS
        final int BOT_PLAY_SPEED = 750;
        while (gameInProgress) {
            try {
                for (int i = 0; i < players.length && gameInProgress; i++) {
                    wipe();
                    System.out.println(center);
                    divider();
                    for (int j = 0; j < players.length; j++) {
                        if (j == i) {
                            // highlight current player
                            System.out.println("\u001B[44m\u001B[37m" + players[j] + "\u001B[40m\u001B[0m");
                        } else {
                            // else, display other players normally
                            System.out.println(players[j]);
                        }
                        divider();
                    }
                    // check if broke (0 coins) to add a 1 second wait
                    boolean broke = (players[i].getCoins() == 0);
                    // offer them option
                    players[i].centerOption();
                    // if deck is empty, end game
                    gameInProgress = (!center.isEmpty());
                    // if bot, add 1 second delay
                    if (players[i].getType() == PlayerType.BOT || broke) Thread.sleep(BOT_PLAY_SPEED);
                }
            }
            catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    private static void results() {
        wipe();
        System.out.println("GAME OVER");
        // array of int to keep track of everyone's points
        int[] points = new int[players.length];
        // keep track of what is the lowest point
        int lowestPoints = players[0].getPoints();
        // each player
        for (int i = 0; i < players.length; i++) {
            points[i] = players[i].getPoints();
            lowestPoints = Math.min(points[i], lowestPoints);
        }
        divider();
        for (int i = 0; i < players.length; i++) {
            System.out.println(players[i].toString() + "\nPoints: " + points[i]);
            divider();
        }
        StringBuilder resultsText = new StringBuilder();
        // int for ties - if there are multiple winners, add "," and change "has" to "have"
        int winners = 0;
        for (int i = 0; i < players.length; i++) {
            if (points[i] == lowestPoints) {
                // if there is already a winner, add a comma
                if (winners > 0) {
                    resultsText.append(", ");
                }
                resultsText.append("\u001B[44m\u001B[37m" + players[i].getName() + "\u001B[40m\u001B[0m");
                winners++;
            }
        }
        // if multple people won, change have to has
        if (winners > 1) {
            resultsText.append(" have ");
        } else {
            resultsText.append(" has ");
        }
        resultsText.append("won the game! Press <ENTER> to go back to the main menu.\n");
        System.out.println(resultsText.toString());
        reader.nextLine();
        reader.nextLine();
    }

    // view rules
    private static void rules() {
        wipe();
        System.out.println("\u001B[44m\u001B[37mRules:\u001B[40m\u001B[0m");
        divider();
        System.out.println("\u001B[44m\u001B[37mDeck:\u001B[40m\u001B[0m\nA deck is constructed from 33 cards ranging from values 3-35\nOnce the deck is shuffled, 9 random cards are discarded.");
        divider();
        System.out.println("\u001B[44m\u001B[37mPlayers:\u001B[40m\u001B[0m\nPlayers get a certain amount of coins depending on how many there are (7-11)\nPlayers may take cards from the center and add to their card bank.");
        divider();
        System.out.println("\u001B[44m\u001B[37mGoal:\u001B[40m\u001B[0m\nThe goal of the game is to reach the lowest amount of points as possible.\nEvery card has a number on it which dictates how many points it's worth (a [35] card would be worth 35 points).\nGenerally you want the least amount of cards as possible.\nEach coin subtracts 1 point, so it is good to have many coins.");
        divider();
        System.out.println("\u001B[44m\u001B[37mFlow:\u001B[40m\u001B[0m\nPlayers take turn deciding whether to <take> or <pass> the center card.\nPassing costs 1 coin.\nAll the coins used to pass get placed on the center card.\nOn taking a card, the player also takes all of the coins on top.");
        divider();
        System.out.println("\u001B[44m\u001B[37mSequences:\u001B[40m\u001B[0m\nSequences are made when consecutive cards are collected (Example: 5 and 6).\nWhen calculating points, only the lowest card in the sequence is considered (Example: 7, 8 and 9 would only result to 7 points)");
        divider();
        System.out.println("\u001B[44m\u001B[37mScoring:\u001B[40m\u001B[0m\nOnce no cards are left, scoring will commence.\nYour score will be the sum of all the lowest cards in each sequence minus the amount of coins.\nThe player with the least amount of points will be declared the winner.");
        divider();
        System.out.println("Press <ENTER> to go back to the main menu.");
        reader.nextLine();
        reader.nextLine();
    }

// universal helper methods

    // input nums that are allowed : [0, 1, 2] --> you can enter 0, 1 or 2
    public static int prompt(String message, int[] validNums) {
        boolean answering = true;
        String input = "";
        System.out.println(message);
        while(answering) {
            input = reader.next();
            for (int validNum : validNums) {
                if (input.equals(Integer.toString(validNum))) {
                    answering = false;
                }
            }
            if (answering) System.out.println("\u001B[31mInvalid value!\u001B[0m");
        }
        return Integer.parseInt(input);
    }
    // confirm prompt
    public static boolean confirm(String message) {
        System.out.println(message);
        return (prompt("\n0: Cancel\n1: Confirm", new int[]{0, 1}) == 1);
    }
    // wipe screen
    public static void wipe() {
        System.out.print("\033[H\033[2J");
    }

    // for game loop
    private static void divider() {
        System.out.println("\u001B[34m----------------------------------------------\u001B[0m");
    }
}