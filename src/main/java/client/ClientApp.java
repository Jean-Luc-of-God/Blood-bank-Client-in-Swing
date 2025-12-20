package client;

import controller.LoginController;
import view.LoginPage;
import javax.swing.SwingUtilities;

public class ClientApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Launch Login Page
                LoginPage loginView = new LoginPage();
                new LoginController(loginView); // Controller connects to Server inside constructor
                loginView.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}