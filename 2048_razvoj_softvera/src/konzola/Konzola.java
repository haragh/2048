// GameConsole.java - Console variant of the game
package konzola;

import logika.Logika;
import java.util.Scanner;

/**
 * Klasa koja omogućava interaktivnu igru 2048 putem konzole.
 * Igrači mogu koristiti WASD tastere za pomjeranje pločica (W - gore, S - dole, A - lijevo, D - desno).
 * Igra se završava kada igrač ne može više pomjerati pločice ili odluči da napusti igru.
 */
public class Konzola {
    public static void main(String[] args) {
        Logika game = new Logika(4);  // Podrazumijevana veličina 4x4
        Scanner scanner = new Scanner(System.in);

        // Glavna petlja igre
        while (!game.isGameOver()) {
            printBoard(game);  // Ispis ploče
            System.out.println("Score: " + game.getScore() + " | High Score: " + game.getHighScore());
            System.out.println("Use WASD to move (W=Up, D=Right, S=Down, A=Left). Type Q to quit.");
            String input = scanner.nextLine().toUpperCase();

            if (input.equals("Q")) {
                break;  // Izađe iz igre ako igrač unese Q
            }

            // Obrada korisničkog unosa za pomjeranje pločica
            switch (input) {
                case "W": game.move(0); break;  // Pomjeranje prema gore
                case "D": game.move(1); break;  // Pomjeranje prema desno
                case "S": game.move(2); break;  // Pomjeranje prema dole
                case "A": game.move(3); break;  // Pomjeranje prema lijevo
                default: System.out.println("Invalid input!"); continue;  // Nevalidan unos
            }
        }

        // Ispis ploče nakon završetka igre
        printBoard(game);
        System.out.println("Game Over! Final Score: " + game.getScore());
    }

    /**
     * Ispisuje trenutnu ploču igre u konzoli.
     * Prazne ćelije se prikazuju kao tačke ('.'), a brojevi se prikazuju sa tabulatorima radi boljeg formatiranja.
     *
     * @param game Objekt igre iz kojeg se dohvaća ploča.
     */
    private static void printBoard(Logika game) {
        int[][] board = game.getBoard();
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                System.out.print((board[i][j] == 0 ? "." : board[i][j]) + "\t");
            }
            System.out.println();
        }
    }
}
