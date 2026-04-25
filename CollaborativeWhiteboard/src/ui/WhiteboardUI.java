package ui;

import client.SocketClient;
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

        client = new SocketClient("localhost", 5000, roomCode, message -> {

            if (message.startsWith("DRAW")) {
                String[] p = message.split("\\|");
                drawingPanel.drawFromNetwork(
                        Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]),
                        Integer.parseInt(p[3]),
                        Integer.parseInt(p[4])
                );
            }

            else if (message.startsWith("CHAT")) {
                String[] p = message.split("\\|", 3);
                chatPanel.receive(p[1] + ": " + p[2]);
            }

            else if (message.startsWith("CURSOR")) {
                String[] p = message.split("\\|");

                String cursorUser = p[1];
                int x = Integer.parseInt(p[2]);
                int y = Integer.parseInt(p[3]);

                if (!cursorUser.equals(user.getUsername())) {
                    drawingPanel.updateCursor(cursorUser, x, y);
                }
            }
        });

        drawingPanel = new DrawingPanel(user.getUsername(), msg -> client.sendMessage(msg));
        chatPanel = new ChatPanel(client, user.getUsername());
        ToolPanel toolPanel = new ToolPanel(drawingPanel);

        add(toolPanel, BorderLayout.NORTH);
        add(drawingPanel, BorderLayout.CENTER);
        add(chatPanel, BorderLayout.EAST);

        setVisible(true);
    }
}