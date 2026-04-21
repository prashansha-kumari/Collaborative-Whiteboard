package ui;

import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

/**
 * Dashboard Screen
 */
public class DashboardUI extends JFrame {

    private User currentUser;

    public DashboardUI(User user) {
        this.currentUser = user;

        setTitle("Dashboard - Welcome " + user.getUsername());
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        setVisible(true);
    }

    private void initUI() {

        JPanel panel = new JPanel(new GridLayout(3, 1, 15, 15));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getUsername(), SwingConstants.CENTER);

        JButton createBtn = new JButton("Create Whiteboard");
        JButton joinBtn = new JButton("Join Whiteboard");

        panel.add(welcome);
        panel.add(createBtn);
        panel.add(joinBtn);

        add(panel);

        // Create Room
        createBtn.addActionListener(e -> {
            String roomCode = generateRoomCode();
            JOptionPane.showMessageDialog(this, "Room Created: " + roomCode);

            dispose();
            new WhiteboardUI(currentUser, roomCode, true);
        });

        // Join Room
        joinBtn.addActionListener(e -> {
            String roomCode = JOptionPane.showInputDialog("Enter Room Code:");

            if (roomCode != null && !roomCode.isEmpty()) {
                dispose();
                new WhiteboardUI(currentUser, roomCode, false);
            }
        });
    }

    private String generateRoomCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456789";
        StringBuilder code = new StringBuilder();
        Random rand = new Random();

        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return code.toString();
    }
}