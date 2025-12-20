package controller;

import model.Alert;
import model.User;
import service.BloodBankService;
import view.AlertsPage;
import view.MainDashboard;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class AlertController implements ActionListener {
    private final AlertsPage view;
    private BloodBankService serverService;
    private final User currentUser;

    public AlertController(AlertsPage view, User user) {
        this.view = view;
        this.currentUser = user;

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Server Error: " + e.getMessage());
        }

        view.getRefreshButton().addActionListener(this);

        view.getBackButton().addActionListener(e -> {
            view.dispose();
            new MainDashboard(currentUser).setVisible(true);
        });

        scan();
    }

    @Override public void actionPerformed(ActionEvent e) {
        if(e.getSource() == view.getRefreshButton()) { scan(); view.showMessage("Scanned."); }
    }

    private void scan() {
        if (serverService == null) return;
        try {
            // RMI Call: Check for alerts
            serverService.checkForNewAlerts();

            // RMI Call: Get all alerts
            // Ensure this method exists in your Interface!
            // List<Alert> alerts = serverService.getAllAlerts();
            // view.refreshTable(alerts);
        }
        catch (Exception e) { view.showMessage(e.getMessage()); }
    }
}