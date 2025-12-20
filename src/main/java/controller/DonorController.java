package controller;

import model.Donor;
import model.User;
import service.BloodBankService;
import view.DonorRegistrationPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;

public class DonorController implements ActionListener {
    private final DonorRegistrationPage view;
    private BloodBankService serverService; // RMI Interface
    private final User currentUser;

    public DonorController(DonorRegistrationPage view, User user) {
        this.view = view;
        this.currentUser = user;

        // --- CONNECT TO SERVER ---
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Connection Error: " + e.getMessage());
            e.printStackTrace();
        }

        view.getSaveButton().addActionListener(this);
        // ... add other listeners ...

        loadData();
    }

    private void loadData() {
        try {
            // Call SERVER method instead of local DAO
            view.refreshTable(serverService.getAllDonors());
        } catch (Exception e) {
            view.showMessage("Error fetching data: " + e.getMessage());
        }
    }

    // ... Implement save, update, delete using 'serverService.saveDonor()', etc. ...
}