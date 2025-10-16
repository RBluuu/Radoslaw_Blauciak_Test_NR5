package zadanienr4;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;

public class Consumer {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 6666);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("CONSUMER");
            System.out.println("Consumer connected. Listening for messages...");

            String message;
            try {
                while ((message = reader.readLine()) != null) {
                    System.out.println("Received: " + message);
                    if (message.trim().equalsIgnoreCase("quit")) {
                        System.out.println("Received 'quit' — closing consumer...");
                        break;
                    }
                }
            } catch (SocketException e) {
                System.out.println("Connection closed by server.");
            }

            System.out.println("Consumer disconnected.");

        }
    }
}
