package zadanienr4;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Server {
    private static final int PORT = 6666;
    private static final List<Socket> consumers = Collections.synchronizedList(new ArrayList<>());
    private static final BlockingQueue<String> messageQueue = new LinkedBlockingQueue<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);

        new Thread(() -> {
            while (true) {
                try {
                    String message = messageQueue.take();
                    synchronized (consumers) {
                        Iterator<Socket> iterator = consumers.iterator();
                        while (iterator.hasNext()) {
                            Socket c = iterator.next();
                            try {
                                PrintWriter out = new PrintWriter(c.getOutputStream(), true);
                                out.println(message);
                            } catch (IOException e) {
                                System.err.println("Consumer disconnected. Removing from list.");
                                iterator.remove();
                                try { c.close(); } catch (IOException ignored) {}
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();

        while (true) {
            Socket client = serverSocket.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            String role = reader.readLine();
            if ("CONSUMER".equalsIgnoreCase(role)) {
                consumers.add(client);
                System.out.println("New consumer connected: " + client);
            } else if ("PUBLISHER".equalsIgnoreCase(role)) {
                System.out.println("Publisher connected: " + client);
                String message;
                while ((message = reader.readLine()) != null) {
                    messageQueue.put(message);
                    System.out.println("Received message: " + message);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            consumers.remove(client);
        }
    }
}
