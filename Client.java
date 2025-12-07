import java.io.*;
import java.net.*;

public class Client {

    public static void main(String[] args) throws Exception {

        BufferedReader keyboard =
                new BufferedReader(new InputStreamReader(System.in));

        System.out.print("Enter your name: ");
        String name = keyboard.readLine();

        Socket socket = new Socket("localhost", 1234);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        System.out.println("\n===============================");
        System.out.println("  💬 Welcome to Chat Room 💬   ");
        System.out.println("===============================\n");

        // THREAD TO READ MESSAGES
        Thread reader = new Thread(() -> {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (Exception e) {
                System.out.println("❌ Disconnected from server.");
            }
        });

        reader.start();

        // MAIN THREAD TO SEND MESSAGES
        while (true) {
            String msg = keyboard.readLine();
            out.println("[" + name + "]: " + msg);
        }
    }
}
