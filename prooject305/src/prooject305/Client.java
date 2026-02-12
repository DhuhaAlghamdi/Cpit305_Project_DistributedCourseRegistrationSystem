package prooject305;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 *
 * @author dhuha
 */
public class Client {

    public static String getAnnouncement() {

        try {
            Socket socket = new Socket("127.0.0.1", 9900);

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner in = new Scanner(socket.getInputStream());

            out.println("GET_ANNOUNCEMENT");

            String response = in.nextLine();

            socket.close();
            return response;

        } catch (Exception e) {
            return "Error: Cannot connect to Announcement Server.";
        }
    }
}