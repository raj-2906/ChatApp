import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static Set<PrintWriter> clientWriters = new HashSet<>();

    public static void main(String[] args) throws Exception {
        System.out.println("\n===============================");
        System.out.println("     🚀 Server Started!        ");
        System.out.println("===============================\n");

        ServerSocket serverSocket = new ServerSocket(1234);

        while (true) {
            Socket client = serverSocket.accept();
            System.out.println("👉 New Client Connected: " + client);

            ClientHandler handler = new ClientHandler(client);
            handler.start();
        }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                out = new PrintWriter(socket.getOutputStream(), true);

                synchronized (clientWriters) {
                    clientWriters.add(out);
                }

                String message;
                while ((message = in.readLine()) != null) {
                    broadcast(message);
                }

            } catch (Exception e) {
                System.out.println("❌ A client disconnected...");
            } finally {
                synchronized (clientWriters) {
                    clientWriters.remove(out);
                }
            }
        }

        private void broadcast(String message) {
            System.out.println("📩 Broadcasting: " + message);
            for (PrintWriter writer : clientWriters) {
                writer.println(message);
            }
        }
    }
}
