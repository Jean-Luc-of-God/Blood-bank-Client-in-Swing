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
import java.util.Date;

public class DonorController implements ActionListener {
    private final DonorRegistrationPage view;
    private BloodBankService serverService; // The "Phone Line" to the Server
    private final User currentUser;

    // --- CONSTRUCTOR FIX ---
    // This constructor now matches what MainDashboard is trying to call: new DonorController(view, currentUser)
    public DonorController(DonorRegistrationPage view, User user) {
        this.view = view;
        this.currentUser = user;

        // --- 1. CONNECT TO SERVER (RMI) ---
        try {
            // Look for the Server on localhost port 3000
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Connection Error: Server is offline or unreachable.");
            e.printStackTrace();
        }

        // --- 2. SETUP BUTTONS ---
        view.getSaveButton().addActionListener(this);
        view.getUpdateButton().addActionListener(this);
        view.getDeleteButton().addActionListener(this);
        // ... existing button setup ...
        view.getDonateButton().addActionListener(this); // <--- ADD THIS

        // Back Button Logic
        view.getBackButton().addActionListener(e -> {
            view.dispose();
            new MainDashboard(currentUser).setVisible(true);
        });

        // Table Click Logic
        view.getDonorTable().getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) populateForm();
        });

        loadData();

        // Inside public DonorController(DonorRegistrationPage view, User user) { ...
        view.getExportButton().addActionListener(this);
    }

    private void loadData() {
        if (serverService == null) return;
        try {
            // CALL THE SERVER! Not the DAO.
            view.refreshTable(serverService.getAllDonors());
        } catch (Exception e) {
            view.showMessage("Error fetching data: " + e.getMessage());
        }
    }

    private void populateForm() {
        int row = view.getDonorTable().getSelectedRow();
        if (row != -1) {
            view.getNameField().setText(view.getDonorTable().getValueAt(row, 1).toString());
            view.getContactField().setText(view.getDonorTable().getValueAt(row, 2).toString());
            view.getBloodTypeComboBox().setSelectedItem(view.getDonorTable().getValueAt(row, 3).toString());

            // Handle Date
            // Check if the table holds LocalDate (from Server) or String
            Object dateObj = view.getDonorTable().getValueAt(row, 4);
            if (dateObj instanceof LocalDate) {
                LocalDate ld = (LocalDate) dateObj;
                Date date = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
                view.setSelectedDate(date);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (serverService == null) {
            view.showMessage("Server not connected!");
            return;
        }

        if (e.getSource() == view.getSaveButton()) save();
        else if (e.getSource() == view.getUpdateButton()) update();
        else if (e.getSource() == view.getDeleteButton()) delete();
        else if (e.getSource() == view.getDonateButton()) recordDonation();
            // Inside actionPerformed(ActionEvent e) { ...
        else if (e.getSource() == view.getExportButton()) exportToCSV();
    }

    // --- CRUD OPERATIONS (VIA RMI) ---

    // REPLACE YOUR EXISTING save() and update() METHODS WITH THESE:

    private void save() {
        String name = view.getDonorName();
        String contact = view.getDonorContact();
        String type = view.getSelectedBloodType();
        Date utilDate = view.getSelectedDate();
        LocalDate dateReg = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // --- TECHNICAL VALIDATION RULES (Client Side) ---

        // Rule 1: Empty Fields
        if (name.isEmpty() || contact.isEmpty()) {
            view.showMessage("Validation Error: All fields are required.");
            return;
        }

        // Rule 2: Name Validation (Letters and spaces only, no numbers)
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            view.showMessage("Validation Error: Name must contain only letters.");
            return;
        }

        // Rule 3: Name Length
        if (name.length() < 3) {
            view.showMessage("Validation Error: Name is too short.");
            return;
        }

        // Rule 4: Contact/Phone Validation (Must be exactly 10 digits)
        if (!contact.matches("^\\d{10}$")) {
            view.showMessage("Validation Error: Phone number must be exactly 10 digits.");
            return;
        }

        // Rule 5: Future Date Check
        if (dateReg.isAfter(LocalDate.now())) {
            view.showMessage("Validation Error: Registration date cannot be in the future.");
            return;
        }

        // --- END VALIDATIONS ---

        try {
            Donor d = new Donor(name, contact, type, dateReg);

            // Send to server (Server will handle Business Rules like duplicates)
            if (serverService.saveDonor(d)) {
                view.showMessage("Success: Donor Registered!");
                view.clearForm();
                loadData();
            } else {
                // If server returns false (e.g., duplicate found)
                view.showMessage("Failed: Donor could not be saved (Check for duplicates).");
            }
        } catch (Exception ex) {
            view.showMessage("Error: " + ex.getMessage());
        }
    }

    private void update() {
        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) { view.showMessage("Select a donor to update."); return; }

        int id = (int) view.getDonorTable().getValueAt(row, 0);
        String name = view.getDonorName();
        String contact = view.getDonorContact();
        String type = view.getSelectedBloodType();
        Date utilDate = view.getSelectedDate();
        LocalDate dateReg = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // Reuse Technical Validations for Update too
        if (!name.matches("^[a-zA-Z\\s]+$")) { view.showMessage("Invalid Name format."); return; }
        if (!contact.matches("^\\d{10}$")) { view.showMessage("Invalid Phone format."); return; }

        try {
            Donor d = new Donor(id, name, contact, type, dateReg);
            if (serverService.updateDonor(d)) {
                view.showMessage("Donor Updated Successfully!");
                view.clearForm();
                loadData();
            }
        } catch (Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
    }

    private void delete() {
        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) { view.showMessage("Select a donor."); return; }

        int id = (int) view.getDonorTable().getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(view, "Delete this donor?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                // SEND TO SERVER
                if (serverService.deleteDonor(id)) {
                    view.showMessage("Deleted!");
                    view.clearForm();
                    loadData();
                }
            } catch (Exception ex) { view.showMessage("Error: " + ex.getMessage()); }
        }
    }

    private void recordDonation() {
        // 1. Validation: Did they select a donor?
        int row = view.getDonorTable().getSelectedRow();
        if (row == -1) {
            view.showMessage("Please select a Donor from the table first.");
            return;
        }



        // 2. Extract Data from the selected row
        // We assume Column 0 is ID, Column 3 is Blood Type (Based on your populateForm logic)
        int donorId = (int) view.getDonorTable().getValueAt(row, 0);
        String bloodType = view.getDonorTable().getValueAt(row, 3).toString();

        // 3. Create the Defaults for a new Donation
        int quantity = 1; // The button says "+1", so we add 1 unit
        LocalDate today = LocalDate.now();
        LocalDate expiry = today.plusDays(42); // Standard expiry (42 days for red cells)

        // 4. Create the Transfer Object (Serializable)
        // We use the constructor: BloodUnit(bloodType, quantity, donationDate, expiryDate, donorId)
        model.BloodUnit newUnit = new model.BloodUnit(bloodType, quantity, today, expiry, donorId);

        // 5. Send to Server via RMI
        try {
            boolean success = serverService.saveBloodUnit(newUnit); // <--- Remote Call

            if (success) {
                view.showMessage("Success! Donation recorded for Donor ID: " + donorId);
                // Optional: If you have a separate stock table, you might need to refresh it
            } else {
                view.showMessage("Failed to record donation. Server returned false.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            view.showMessage("Error: " + ex.getMessage());
        }
    }


    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Specify a file to save");

        // Default file name
        fileChooser.setSelectedFile(new java.io.File("donors_report.csv"));

        int userSelection = fileChooser.showSaveDialog(view);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();

            // Ensure it ends with .csv
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                fileToSave = new java.io.File(filePath + ".csv");
            }

            try (java.io.FileWriter fw = new java.io.FileWriter(fileToSave)) {
                // 1. Write Headers
                JTable table = view.getDonorTable();
                for (int i = 0; i < table.getColumnCount(); i++) {
                    fw.write(table.getColumnName(i) + ",");
                }
                fw.write("\n");

                // 2. Write Rows
                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < table.getColumnCount(); j++) {
                        Object value = table.getValueAt(i, j);
                        // Handle commas in data (wrap in quotes if needed)
                        String valStr = (value != null) ? value.toString() : "";
                        if (valStr.contains(",")) {
                            valStr = "\"" + valStr + "\"";
                        }
                        fw.write(valStr + ",");
                    }
                    fw.write("\n");
                }

                view.showMessage("Success: Report exported to " + fileToSave.getAbsolutePath());

            } catch (Exception ex) {
                ex.printStackTrace();
                view.showMessage("Error exporting file: " + ex.getMessage());
            }
        }
    }
}