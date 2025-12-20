package controller;

import model.BloodUnit;
import model.User;
import service.BloodBankService;
import view.BloodStockPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class BloodUnitController implements ActionListener {

    private final BloodStockPage view;
    private BloodBankService serverService; // RMI Connection
    private final User currentUser;

    public BloodUnitController(BloodStockPage view, User user) {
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

        this.view.getSaveButton().addActionListener(this);
        this.view.getUpdateButton().addActionListener(this);
        this.view.getDeleteButton().addActionListener(this);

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
        if (e.getSource() == view.getSaveButton()) {
            saveBloodUnit();
        } else if (e.getSource() == view.getUpdateButton()) {
            updateBloodUnit();
        } else if (e.getSource() == view.getDeleteButton()) {
            deleteBloodUnit();
        }
    }

    private void loadStockIntoTable() {
        try {
            // RMI Call
            view.refreshTable(serverService.getAllBloodUnits());
        } catch (Exception e) {
            view.showMessage("Error loading stock: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = view.getStockTable().getSelectedRow();
        if (row != -1) {
            view.getBloodTypeComboBox().setSelectedItem(view.getStockTable().getValueAt(row, 1));
            view.getQuantityField().setText(view.getStockTable().getValueAt(row, 2).toString());

            LocalDate don = (LocalDate) view.getStockTable().getValueAt(row, 3);
            LocalDate exp = (LocalDate) view.getStockTable().getValueAt(row, 4);
            view.setDonationDate(Date.from(don.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            view.setExpiryDate(Date.from(exp.atStartOfDay(ZoneId.systemDefault()).toInstant()));

            Object did = view.getStockTable().getValueAt(row, 5);
            view.getDonorIdField().setText((did != null && (int)did != 0) ? did.toString() : "");
        }
    }

    private void saveBloodUnit() { process(0); }

    private void updateBloodUnit() {
        int r = view.getStockTable().getSelectedRow();
        if (r == -1) { view.showMessage("Select row."); return; }
        process((int)view.getStockTable().getValueAt(r, 0));
    }

    private void deleteBloodUnit() {
        int r = view.getStockTable().getSelectedRow();
        if (r == -1) { view.showMessage("Select row."); return; }
        if(JOptionPane.showConfirmDialog(view, "Delete?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                // RMI Call
                if(serverService.deleteBloodUnit((int)view.getStockTable().getValueAt(r, 0))) {
                    view.showMessage("Deleted");
                    view.clearForm();
                    loadStockIntoTable();
                }
            } catch(Exception ex) { view.showMessage(ex.getMessage()); }
        }
    }

    private void process(int id) {
        try {
            String type = view.getSelectedBloodType();
            int qty = Integer.parseInt(view.getQuantity());
            LocalDate don = view.getDonationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate exp = view.getExpiryDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (exp.isBefore(don)) { view.showMessage("Expiry cannot be before Donation."); return; }
            int did = view.getDonorId().isEmpty() ? 0 : Integer.parseInt(view.getDonorId());

            BloodUnit u = new BloodUnit(id > 0 ? id : 0, type, qty, don, exp);
            // Note: linking to actual Donor object is trickier in distributed systems without full object graph transfer
            // For now, we might skip setting the Donor object reference or handle it if needed

            // RMI Call
            boolean ok = (id == 0) ? serverService.saveBloodUnit(u) : serverService.updateBloodUnit(u);

            if(ok) { view.showMessage("Success!"); view.clearForm(); loadStockIntoTable(); }
        } catch(Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
    }
}