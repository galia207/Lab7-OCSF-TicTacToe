
package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final char[][] board;
    private final char currentTurn;
    private final boolean gameOver;
    private final char winner;
    private final String message;

    public GameState(char[][] board, char currentTurn,
                     boolean gameOver, char winner,
                     String message) {
        this.board = copyBoard(board);
        this.currentTurn = currentTurn;
        this.gameOver = gameOver;
        this.winner = winner;
        this.message = message;
    }

    public char[][] getBoard() {
        return copyBoard(board);
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public char getWinner() {
        return winner;
    }

    public String getMessage() {
        return message;
    }

    private static char[][] copyBoard(char[][] source) {
        char[][] copy = new char[source.length][];

        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }

        return copy;
    }
}
