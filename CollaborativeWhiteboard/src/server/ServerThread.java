package server;

import java.io.*;
import java.net.Socket;

public class ServerThread extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String room;

    public ServerThread(Socket socket) {
        this.socket = socket;

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // First message = room code
            room = in.readLine();

            // Join room
            RoomManager.joinRoom(room, this);

            System.out.println("Client joined room: " + room);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {

                System.out.println("Received: " + msg);

                // 🔥 BROADCAST TO ALL USERS
                RoomManager.broadcast(room, msg);
            }

        } catch (Exception e) {
            System.out.println("Client disconnected");
        } finally {
            RoomManager.leaveRoom(room, this);
        }
    }

    // 🔥 VERY IMPORTANT
    public void sendMessage(String msg) {
        out.println(msg);
    }
}