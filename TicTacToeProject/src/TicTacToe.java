import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class TicTacToe extends JFrame {
    private JButton[][] buttons = new JButton[3][3];
    private char[][] board = new char[3][3];
    private int playerScore = 0, compScore = 0, roundCount = 0;
    private JLabel scoreLabel, statusLabel;
    private JComboBox<String> difficultyBox;
    private Random random = new Random();

    public TicTacToe() {
        setTitle("Tic-Tac-Toe Pro");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header Panel: Scores and Difficulty
        JPanel header = new JPanel(new GridLayout(2, 1));
        scoreLabel = new JLabel("You: 0 | Computer: 0 (Round: 0/10)", SwingConstants.CENTER);
        
        JPanel controls = new JPanel();
        controls.add(new JLabel("Difficulty:"));
        difficultyBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        JButton resetBtn = new JButton("Full Restart");
        resetBtn.addActionListener(e -> fullReset());
        
        controls.add(difficultyBox);
        controls.add(resetBtn);
        header.add(scoreLabel);
        header.add(controls);
        add(header, BorderLayout.NORTH);

        // Grid
        JPanel grid = new JPanel(new GridLayout(3, 3));
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j] = new JButton("");
                buttons[i][j].setFont(new Font("Arial", Font.BOLD, 40));
                final int r = i, c = j;
                buttons[i][j].addActionListener(e -> playerMove(r, c));
                grid.add(buttons[i][j]);
            }
        }
        add(grid, BorderLayout.CENTER);

        resetBoard();
        setVisible(true);
    }

    private void playerMove(int r, int c) {
        if (board[r][c] == ' ' && roundCount < 10) {
            updateSquare(r, c, 'X');
            if (checkWin('X')) {
                handleEndRound("You won this round!");
                playerScore++;
            } else if (isBoardFull()) {
                handleEndRound("It's a tie!");
            } else {
                computerMove();
            }
        }
    }

    private void computerMove() {
        String level = (String) difficultyBox.getSelectedItem();
        if (level.equals("Easy")) moveRandom();
        else if (level.equals("Medium")) moveMedium();
        else moveHard(); // Minimax

        if (checkWin('O')) {
            handleEndRound("Computer won this round!");
            compScore++;
        } else if (isBoardFull()) {
            handleEndRound("It's a tie!");
        }
    }

    // --- DIFFICULTY STRATEGIES ---
    
    private void moveRandom() {
        ArrayList<int[]> spaces = getFreeSpaces();
        if (!spaces.isEmpty()) {
            int[] move = spaces.get(random.nextInt(spaces.size()));
            updateSquare(move[0], move[1], 'O');
        }
    }

    private void moveMedium() {
        // 1. Try to win
        int[] win = findWinningMove('O');
        if (win != null) { updateSquare(win[0], win[1], 'O'); return; }
        // 2. Block player
        int[] block = findWinningMove('X');
        if (block != null) { updateSquare(block[0], block[1], 'O'); return; }
        // 3. Otherwise random
        moveRandom();
    }

    private void moveHard() {
        int bestScore = Integer.MIN_VALUE;
        int moveR = -1, moveC = -1;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    board[i][j] = 'O';
                    int score = minimax(board, 0, false);
                    board[i][j] = ' ';
                    if (score > bestScore) { bestScore = score; moveR = i; moveC = j; }
                }
            }
        }
        if (moveR != -1) updateSquare(moveR, moveC, 'O');
    }

    // --- CORE UTILS ---

    private void handleEndRound(String msg) {
        roundCount++;
        scoreLabel.setText("You: " + playerScore + " | Computer: " + compScore + " (Round: " + roundCount + "/10)");
        
        if (roundCount >= 10) {
            String winner = playerScore > compScore ? "YOU ARE THE CHAMPION!" : (compScore > playerScore ? "COMPUTER IS THE CHAMPION!" : "SERIES TIED!");
            JOptionPane.showMessageDialog(this, msg + "\n\nSeries Over: " + winner);
            fullReset();
        } else {
            JOptionPane.showMessageDialog(this, msg + "\nStarting next round...");
            resetBoard();
        }
    }

    private void fullReset() {
        playerScore = 0; compScore = 0; roundCount = 0;
        scoreLabel.setText("You: 0 | Computer: 0 (Round: 0/10)");
        resetBoard();
    }

    private void resetBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = ' ';
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
                buttons[i][j].setBackground(null);
            }
        }
    }

    private void updateSquare(int r, int c, char s) {
        board[r][c] = s;
        buttons[r][c].setText(String.valueOf(s));
        buttons[r][c].setEnabled(false);
    }

    private int[] findWinningMove(char s) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    board[i][j] = s;
                    boolean win = checkWin(s);
                    board[i][j] = ' ';
                    if (win) return new int[]{i, j};
                }
            }
        }
        return null;
    }

    private int minimax(char[][] b, int depth, boolean isMax) {
        if (checkWin('O')) return 10 - depth;
        if (checkWin('X')) return depth - 10;
        if (isBoardFull()) return 0;
        int best = isMax ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j] == ' ') {
                    b[i][j] = isMax ? 'O' : 'X';
                    int score = minimax(b, depth + 1, !isMax);
                    b[i][j] = ' ';
                    best = isMax ? Math.max(best, score) : Math.min(best, score);
                }
            }
        }
        return best;
    }

    private boolean checkWin(char s) {
        for (int i = 0; i < 3; i++) {
            if ((board[i][0] == s && board[i][1] == s && board[i][2] == s) ||
                (board[0][i] == s && board[1][i] == s && board[2][i] == s)) return true;
        }
        return (board[0][0] == s && board[1][1] == s && board[2][2] == s) ||
               (board[0][2] == s && board[1][1] == s && board[2][0] == s);
    }

    private boolean isBoardFull() {
        for (char[] row : board) for (char c : row) if (c == ' ') return false;
        return true;
    }

    private ArrayList<int[]> getFreeSpaces() {
        ArrayList<int[]> list = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == ' ') list.add(new int[]{i, j});
        return list;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToe::new);
    }
}