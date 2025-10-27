package logika;

import java.io.*;
import java.util.Arrays;

/**
 * Klasa koja upravlja logikom igre 2048.
 * Omogućava pomjeranje pločica, provjeru završetka igre, te spremanje i učitavanje stanja igre i rezultata.
 */
public class Logika {
    private int[][] board;
    private int score;
    private int highScore;
    private int gridSize;

    /**
     * Konstruktor za inicijalizaciju nove igre sa odabranom veličinom ploče.
     *
     * @param size Veličina ploče (4x4 ili 5x5).
     */
    public Logika(int size) {
        this.gridSize = size;
        this.board = new int[size][size];
        this.score = 0;
        this.highScore = 0;
        spawnNewTile(); 
        spawnNewTile(); 
    }

    /**
     * Vraća trenutnu ploču igre.
     *
     * @return Ploča igre kao 2D niz.
     */
    public int[][] getBoard() {
        return board;
    }

    /**
     * Vraća trenutni rezultat igre.
     *
     * @return Trenutni rezultat igre.
     */
    public int getScore() {
        return score;
    }

    /**
     * Vraća najbolji rezultat.
     *
     * @return Najbolji rezultat igre.
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * Spremanje stanja igre i rezultata.
     */
    public void saveGameState() {
        try (ObjectOutputStream gameStateStream = new ObjectOutputStream(new FileOutputStream("gameState.dat"));
             ObjectOutputStream scoreStream = new ObjectOutputStream(new FileOutputStream("highScore.dat"))) {
            gameStateStream.writeObject(board);
            scoreStream.writeInt(score);
            scoreStream.writeInt(highScore);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Učitavanje stanja igre i rezultata.
     */
    public void loadGameState() {
        try (ObjectInputStream gameStateStream = new ObjectInputStream(new FileInputStream("gameState.dat"));
             ObjectInputStream scoreStream = new ObjectInputStream(new FileInputStream("highScore.dat"))) {
            board = (int[][]) gameStateStream.readObject();
            score = scoreStream.readInt();
            highScore = scoreStream.readInt();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Pokreće igru i pomiče pločice prema zadanim smjerovima.
     *
     * @param direction Smjer pomicanja: 0 za gore, 1 za desno, 2 za dolje, 3 za lijevo.
     */
    public void move(int direction) {
        int[][] newBoard = new int[gridSize][gridSize];

        switch (direction) {
            case 0: // Up
                for (int col = 0; col < gridSize; col++) {
                    int[] column = new int[gridSize];
                    int idx = 0;
                    for (int row = 0; row < gridSize; row++) {
                        if (board[row][col] != 0) {
                            column[idx++] = board[row][col];
                        }
                    }
                    merge(column);
                    for (int row = 0; row < gridSize; row++) {
                        newBoard[row][col] = column[row];
                    }
                }
                break;
            case 1: // Right
                for (int row = 0; row < gridSize; row++) {
                    int[] line = new int[gridSize];
                    int idx = 0;
                    for (int col = gridSize - 1; col >= 0; col--) {
                        if (board[row][col] != 0) {
                            line[idx++] = board[row][col];
                        }
                    }
                    merge(line);
                    for (int col = 0; col < gridSize; col++) {
                        newBoard[row][gridSize - 1 - col] = line[col];
                    }
                }
                break;
            case 2: // Down
                for (int col = 0; col < gridSize; col++) {
                    int[] column = new int[gridSize];
                    int idx = 0;
                    for (int row = gridSize - 1; row >= 0; row--) {
                        if (board[row][col] != 0) {
                            column[idx++] = board[row][col];
                        }
                    }
                    merge(column);
                    for (int row = 0; row < gridSize; row++) {
                        newBoard[gridSize - 1 - row][col] = column[row];
                    }
                }
                break;
            case 3: // Left
                for (int row = 0; row < gridSize; row++) {
                    int[] line = new int[gridSize];
                    int idx = 0;
                    for (int col = 0; col < gridSize; col++) {
                        if (board[row][col] != 0) {
                            line[idx++] = board[row][col];
                        }
                    }
                    merge(line);
                    for (int col = 0; col < gridSize; col++) {
                        newBoard[row][col] = line[col];
                    }
                }
                break;
        }

        board = newBoard;
        spawnNewTile();
    }

    /**
     * Spaja pločice u jednom redu ili koloni prema pravilima igre 2048.
     *
     * @param line Red ili kolona pločica koje se spajaju.
     */
    private void merge(int[] line) {
        for (int i = 0; i < line.length - 1; i++) {
            if (line[i] != 0 && line[i] == line[i + 1]) {
                line[i] *= 2;
                score += line[i];
                line[i + 1] = 0;
            }
        }

        // Ne-negativne vrijednosti lijevo
        int idx = 0;
        for (int i = 0; i < line.length; i++) {
            if (line[i] != 0) {
                line[idx++] = line[i];
            }
        }
        for (int i = idx; i < line.length; i++) {
            line[i] = 0;
        }
    }

    /**
     * random ploca
     */
    private void spawnNewTile() {
        int emptyCount = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (board[i][j] == 0) emptyCount++;
            }
        }

        if (emptyCount == 0) return;

        int randomPosition = (int) (Math.random() * emptyCount);
        int value = Math.random() < 0.9 ? 2 : 4;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (board[i][j] == 0) {
                    if (randomPosition == 0) {
                        board[i][j] = value;
                        return;
                    }
                    randomPosition--;
                }
            }
        }
    }

    /**
     * Provjerava je li igra završena.
     *
     * @return True ako je igra završena.
     */
    public boolean isGameOver() {
        // Check if there are any empty cells or if adjacent tiles can merge
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (board[i][j] == 0) return false;
                if (i + 1 < gridSize && board[i][j] == board[i + 1][j]) return false;
                if (j + 1 < gridSize && board[i][j] == board[i][j + 1]) return false;
            }
        }
        return true;
    }

    /**
     * Provjerava je li igrač postigao 2048.
     *
     * @return True ako je igrač postigao 2048.
     */
    public boolean hasReached2048() {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (board[i][j] == 2048) {
                    return true;
                }
            }
        }
        return false;
    }
}
