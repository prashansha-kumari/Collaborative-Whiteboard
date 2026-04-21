package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Server Entry Point
 */
public class ServerMain {

    private static final int PORT = 5000;

    public static void main(String[] args) {

        System.out.println("🚀 Server Starting on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("✅ New client connected: " + socket);

                // Create thread for each client
                ServerThread thread = new ServerThread(socket);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("❌ Server Error!");
            e.printStackTrace();
        }
    }
}