package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.PlayerAssignment;


public class SimpleClient extends AbstractClient {
	
	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}


	@Override
	protected void handleMessageFromServer(Object msg) {

		// Original warning functionality
		if (msg instanceof Warning) {
			EventBus.getDefault().post(
					new WarningEvent((Warning) msg));
		}

		// Tic-Tac-Toe board updates
		else if (msg instanceof GameState) {
			EventBus.getDefault().post(msg);
		}

		// X or O assignment
		else if (msg instanceof PlayerAssignment) {
			EventBus.getDefault().post(msg);
		}

		// Waiting, connection, and status messages
		else if (msg instanceof String) {
			System.out.println(msg);
			EventBus.getDefault().post(msg);
		}

		else {
			System.out.println(msg);
		}
	}


	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}

}
