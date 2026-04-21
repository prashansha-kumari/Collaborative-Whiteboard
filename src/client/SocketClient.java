package client;

import java.io.*;
import java.net.Socket;

public class SocketClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public interface Listener {
        void onMessage(String msg);
    }

    public SocketClient(String host, int port, String room, Listener listener) {
        try {
            socket = new Socket(host, port);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // send room code
            out.println(room);

            // listen thread
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        listener.onMessage(msg);
                    }
                } catch (Exception e) {
                    System.out.println("Disconnected");
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }
}