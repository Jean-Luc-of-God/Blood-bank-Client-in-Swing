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
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Cannot connect to Server: " + e.getMessage());
        }
        this.view.getActionButton().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (serverService == null) { view.showMessage("Server offline!"); return; }
        String user = view.getUsername();
        String pass = view.getPassword();
        String role = view.getSelectedRole();

        if (user.isEmpty() || pass.isEmpty()) { view.showMessage("Fill all fields."); return; }

        try {
            if (view.isLoginMode()) {
                User validUser = serverService.login(user, pass, role);
                if (validUser != null) {
                    view.dispose();
                    new MainDashboard(validUser).setVisible(true);
                } else {
                    view.showMessage("Invalid Credentials!");
                }
            } else {
                // FIXED: Passing '0' as ID for new user registration
                User newUser = new User(0, user, pass, role);

                if (serverService.registerUser(newUser)) {
                    view.showMessage("Account Created! Login now.");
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