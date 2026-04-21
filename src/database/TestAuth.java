package database;

import model.User;

public class TestAuth {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        // Register
        User newUser = new User("john", "john@example.com", "1234");

        boolean registered = userDAO.registerUser(newUser);
        System.out.println("Register Success: " + registered);

        // Login
        User user = userDAO.loginUser("john@example.com", "1234");

        if (user != null) {
            System.out.println("Login Success: " + user.getUsername());
        } else {
            System.out.println("Login Failed!");
        }
    }
}