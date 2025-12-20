package controller;

import model.User;
import service.BloodBankService;
import view.LoginPage;
import view.MainDashboard;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class LoginController implements ActionListener {

    private final LoginPage view;
    private BloodBankService serverService;

    public LoginController(LoginPage view) {
        this.view = view;

        // --- CONNECT TO SERVER ---
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Cannot connect to Server: " + e.getMessage());
            e.printStackTrace();
        }

        this.view.getActionButton().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (serverService == null) {
            view.showMessage("Server not connected!");
            return;
        }

        String user = view.getUsername();
        String pass = view.getPassword();
        String role = view.getSelectedRole();

        if (user.isEmpty() || pass.isEmpty()) {
            view.showMessage("Please fill all fields.");
            return;
        }

        try {
            if (view.isLoginMode()) {
                // RMI Call: Login
                User validUser = serverService.login(user, pass, role);
                if (validUser != null) {
                    view.dispose();
                    new MainDashboard(validUser).setVisible(true);
                } else {
                    view.showMessage("Invalid Credentials!");
                }
            } else {
                // RMI Call: Register
                User newUser = new User(user, pass, role);
                if (serverService.registerUser(newUser)) {
                    view.showMessage("Account Created! Please Login.");
                    view.clearFields();
                } else {
                    view.showMessage("Registration Failed.");
                }
            }
        } catch (Exception ex) {
            view.showMessage("Error: " + ex.getMessage());
        }
    }
}