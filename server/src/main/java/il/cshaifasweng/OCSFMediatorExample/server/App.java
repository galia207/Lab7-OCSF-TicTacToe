package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

/**
 * Hello world!
 *
 */
public class App 
{
	
	private static SimpleServer server;

    public static void main(String[] args)
            throws IOException, InterruptedException {

        server = new SimpleServer(3000);

        System.out.println("Starting Lab 7 Server...");

        server.listen();

        System.out.println("Listening now: " + server.isListening());

        Thread.sleep(3000);

        System.out.println("Listening after 3 seconds: "
                + server.isListening());
    }

}
