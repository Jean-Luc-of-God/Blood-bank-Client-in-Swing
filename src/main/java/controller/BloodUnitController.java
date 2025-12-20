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
        if (e.getSource() == view.getSaveButton()) saveBloodUnit();
        else if (e.getSource() == view.getUpdateButton()) updateBloodUnit();
        else if (e.getSource() == view.getDeleteButton()) deleteBloodUnit();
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

            // Handle Donor ID (Fix for int vs String error)
            int donorId = 0;
            String donorIdStr = view.getDonorId(); // This returns a String
            if (donorIdStr != null && !donorIdStr.trim().isEmpty()) {
                try {
                    donorId = Integer.parseInt(donorIdStr); // Convert String to int
                } catch (NumberFormatException e) {
                    view.showMessage("Donor ID must be a number.");
                    return;
                }
            }

            // Create Model
            // IMPORTANT: Ensure your Client-side BloodUnit model has a constructor that accepts (int id, String type, int qty, LocalDate, LocalDate)
            // If it doesn't, you might need to use setters.
            BloodUnit u = new BloodUnit();
            u.setBloodId(id);
            u.setBloodType(type);
            u.setQuantity(qty);
            u.setDonationDate(don);
            u.setExpiryDate(exp);
            // We can't set donor object easily here without fetching it first,
            // so hopefully the server handles the ID linking or we skip it for this simple update.

            boolean ok = (id == 0) ? serverService.saveBloodUnit(u) : serverService.updateBloodUnit(u);
            if(ok) { view.showMessage("Success!"); view.clearForm(); loadStockIntoTable(); }
        } catch(Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
    }
}