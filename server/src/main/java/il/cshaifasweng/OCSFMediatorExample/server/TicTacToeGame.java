
package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMove;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;

import java.util.Arrays;
import java.util.Random;

public class TicTacToeGame {

    private final char[][] board = new char[3][3];

    private char currentTurn;
    private char winner = ' ';
    private boolean gameOver = false;
    private int movesMade = 0;

    public TicTacToeGame() {

        // Start with an empty board
        for (char[] row : board) {
            Arrays.fill(row, ' ');
        }

        // Randomly choose who starts
        currentTurn = new Random().nextBoolean() ? 'X' : 'O';
    }

    public synchronized boolean makeMove(char symbol, GameMove move) {

        if (move == null || gameOver || symbol != currentTurn) {
            return false;
        }

        int row = move.getRow();
        int col = move.getColumn();

        // Check board boundaries
        if (row < 0 || row >= 3 || col < 0 || col >= 3) {
            return false;
        }

        // Check whether the square is occupied
        if (board[row][col] != ' ') {
            return false;
        }

        board[row][col] = symbol;
        movesMade++;

        if (hasWon(symbol)) {
            gameOver = true;
            winner = symbol;
        } else if (movesMade == 9) {
            gameOver = true;
        } else {
            // Switch turns
            currentTurn = (symbol == 'X') ? 'O' : 'X';
        }

        return true;
    }

    private boolean hasWon(char symbol) {

        for (int i = 0; i < 3; i++) {
            // Check rows
            if (board[i][0] == symbol &&
                    board[i][1] == symbol &&
                    board[i][2] == symbol) {
                return true;
            }

            // Check columns
            if (board[0][i] == symbol &&
                    board[1][i] == symbol &&
                    board[2][i] == symbol) {
                return true;
            }
        }

        // Check diagonals
        return (board[0][0] == symbol &&
                board[1][1] == symbol &&
                board[2][2] == symbol)
                ||
                (board[0][2] == symbol &&
                        board[1][1] == symbol &&
                        board[2][0] == symbol);
    }

    public synchronized GameState getState() {

        String message;

        if (gameOver) {
            message = (winner == ' ')
                    ? "Draw!"
                    : "Player " + winner + " wins!";
        } else {
            message = "Player " + currentTurn + "'s turn";
        }

        return new GameState(
                board, currentTurn, gameOver, winner, message
        );
    }

    public synchronized GameState getState(String message) {
        return new GameState(
                board, currentTurn, gameOver, winner, message
        );
    }
}
