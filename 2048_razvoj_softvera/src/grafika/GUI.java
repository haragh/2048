package grafika;

import logika.Logika;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Klasa koja omogućava grafičko korisničko sučelje (GUI) za igru 2048.
 * Igrač može koristiti strelice za pomjeranje pločica (gore, desno, dole, lijevo).
 * Kada igrač postigne 2048 ili se igra završi, pojavljuje se odgovarajući ekran sa rezultatima.
 * Takođe sadrži dugmadi za spremanje i učitavanje igre.
 */
public class GUI extends JFrame {
    private Logika game;
    private JPanel boardPanel;
    private JButton[][] tiles;
    private boolean gameOver = false;
    private boolean victory = false;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JButton saveButton, loadButton;

    /**
     * Konstruktor koji inicijalizuje GUI i pokreće igru sa odabranom veličinom ploče.
     * Dodaje dugmadi za spremanje i učitavanje igre.
     */
    public GUI() {
        // Start a new game with the chosen size
        String[] options = {"4x4", "5x5"};
        int choice = JOptionPane.showOptionDialog(this, "Choose grid size:", "Select Grid Size",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        int size = (choice == 0) ? 4 : 5;
        game = new Logika(size);

        setTitle("2048 Game");
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setResizable(false);

        // Panel for scores
        JPanel scorePanel = new JPanel();
        scorePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        scoreLabel = new JLabel("Score: " + game.getScore());
        highScoreLabel = new JLabel("High Score: " + game.getHighScore());
        scorePanel.add(scoreLabel);
        scorePanel.add(highScoreLabel);
        add(scorePanel, BorderLayout.NORTH);

        // Create board
        boardPanel = new JPanel(new GridLayout(game.getBoard().length, game.getBoard().length));
        tiles = new JButton[game.getBoard().length][game.getBoard().length];
        for (int i = 0; i < game.getBoard().length; i++) {
            for (int j = 0; j < game.getBoard().length; j++) {
                tiles[i][j] = new JButton();
                tiles[i][j].setFont(new Font("Arial", Font.PLAIN, 24));
                tiles[i][j].setEnabled(false);
                tiles[i][j].setBackground(Color.lightGray);
                boardPanel.add(tiles[i][j]);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Adding the save/load buttons
        JPanel buttonPanel = new JPanel();
        saveButton = new JButton("Save Game");
        loadButton = new JButton("Load Game");
        saveButton.addActionListener(e -> {
            game.saveGameState();
            JOptionPane.showMessageDialog(this, "Game and high score saved!");
        });
        loadButton.addActionListener(e -> {
            game.loadGameState();
            updateBoard();
        });
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Key listener for movements
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameOver) return;

                int key = e.getKeyCode();
                if (key == KeyEvent.VK_UP) {
                    game.move(0);
                } else if (key == KeyEvent.VK_RIGHT) {
                    game.move(1);
                } else if (key == KeyEvent.VK_DOWN) {
                    game.move(2);
                } else if (key == KeyEvent.VK_LEFT) {
                    game.move(3);
                }
                checkGameOver();
                updateBoard();
            }
        });

        setFocusable(true);
        updateBoard();
    }

    /**
     * Ažurira ploču igre u GUI-u. Prikazuje trenutni status pločica i rezultate.
     * Ako je igra završena ili je postignuta pobjeda, prikazuje odgovarajući ekran.
     */
    public void updateBoard() {
        if (victory || gameOver) {
            for (int i = 0; i < tiles.length; i++) {
                for (int j = 0; j < tiles[i].length; j++) {
                    tiles[i][j].setText("");
                    tiles[i][j].setBackground(Color.lightGray);
                }
            }
            if (victory) {
                showVictoryScreen();
            } else if (gameOver) {
                showGameOverScreen();
            }
            return;
        }

        int[][] board = game.getBoard();
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                int value = board[i][j];
                tiles[i][j].setText(value == 0 ? "" : String.valueOf(value));
                tiles[i][j].setBackground(getTileColor(value));
            }
        }

        scoreLabel.setText("Score: " + game.getScore());
        highScoreLabel.setText("High Score: " + game.getHighScore());
    }

    /**
     * Vraća boju pločice na temelju njenog broja.
     *
     * @param value Vrijednost pločice.
     * @return Boja pločice.
     */
    private Color getTileColor(int value) {
        switch (value) {
            case 2: return new Color(238, 228, 218);
            case 4: return new Color(237, 224, 200);
            case 8: return new Color(242, 177, 121);
            case 16: return new Color(245, 149, 99);
            case 32: return new Color(246, 124, 95);
            case 64: return new Color(246, 94, 59);
            case 128: return new Color(237, 207, 114);
            case 256: return new Color(237, 204, 97);
            case 512: return new Color(237, 200, 80);
            case 1024: return new Color(237, 197, 63);
            case 2048: return new Color(237, 194, 46);
            default: return new Color(204, 192, 179);
        }
    }

    /**
     * Provjerava da li je igra završena ili je postignuta pobjeda.
     */
    private void checkGameOver() {
        if (game.isGameOver()) {
            gameOver = true;
        } else if (game.hasReached2048()) {
            victory = true;
        }
    }

    /**
     * Prikazuje ekran s obavijesti o pobjedi.
     */
    private void showVictoryScreen() {
        JOptionPane.showMessageDialog(this, "You won! Continue playing?", "Victory", JOptionPane.INFORMATION_MESSAGE);
        int response = JOptionPane.showConfirmDialog(this, "Do you want to continue playing?", "Victory", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.NO_OPTION) {
            System.exit(0);
        } else {
            game = new Logika(game.getBoard().length);
            gameOver = false;
            victory = false;
            updateBoard();
        }
    }

    /**
     * Prikazuje ekran s obavijesti o završetku igre.
     */
    private void showGameOverScreen() {
        JOptionPane.showMessageDialog(this, "Game Over!\nScore: " + game.getScore() + "\nHigh Score: " + game.getHighScore(), "Game Over", JOptionPane.INFORMATION_MESSAGE);
        int response = JOptionPane.showConfirmDialog(this, "Do you want to restart?", "Game Over", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.NO_OPTION) {
            System.exit(0);
        } else {
            game = new Logika(game.getBoard().length);
            gameOver = false;
            victory = false;
            updateBoard();
        }
    }
}
