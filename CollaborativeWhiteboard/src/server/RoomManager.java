package server;

import java.util.*;

public class RoomManager {

    private static Map<String, List<ServerThread>> rooms = new HashMap<>();

    public static synchronized void joinRoom(String room, ServerThread client) {

        rooms.putIfAbsent(room, new ArrayList<>());
        rooms.get(room).add(client);

        System.out.println("Room [" + room + "] size: " + rooms.get(room).size());
    }

    public static synchronized void broadcast(String room, String msg) {

        if (!rooms.containsKey(room)) return;

        System.out.println("Broadcasting to room [" + room + "]: " + msg);

        for (ServerThread c : rooms.get(room)) {
            c.sendMessage(msg);
        }
    }

    public static synchronized void leaveRoom(String room, ServerThread client) {
        if (rooms.containsKey(room)) {
            rooms.get(room).remove(client);
        }
    }
}