package database;

import model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Handles message DB operations
 */
public class MessageDAO {

    private Connection conn;

    public MessageDAO() {
        conn = DBConnection.getConnection();
    }

    /**
     * Save message to DB
     */
    public void saveMessage(Message msg) {

        String query = "INSERT INTO Messages (session_id, user_id, message) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, msg.getSessionId());
            ps.setInt(2, msg.getUserId());
            ps.setString(3, msg.getMessage());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("❌ Failed to save message");
            e.printStackTrace();
        }
    }
}