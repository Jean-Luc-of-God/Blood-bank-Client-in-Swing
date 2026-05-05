package controller;

import model.Donor;
import model.BloodUnit;
import model.User;
import service.BloodBankService;
import view.DonorRegistrationPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class DonorController implements ActionListener {
    private final DonorRegistrationPage view;
    private BloodBankService serverService;
    private final User currentUser;

    public DonorController(DonorRegistrationPage view, User user) {
        this.view = view;
        this.currentUser = user;

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Connection Error: Server is offline or unreachable.");
        }

        // --- SECURITY: ROLE-BASED ACCESS CONTROL (RBAC) ---
        // Requirement: Nurses can ADD, but cannot EDIT, DELETE, EXPORT or PRINT.
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) {
            // 1. Lock Edit
            view.getUpdateButton().setEnabled(false);
            view.getUpdateButton().setToolTipText("Restricted: Admins Only");

            // 2. Lock Delete
            view.getDeleteButton().setEnabled(false);
            view.getDeleteButton().setToolTipText("Restricted: Admins Only");

            // 3. Lock Export
            view.getExportButton().setEnabled(false);
            view.getExportButton().setToolTipText("Restricted: PII Data Protection");

            // 4. Lock Print (NEW FIX)
            view.getPrintButton().setEnabled(false);
            view.getPrintButton().setToolTipText("Restricted: PII Data Protection");
        }

        // Listeners
        view.getSaveButton().addActionListener(this);
        view.getUpdateButton().addActionListener(this);
        view.getDeleteButton().addActionListener(this);
        view.getDonateButton().addActionListener(this);
        view.getExportButton().addActionListener(this);
        view.getPrintButton().addActionListener(this);

        view.getBackButton().addActionListener(e -> {
            view.dispose();
            new MainDashboard(currentUser).setVisible(true);
        });

        view.getDonorTable().getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) populateForm();
        });

        loadData();
    }

    private void loadData() {
        if (serverService == null) return;
        try { view.refreshTable(serverService.getAllDonors()); }
        catch (Exception e) { view.showMessage("Error: " + e.getMessage()); }
    }

    private void populateForm() {
        int row = view.getDonorTable().getSelectedRow();
        if (row != -1) {
            view.getNameField().setText(view.getDonorTable().getValueAt(row, 1).toString());
            view.getContactField().setText(view.getDonorTable().getValueAt(row, 2).toString());
            view.getBloodTypeComboBox().setSelectedItem(view.getDonorTable().getValueAt(row, 3).toString());

            Object dateObj = view.getDonorTable().getValueAt(row, 4);
            if (dateObj instanceof LocalDate) {
                LocalDate ld = (LocalDate) dateObj;
                view.setSelectedDate(Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (serverService == null) return;
        if (e.getSource() == view.getSaveButton()) save();
        else if (e.getSource() == view.getUpdateButton()) update();
        else if (e.getSource() == view.getDeleteButton()) delete();
        else if (e.getSource() == view.getDonateButton()) recordDonation();
        else if (e.getSource() == view.getExportButton()) exportToCSV();
        else if (e.getSource() == view.getPrintButton()) printData();
    }

    // --- CRUD ACTIONS ---

    private void save() {
        String name = view.getDonorName();
        String contact = view.getDonorContact();
        String type = view.getSelectedBloodType();
        LocalDate dateReg = view.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (name.isEmpty() || contact.isEmpty()) { view.showMessage("All fields are required."); return; }
        if (!contact.matches("^\\d{10}$")) { view.showMessage("Phone must be 10 digits."); return; }

        try {
            Donor d = new Donor(name, contact, type, dateReg);
            if (serverService.saveDonor(d)) {
                view.showMessage("Success: Donor Registered!");
                view.clearForm();
                loadData();
            } else {
                view.showMessage("Failed: Duplicate phone number found.");
            }
        } catch (Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
    }

    private void update() {
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) return;

        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) { view.showMessage("Select a donor to update."); return; }
        int id = (int) view.getDonorTable().getValueAt(row, 0);

        try {
            Donor d = new Donor(id, view.getDonorName(), view.getDonorContact(), view.getSelectedBloodType(),
                    view.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
            if (serverService.updateDonor(d)) { view.showMessage("Updated!"); loadData(); }
        } catch(Exception ex) { view.showMessage(ex.getMessage()); }
    }

    private void delete() {
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) return;

        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) { view.showMessage("Select a donor."); return; }
        int id = (int) view.getDonorTable().getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(view, "Delete this donor?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                if (serverService.deleteDonor(id)) { view.showMessage("Deleted!"); loadData(); }
            } catch (Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
        }
    }

    private void recordDonation() {
        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) {
            view.showMessage("Please select a Donor from the table first.");
            return;
        }

        try {
            int donorId = (int) view.getDonorTable().getValueAt(row, 0);
            String bloodType = view.getDonorTable().getValueAt(row, 3).toString();

            Donor donorRef = new Donor();
            donorRef.setDonorId(donorId);

            BloodUnit newUnit = new BloodUnit();
            newUnit.setBloodType(bloodType);
            newUnit.setQuantity(1);
            newUnit.setDonationDate(LocalDate.now());
            newUnit.setExpiryDate(LocalDate.now().plusDays(42));
            newUnit.setDonor(donorRef);

            if (serverService.saveBloodUnit(newUnit)) {
                view.showMessage("Success! Donation recorded.");
            } else {
                view.showMessage("Failed! Server rejected donation (Check 56-day rule).");
            }
        } catch (Exception ex) {
            view.showMessage("Error: " + ex.getMessage());
        }
    }

    private void exportToCSV() {
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) {
            view.showMessage("Security Alert: You do not have permission to export this data.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("donors_report.csv"));
        if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter fw = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                JTable table = view.getDonorTable();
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
        if ("Nurse".equalsIgnoreCase(currentUser.getRole())) {
            view.showMessage("Security Alert: Printing restricted for Privacy.");
            return;
        }

        try {
            MessageFormat header = new MessageFormat("Registered Donors Report");
            MessageFormat footer = new MessageFormat("Page - {0}");
            boolean complete = view.getDonorTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (complete) view.showMessage("Printing Complete!");
        } catch (PrinterException pe) {
            view.showMessage("Printer Error: " + pe.getMessage());
        }
    }
}