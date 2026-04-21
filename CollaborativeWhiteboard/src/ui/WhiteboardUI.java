package ui;

import client.SocketClient;
import model.DrawingData;
import model.User;

import javax.swing.*;
import java.awt.*;

public class WhiteboardUI extends JFrame {

    private DrawingPanel drawingPanel;
    private ChatPanel chatPanel;
    private SocketClient client;

    public WhiteboardUI(User user, String roomCode, boolean isCreator) {

        setTitle("Whiteboard - " + roomCode);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== DRAWING PANEL =====
        drawingPanel = new DrawingPanel(data -> {
            if (client != null) {
                client.sendMessage(data.serialize());
            }
        });

        // ===== SOCKET CLIENT =====
        client = new SocketClient("localhost", 5000, roomCode, message -> {

            if (message.startsWith("DRAW")) {
                DrawingData d = DrawingData.deserialize(message);
                if (d != null) drawingPanel.drawFromNetwork(d);
            }

            else if (message.startsWith("CHAT")) {
                String[] p = message.split("\\|", 3);
                chatPanel.receive(p[1] + ": " + p[2]); // ✅ always show
            }
        });
        // ===== CHAT PANEL (AFTER CLIENT) =====
        chatPanel = new ChatPanel(client, user.getUsername());

        // ===== TOOL PANEL =====
        ToolPanel toolPanel = new ToolPanel(drawingPanel);

        // ===== ADD COMPONENTS =====
        add(toolPanel, BorderLayout.NORTH);
        add(drawingPanel, BorderLayout.CENTER);
        add(chatPanel, BorderLayout.EAST);

        setVisible(true);
    }
}