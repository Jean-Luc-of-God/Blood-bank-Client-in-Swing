package controller;

import messaging.OTPReceiver;
import model.User;
import service.BloodBankService;
import view.LoginPage;
import view.MainDashboard;

import javax.swing.*;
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
            Registry registry = LocateRegistry.getRegistry("localhost",3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Cannot connect to server: "+e.getMessage());
        }

        this.view.getActionButton().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (serverService == null) { view.showMessage("Server offline!"); return; }

        String user = view.getUsername().trim();
        String pass = view.getPassword().trim();
        String role = view.getSelectedRole();

        if (user.isEmpty() || pass.isEmpty()) { view.showMessage("Fill all fields."); return; }

        try {
            if (view.isLoginMode()) {
                User loggedUser = serverService.login(user,pass,role);

                if (loggedUser == null) {
                    view.showMessage("Invalid Username or Password.");
                    return;
                }

                // OTP Fetch
                OTPReceiver receiver = new OTPReceiver();
                String sentOtp = receiver.fetchOTP(user);

                if (sentOtp == null) {
                    view.showMessage("OTP not found. Try again.");
                    return;
                }

                String enteredOtp = JOptionPane.showInputDialog(view,
                        "Enter the OTP sent to your system:",
                        "OTP Verification",
                        JOptionPane.WARNING_MESSAGE);

                if (enteredOtp == null || !enteredOtp.trim().equals(sentOtp.trim())) {
                    view.showMessage("Invalid OTP. Access Denied.");
                    return;
                }

                // SUCCESS
                view.showMessage("Login Successful! Welcome "+loggedUser.getUsername());
                MainDashboard dashboard = new MainDashboard(loggedUser);
                dashboard.setVisible(true);
                view.dispose();

            } else {
                // Registration logic
                User newUser = new User(0,user,pass,role);
                if (serverService.registerUser(newUser)) {
                    view.showMessage("Account Created! Login now.");
                    view.clearFields();
                } else {
                    view.showMessage("Registration Failed.");
                }
            }
        } catch (Exception ex) {
            view.showMessage("Error: "+ex.getMessage());
        }
    }
}
