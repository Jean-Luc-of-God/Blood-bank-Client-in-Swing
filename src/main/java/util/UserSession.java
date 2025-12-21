package util;

import model.User;

/**
 * Requirement #9: Session Management.
 * This class stores the logged-in user's data globally.
 */
public class UserSession {
    private static User currentUser;

    // Saves the user after successful login
    public static void setInstance(User user) {
        currentUser = user;
    }

    // Retrieves the user for other frames (like Dashboard)
    public static User getInstance() {
        return currentUser;
    }

    // Clears the session on logout
    public static void clean() {
        currentUser = null;
    }
}