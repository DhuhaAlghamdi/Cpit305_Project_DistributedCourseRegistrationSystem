package prooject305;

import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;

/**
 *
 * @author dhuha
 */
public class Server {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(9900);
        System.out.println("Announcement Server running on port 9900...");

        // Announcements list
        String[] announcements = {
                "Registration Deadline: Dec 10",
                "Final Exams start Jan 2",
                "New course CPIT399 now available",
                "Advising week starts next Sunday",
                "Holiday next Thursday!"
        };

        Random rand = new Random();

        while (true) {

            Socket client = server.accept();
            System.out.println("Client connected: " + client.getInetAddress().getHostAddress());

            // Create a handler for each client (thread)
            Thread t = new Thread(() -> {
                try {

                    Scanner in = new Scanner(client.getInputStream());
                    PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                    String request = in.nextLine();

                    if (request.equals("GET_ANNOUNCEMENT")) {

                        // Select random announcement
                        String msg = announcements[rand.nextInt(announcements.length)];
                        out.println(msg);

                    } else {
                        out.println("INVALID REQUEST");
                    }

                    client.close();

                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            });

            t.start();
        }
    }
}