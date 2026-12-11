
package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

public class PrimaryController {

	@FXML private GridPane boardGrid;
	@FXML private Label playerLabel;
	@FXML private Label statusLabel;

	private final Button[][] buttons = new Button[3][3];
	private char mySymbol = ' ';
	private GameState currentState;

	@FXML
	public void initialize() {
		// Create the 3x3 board
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				final int r = row;
				final int c = col;

				Button button = new Button("");
				button.setPrefSize(100, 100);
				button.setStyle(
						"-fx-font-size: 34px;" +
								"-fx-font-weight: bold;"
				);
				button.setDisable(true);
				button.setOnAction(event -> play(r, c));

				buttons[row][col] = button;
				boardGrid.add(button, col, row);
			}
		}

		EventBus.getDefault().register(this);

		try {
			SimpleClient.getClient().sendToServer("add client");
		} catch (IOException e) {
			statusLabel.setText("Cannot connect to server.");
		}
	}

	private void play(int row, int col) {
		try {
			SimpleClient.getClient().sendToServer(
					new GameMove(row, col)
			);
		} catch (IOException e) {
			statusLabel.setText("Could not send move.");
		}
	}

	@Subscribe
	public void onAssignment(PlayerAssignment assignment) {
		Platform.runLater(() -> {
			mySymbol = assignment.getSymbol();
			playerLabel.setText("You are Player " + mySymbol);
			updateBoard();
		});
	}

	@Subscribe
	public void onGameState(GameState state) {
		Platform.runLater(() -> {
			currentState = state;
			statusLabel.setText(state.getMessage());
			updateBoard();
		});
	}

	@Subscribe
	public void onStatusMessage(String message) {
		Platform.runLater(() -> {
			if (message.startsWith("Waiting") ||
					message.startsWith("Opponent") ||
					message.startsWith("Game is full")) {

				statusLabel.setText(message);

				if (message.startsWith("Opponent")) {
					currentState = null;
					mySymbol = ' ';
					playerLabel.setText("Waiting for player...");
					updateBoard();
				}
			}
		});
	}

	private void updateBoard() {
		char[][] board = currentState == null
				? new char[3][3]
				: currentState.getBoard();

		boolean myTurn = currentState != null
				&& !currentState.isGameOver()
				&& mySymbol == currentState.getCurrentTurn();

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				char value = board[row][col];

				boolean empty = value == ' ' || value == '\0';

				buttons[row][col].setText(
						empty ? "" : String.valueOf(value)
				);

				buttons[row][col].setDisable(
						!myTurn || !empty
				);
			}
		}
	}
}
