package zadanienr4;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Publikator {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 6666);
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            writer.println("PUBLISHER");
            System.out.println("Publisher connected. Type messages to send:");

            String line;
            while ((line = console.readLine()) != null) {
                if (line.trim().equalsIgnoreCase("quit")) {
                    writer.println("quit");
                    System.out.println("Exiting publisher...");
                    break;
                }
                writer.println(line);
            }
            System.out.println("Publisher closed.");
        }
    }