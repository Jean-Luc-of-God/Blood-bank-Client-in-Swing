package client;

import view.LoginPage;
import javax.swing.SwingUtilities;

public class ClientApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Launch the "Smart" Login Page directly
                // It now connects to the server and handles logic internally
                LoginPage loginView = new LoginPage();
                loginView.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}