
package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.*;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	// Original warning application
	private static final ArrayList<SubscribedClient> SubscribersList =
			new ArrayList<>();

	// Tic-Tac-Toe players
	private ConnectionToClient player1;
	private ConnectionToClient player2;

	private char player1Symbol;
	private TicTacToeGame game;

	private final Random random = new Random();

	public SimpleServer(int port) {
		super(port);
	}

	// Wait until the client's interface is ready
	@Override
	protected synchronized void clientConnected(
			ConnectionToClient client) {

		System.out.println(
				"Client connected. Waiting for UI to be ready.");
	}

	// Handle player disconnection
	@Override
	protected synchronized void clientDisconnected(
			ConnectionToClient client) {

		SubscribersList.removeIf(
				subscriber -> subscriber.getClient().equals(client));

		if (client != player1 && client != player2) {
			return;
		}

		if (client == player1) {
			player1 = player2;
		}

		player2 = null;
		game = null;

		send(player1, "Opponent disconnected. Waiting...");

		System.out.println("A player disconnected.");
	}

	// Process messages received from clients
	@Override
	protected synchronized void handleMessageFromClient(
			Object msg, ConnectionToClient client) {

		if (msg == null) {
			return;
		}

		// Tic-Tac-Toe move
		if (msg instanceof GameMove) {

			GameMove move = (GameMove) msg;

			if (game == null) {
				send(client, "Waiting for second player...");
				return;
			}

			char symbol;

			if (client == player1) {
				symbol = player1Symbol;
			}
			else if (client == player2) {
				symbol = player1Symbol == 'X' ? 'O' : 'X';
			}
			else {
				send(client, "You are not a player.");
				return;
			}

			if (game.makeMove(symbol, move)) {
				broadcastGameState();
			}
			else {
				send(client,
						game.getState("Invalid move or not your turn."));
			}

			return;
		}

		String msgString = msg.toString();

		// Original warning functionality
		if (msgString.startsWith("#warning")) {

			Warning warning =
					new Warning("Warning from server!");

			send(client, warning);
		}

		// Client signals that its JavaFX interface is ready
		else if (msgString.equals("add client")) {

			if (client == player1 || client == player2) {
				return;
			}

			SubscribersList.add(new SubscribedClient(client));

			if (player1 == null) {

				player1 = client;

				send(player1, "Waiting for second player...");

				System.out.println("Player 1 ready.");
			}
			else if (player2 == null) {

				player2 = client;

				// Randomly assign X and O
				player1Symbol =
						random.nextBoolean() ? 'X' : 'O';

				char player2Symbol =
						player1Symbol == 'X' ? 'O' : 'X';

				// Create a new game
				game = new TicTacToeGame();

				// Send assignments to both players
				send(player1,
						new PlayerAssignment(player1Symbol));

				send(player2,
						new PlayerAssignment(player2Symbol));

				// Send the initial board
				broadcastGameState();

				System.out.println("Both players ready!");
			}
			else {
				send(client, "Game is full.");
			}
		}

		// Original unsubscribe functionality
		else if (msgString.startsWith("remove client")) {

			SubscribersList.removeIf(
					subscriber ->
							subscriber.getClient().equals(client));
		}
	}

	// Send board updates to both players
	private void broadcastGameState() {

		if (game == null) {
			return;
		}

		GameState state = game.getState();

		send(player1, state);
		send(player2, state);
	}

	// Send a message to one client
	private void send(ConnectionToClient client, Object message) {

		if (client == null) {
			return;
		}

		try {
			client.sendToClient(message);
		}
		catch (IOException e) {
			System.err.println(
					"Could not send message: " + e.getMessage());
		}
	}

	// Preserve original broadcast functionality
	public synchronized void sendToAllClients(String message) {

		for (SubscribedClient subscriber : SubscribersList) {
			send(subscriber.getClient(), message);
		}
	}
}
