package server;

import java.io.*;
import java.net.Socket;

public class ServerThread extends Thread {

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String room;

    public ServerThread(Socket socket) {
        this.socket = socket;

        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void run() {

        try {
            room = reader.readLine();
            System.out.println("Joined room: " + room);

            RoomManager.joinRoom(room, this);

            String msg;

            while ((msg = reader.readLine()) != null) {

                System.out.println("Received: " + msg);

                RoomManager.broadcast(room, msg);
            }

        } catch (Exception e) {
            System.out.println("Client disconnected");
        }
    }

    public void sendMessage(String msg) {
        writer.println(msg);
    }
}