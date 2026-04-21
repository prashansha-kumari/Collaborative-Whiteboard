package database;

import model.User;

import java.sql.*;

/**
 * UserDAO handles:
 * - Registration
 * - Login validation
 */
public class UserDAO {

    private Connection conn;

    public UserDAO() {
        conn = DBConnection.getConnection();
    }

    /**
     * Register new user
     */
    public boolean registerUser(User user) {

        String query = "INSERT INTO Users (username, email, password) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword()); // Later we can hash

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("❌ Registration Failed!");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Login validation
     */
    public User loginUser(String email, String password) {

        String query = "SELECT * FROM Users WHERE email = ? AND password = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();

                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));

                return user;
            }

        } catch (SQLException e) {
            System.out.println("❌ Login Failed!");
            e.printStackTrace();
        }

        return null;
    }
}