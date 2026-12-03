import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class NIM {
    private static final int MAX_PILES = 100;
    private static final int MAX_PILE_SIZE = 2000;
    private static final int BITS = 12; // Supports pile sizes up to 4095

    private static int numberOfPiles = 0;
    private static int[] piles = new int[MAX_PILES + 1];
    private static int[][] pilesInBinary = new int[MAX_PILES + 1][BITS];

    private enum MoveOption { PLAYER, MACHINE }
    private enum WinOption { TAKE_LAST, AVOID_LAST }

    private static WinOption winOption;
    private static MoveOption currentTurn;

    private static boolean firstGame = true;
    private static int selectedPile = 0;
    private static boolean replay = true;

    private static final Scanner scanner = new Scanner(System.in);
    private static final Random rand = new Random();

    public static void tab(int n) {
        for (int i = 0; i < n; i++) {
            System.out.print(" ");
        }
    }

    public static void main(String[] args) {
        printTitles();
        wantInstruction();
        while (replay) {
            playGame();
        }
    }

    private static void printTitles() {
        tab(33);
        System.out.println("NIM");
        tab(15);
        System.out.println("CREATIVE COMPUTING MORRISTOWN, NEW JERSEY");
        System.out.println("\n\n");
        System.out.println("THIS IS THE GAME OF NIM.");
    }

    private static void printInstructions() {
        System.out.println("THE GAME IS PLAYED WITH A NUMBER OF PILES OF OBJECTS.");
        System.out.println("ANY NUMBER OF OBJECTS ARE REMOVED FROM ONE PILE BY YOU AND");
        System.out.println("THE MACHINE ALTERNATELY.  ON YOUR TURN, YOU MAY TAKE");
        System.out.println("ALL THE OBJECTS THAT REMAIN IN ANY PILE, BUT YOU MUST");
        System.out.println("TAKE AT LEAST ONE OBJECT, AND YOU MAY TAKE OBJECTS FROM");
        System.out.println("ONLY ONE PILE ON A SINGLE TURN.  YOU MUST SPECIFY WHETHER");
        System.out.println("WINNING IS DEFINED AS TAKING OR NOT TAKING THE LAST OBJECT,");
        System.out.println("THE NUMBER OF PILES IN THE GAME, AND HOW MANY OBJECTS ARE");
        System.out.println("ORIGINALLY IN EACH PILE.  EACH PILE MAY CONTAIN A");
        System.out.println("DIFFERENT NUMBER OF OBJECTS.");
        System.out.println("THE MACHINE WILL SHOW ITS MOVE BY LISTING EACH PILE AND THE");
        System.out.println("NUMBER OF OBJECTS REMAINING IN THE PILES AFTER  EACH OF ITS");
        System.out.println("MOVES.");
    }

    private static void wantInstruction() {
        if (!firstGame) {
            return;
        }
        while (true) {
            System.out.print("DO YOU WANT INSTRUCTIONS?  ");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("YES")) {
                printInstructions();
                break;
            } else if (answer.equalsIgnoreCase("NO")) {
                break;
            } else {
                System.out.println("PLEASE ANSWER YES OR NO.");
            }
        }
    }

    private static void takeWinOption() {
        while (true) {
            System.out.print("ENTER WIN OPTION - 1 TO TAKE LAST, 2 TO AVOID LAST? ");
            String answer = scanner.nextLine().trim();
            if (answer.equals("1")) {
                winOption = WinOption.TAKE_LAST;
                break;
            } else if (answer.equals("2")) {
                winOption = WinOption.AVOID_LAST;
                break;
            } else {
                System.out.println("PLEASE ENTER 1 OR 2.");
            }
        }
    }

    private static void takeNumberOfPiles() {
        while (true) {
            System.out.print("ENTER NUMBER OF PILES (1-100) ");
            String answer = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(answer);
                if (number >= 1 && number <= MAX_PILES) {
                    numberOfPiles = number;
                    break;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("PLEASE ENTER A NUMBER BETWEEN 1 AND " + MAX_PILES + ".");
        }
    }

    private static void takePiles() {
        System.out.println("ENTER PILE SIZES.");
        for (int i = 1; i <= numberOfPiles; i++) {
            while (true) {
                System.out.print(i + "?");
                String answer = scanner.nextLine().trim();
                try {
                    int numberOfObjects = Integer.parseInt(answer);
                    if (numberOfObjects >= 1 && numberOfObjects <= MAX_PILE_SIZE) {
                        piles[i] = numberOfObjects;
                        break;
                    }
                } catch (NumberFormatException ignored) {
                }
                System.out.println("PLEASE ENTER A NUMBER BETWEEN 1 AND " + MAX_PILE_SIZE + ".");
            }
        }
    }

    private static void takeFirstMove() {
        while (true) {
            System.out.print("DO YOU WANT TO MOVE FIRST?  ");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("YES")) {
                currentTurn = MoveOption.PLAYER;
                break;
            } else if (answer.equalsIgnoreCase("NO")) {
                currentTurn = MoveOption.MACHINE;
                break;
            } else {
                System.out.println("PLEASE ANSWER YES OR NO.");
            }
        }
    }

    private static void takePlayerMove() {
        while (true) {
            System.out.print("PILE NUMBER? ");
            String pileAnswer = scanner.nextLine().trim();
            try {
                int pileNumber = Integer.parseInt(pileAnswer);
                if (pileNumber >= 1 && pileNumber <= numberOfPiles && piles[pileNumber] > 0) {
                    while (true) {
                        System.out.print("NUMBER TO BE REMOVED? ");
                        String takeAnswer = scanner.nextLine().trim();
                        try {
                            int numberToTake = Integer.parseInt(takeAnswer);
                            if (numberToTake >= 1 && numberToTake <= piles[pileNumber]) {
                                piles[pileNumber] -= numberToTake;
                                currentTurn = MoveOption.MACHINE;
                                return;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                        System.out.println("PLEASE ENTER A NUMBER BETWEEN 1 AND " + piles[pileNumber] + ".");
                    }
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("PLEASE ENTER A VALID NON-EMPTY PILE NUMBER.");
        }
    }

    private static void printPiles() {
        System.out.println("PILE SIZES");
        for (int i = 1; i <= numberOfPiles; i++) {
            System.out.println("PILE " + i + ": " + piles[i]);
        }
    }

    private static void takeReplayOption() {
        while (true) {
            System.out.print("DO YOU WANT TO PLAY AGAIN?  ");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("YES")) {
                replay = true;
                break;
            } else if (answer.equalsIgnoreCase("NO")) {
                replay = false;
                break;
            } else {
                System.out.println("PLEASE ANSWER YES OR NO.");
            }
        }
    }

    private static void changeToBinary() {
        for (int i = 1; i <= numberOfPiles; i++) {
            int number = piles[i];
            for (int j = 0; j < BITS; j++) {
                pilesInBinary[i][j] = number % 2;
                number /= 2;
            }
        }
    }

    private static boolean allZero() {
        for (int i = 1; i <= numberOfPiles; i++) {
            if (piles[i] != 0) {
                return false;
            }
        }
        return true;
    }

    private static boolean allOnesAndEven() {
        int count = 0;
        for (int i = 1; i <= numberOfPiles; i++) {
            if (piles[i] == 1) {
                count++;
            } else if (piles[i] != 0) {
                return false;
            }
        }
        return count % 2 == 0;
    }

    private static void computerPlay() {
        changeToBinary();
        if (isBalanced()) {
            randomize();
        } else {
            balance();
        }
        if (winOption == WinOption.AVOID_LAST && allOnesAndEven()) {
            adjustForAvoidLast();
        }
        currentTurn = MoveOption.PLAYER;
    }

    private static boolean isBalanced() {
        for (int j = BITS - 1; j >= 0; j--) {
            int count = 0;
            for (int i = 1; i <= numberOfPiles; i++) {
                if (pilesInBinary[i][j] != 0) {
                    count++;
                }
            }
            if (count % 2 == 1) {
                return false;
            }
        }
        return true;
    }

    private static void randomize() {
        List<Integer> nonEmptyPiles = new ArrayList<>();
        for (int i = 1; i <= numberOfPiles; i++) {
            if (piles[i] > 0) {
                nonEmptyPiles.add(i);
            }
        }
        selectedPile = nonEmptyPiles.get(rand.nextInt(nonEmptyPiles.size()));
        int randomTake = rand.nextInt(piles[selectedPile]) + 1;
        piles[selectedPile] -= randomTake;
    }

    private static void balance() {
        for (int j = BITS - 1; j >= 0; j--) {
            int count = 0;
            int highest = 0;
            for (int i = 1; i <= numberOfPiles; i++) {
                if (pilesInBinary[i][j] == 0) {
                    continue;
                }
                count++;
                if (piles[i] > highest) {
                    highest = piles[i];
                    selectedPile = i;
                }
            }
            if (count % 2 == 1) {
                piles[selectedPile] = 0;
                for (int z = 0; z < BITS; z++) {
                    pilesInBinary[selectedPile][z] = 0;
                    int bitCount = 0;
                    for (int i = 1; i <= numberOfPiles; i++) {
                        if (pilesInBinary[i][z] != 0) {
                            bitCount++;
                        }
                    }
                    piles[selectedPile] += (bitCount % 2) * (1 << z);
                }
                return;
            }
        }
    }

    private static void adjustForAvoidLast() {
        int targetPile = (selectedPile >= 1 && selectedPile <= numberOfPiles) ? selectedPile : 0;
        if (targetPile == 0 || piles[targetPile] == 0) {
            for (int i = 1; i <= numberOfPiles; i++) {
                if (piles[i] > 0) {
                    targetPile = i;
                    break;
                }
            }
        }
        if (targetPile > 0) {
            piles[targetPile] = (piles[targetPile] == 1) ? 0 : 1;
            selectedPile = targetPile;
        }
    }

    private static void playGame() {
        firstGame = false;
        takeWinOption();
        takeNumberOfPiles();
        takePiles();
        takeFirstMove();

        while (true) {
            if (allZero()) {
                if (winOption == WinOption.TAKE_LAST && currentTurn == MoveOption.PLAYER) {
                    System.out.println("Machine wins");
                } else if (winOption == WinOption.AVOID_LAST && currentTurn == MoveOption.MACHINE) {
                    System.out.println("Machine wins");
                } else {
                    System.out.println("Player wins");
                }
                takeReplayOption();
                break;
            } else {
                switch (currentTurn) {
                    case MACHINE:
                        computerPlay();
                        break;
                    case PLAYER:
                        takePlayerMove();
                        break;
                }
            }
            printPiles();
        }
    }
}