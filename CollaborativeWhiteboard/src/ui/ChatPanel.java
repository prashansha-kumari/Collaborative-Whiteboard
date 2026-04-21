package ui;

import client.SocketClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ChatPanel extends JPanel {

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private SocketClient client;
    private String username;

    public ChatPanel(SocketClient client, String username) {

        this.client = client;
        this.username = username;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(320, 0));
        setBackground(new Color(245, 245, 245));

        // ===== CHAT AREA =====
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("💬 Chat"));

        // ===== INPUT =====
        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        inputField.setPreferredSize(new Dimension(0, 40));

        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // ===== ACTIONS =====
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {

        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        String msg = "CHAT|" + username + "|" + text;

        // SEND TO SERVER
        if (client != null) {
            client.sendMessage(msg);
        }

        // ✅ SHOW IMMEDIATELY (NO WAIT)
        appendMessage("Me: " + text);

        inputField.setText("");
    }

    public void receive(String msg) {

        // ❗ Avoid duplicate message from server
        if (msg.startsWith(username + ":")) return;

        appendMessage(msg);
    }

    private void appendMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(msg + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
}