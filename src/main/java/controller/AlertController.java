package controller;

import model.Alert;
import model.BloodUnit;
import model.User;
import service.BloodBankService;
import view.AlertsPage;
import view.BloodStockPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException; // Import
import java.text.MessageFormat;         // Import
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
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
        view.getDeleteButton().addActionListener(this);
        view.getExportButton().addActionListener(this);
        view.getPrintButton().addActionListener(this); // Print Listener

        // --- SECURITY CHECK ---
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) {
            view.enableNurseMode();
        }

        view.getBackButton().addActionListener(e -> {
            view.dispose();
            new MainDashboard(currentUser).setVisible(true);
        });

        scan();
    }

    @Override public void actionPerformed(ActionEvent e) {
        if(e.getSource() == view.getRefreshButton()) { scan(); }
        else if (e.getSource() == view.getDeleteButton()) { view.showMessage("Feature: Admin can discard expired units here."); }
        else if (e.getSource() == view.getExportButton()) { exportToCSV(); }
        else if (e.getSource() == view.getPrintButton()) { printData(); } // Print Action
    }

    private void scan() {
        if (serverService == null) return;
        try {
            List<Alert> alerts = serverService.getAllAlerts();
            view.refreshTable(alerts);
            if (alerts.isEmpty()) {
                view.showMessage("No expired blood units found. Stock is healthy!");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            view.showMessage("Error fetching alerts: " + e.getMessage());
        }
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("alerts_report.csv"));
        if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter fw = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                JTable table = view.getAlertsTable();
                for (int i = 0; i < table.getColumnCount(); i++) fw.write(table.getColumnName(i) + ",");
                fw.write("\n");
                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < table.getColumnCount(); j++) fw.write(table.getValueAt(i, j) + ",");
                    fw.write("\n");
                }
                view.showMessage("Export Successful!");
            } catch (Exception ex) { view.showMessage("Export Failed: " + ex.getMessage()); }
        }
    }

    private void printData() {
        try {
            MessageFormat header = new MessageFormat("Expiry Alerts Report");
            MessageFormat footer = new MessageFormat("Page - {0}");
            boolean complete = view.getAlertsTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (complete) view.showMessage("Printing Complete.");
        } catch (PrinterException pe) {
            view.showMessage("Printer Error: " + pe.getMessage());
        }
    }

    public static class BloodUnitController implements ActionListener {

        private final BloodStockPage view;
        private BloodBankService serverService;
        private final User currentUser;

        public BloodUnitController(BloodStockPage view, User user) {
            this.view = view;
            this.currentUser = user;

            try {
                Registry registry = LocateRegistry.getRegistry("localhost", 3000);
                serverService = (BloodBankService) registry.lookup("BloodBankService");
            } catch (Exception e) {
                view.showMessage("Connection Error: " + e.getMessage());
            }

            // Listener setup
            this.view.getUpdateButton().addActionListener(this);
            this.view.getDeleteButton().addActionListener(this);
            this.view.getExportButton().addActionListener(this);
            this.view.getPrintButton().addActionListener(this);

            // --- SECURITY CHECK (READ-ONLY FOR NURSES) ---
            if ("Nurse".equalsIgnoreCase(currentUser.getRole())) {
                // Lock Modification Buttons
                view.getUpdateButton().setEnabled(false);
                view.getUpdateButton().setToolTipText("Admin Access Only");

                view.getDeleteButton().setEnabled(false);
                view.getDeleteButton().setToolTipText("Admin Access Only");

                // Lock Export
                view.getExportButton().setEnabled(false);
                view.getExportButton().setToolTipText("Security Restriction: Admin Access Only");

                // Lock Print
                view.getPrintButton().setEnabled(false);
                view.getPrintButton().setToolTipText("Security Restriction: Admin Access Only");
            }

            this.view.getBackButton().addActionListener(e -> {
                view.dispose();
                new MainDashboard(currentUser).setVisible(true);
            });

            this.view.getStockTable().getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) populateFormFromSelection();
            });

            loadStockIntoTable();
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == view.getUpdateButton()) updateBloodUnit();
            else if (e.getSource() == view.getDeleteButton()) deleteBloodUnit();
            else if (e.getSource() == view.getExportButton()) exportToCSV();
            else if (e.getSource() == view.getPrintButton()) printData();
        }

        private void loadStockIntoTable() {
            if (serverService == null) return;
            try { view.refreshTable(serverService.getAllBloodUnits()); }
            catch (Exception e) { view.showMessage("Error: " + e.getMessage()); }
        }

        private void populateFormFromSelection() {
            int row = view.getStockTable().getSelectedRow();
            if (row != -1) {
                view.getBloodTypeComboBox().setSelectedItem(view.getStockTable().getValueAt(row, 1));
                view.getQuantityField().setText(view.getStockTable().getValueAt(row, 2).toString());

                Object donObj = view.getStockTable().getValueAt(row, 3);
                Object expObj = view.getStockTable().getValueAt(row, 4);

                if (donObj instanceof LocalDate) view.setDonationDate(Date.from(((LocalDate)donObj).atStartOfDay(ZoneId.systemDefault()).toInstant()));
                if (expObj instanceof LocalDate) view.setExpiryDate(Date.from(((LocalDate)expObj).atStartOfDay(ZoneId.systemDefault()).toInstant()));

                Object did = view.getStockTable().getValueAt(row, 5);
                view.getDonorIdField().setText((did != null && (int)did != 0) ? did.toString() : "");
            }
        }

        private void updateBloodUnit() {
            if ("Nurse".equalsIgnoreCase(currentUser.getRole())) return;

            int r = view.getStockTable().getSelectedRow();
            if (r == -1) { view.showMessage("Select row."); return; }
            // We pass the ID to process, which handles the update
            process((int)view.getStockTable().getValueAt(r, 0));
        }

        private void deleteBloodUnit() {
            if ("Nurse".equalsIgnoreCase(currentUser.getRole())) return;

            int r = view.getStockTable().getSelectedRow();
            if (r == -1) { view.showMessage("Select row."); return; }
            if(JOptionPane.showConfirmDialog(view, "Delete?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { if(serverService.deleteBloodUnit((int)view.getStockTable().getValueAt(r, 0))) { view.showMessage("Deleted"); view.clearForm(); loadStockIntoTable(); } }
                catch(Exception ex) { view.showMessage(ex.getMessage()); }
            }
        }

        private void process(int id) {
            if (serverService == null) return;
            try {
                String type = view.getSelectedBloodType();
                int qty = Integer.parseInt(view.getQuantity());
                LocalDate don = view.getDonationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate exp = view.getExpiryDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (exp.isBefore(don)) { view.showMessage("Invalid dates."); return; }
                int donorId = 0;
                String donorIdStr = view.getDonorId();
                if (donorIdStr != null && !donorIdStr.trim().isEmpty()) {
                    try { donorId = Integer.parseInt(donorIdStr); } catch (NumberFormatException e) { view.showMessage("Donor ID must be a number."); return; }
                }
                BloodUnit u = new BloodUnit();
                u.setBloodId(id); u.setBloodType(type); u.setQuantity(qty); u.setDonationDate(don); u.setExpiryDate(exp);

                if (serverService.updateBloodUnit(u)) {
                    view.showMessage("Record Updated!");
                    view.clearForm();
                    loadStockIntoTable();
                }
            } catch(Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
        }

        private void exportToCSV() {
            if ("Nurse".equalsIgnoreCase(currentUser.getRole())) { view.showMessage("Access Denied."); return; }
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File("stock_report.csv"));
            if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
                try (java.io.FileWriter fw = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                    JTable table = view.getStockTable();
                    for (int i = 0; i < table.getColumnCount(); i++) fw.write(table.getColumnName(i) + ",");
                    fw.write("\n");
                    for (int i = 0; i < table.getRowCount(); i++) {
                        for (int j = 0; j < table.getColumnCount(); j++) fw.write(table.getValueAt(i, j) + ",");
                        fw.write("\n");
                    }
                    view.showMessage("Export Successful!");
                } catch (Exception ex) { view.showMessage("Export Failed: " + ex.getMessage()); }
            }
        }

        private void printData() {
            if ("Nurse".equalsIgnoreCase(currentUser.getRole())) { view.showMessage("Access Denied."); return; }
            try {
                MessageFormat header = new MessageFormat("Blood Stock Inventory");
                MessageFormat footer = new MessageFormat("Page - {0}");
                boolean complete = view.getStockTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
                if (complete) view.showMessage("Printing Complete.");
            } catch (PrinterException pe) {
                view.showMessage("Printer Error: " + pe.getMessage());
            }
        }
    }
}