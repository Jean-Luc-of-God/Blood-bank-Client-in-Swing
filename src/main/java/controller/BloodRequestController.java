package controller;

import model.BloodRequest;
import model.User;
import service.BloodBankService;
import view.BloodRequestPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.MessageFormat;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class BloodRequestController implements ActionListener {
    private final BloodRequestPage view;
    private BloodBankService serverService;
    private final User currentUser;

    public BloodRequestController(BloodRequestPage view, User user) {
        this.view = view;
        this.currentUser = user;

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 3000);
            serverService = (BloodBankService) registry.lookup("BloodBankService");
        } catch (Exception e) {
            view.showMessage("Connection Error: " + e.getMessage());
        }

        view.getSubmitButton().addActionListener(this);
        view.getFulfillButton().addActionListener(this);
        view.getDeleteButton().addActionListener(this);
        view.getExportButton().addActionListener(this);
        view.getPrintButton().addActionListener(this);

        view.getBackButton().addActionListener(e -> {
            view.dispose();
            new MainDashboard(currentUser).setVisible(true);
        });

        loadData();
    }

    private void loadData() {
        if (serverService == null) return;
        try { view.refreshTable(serverService.getAllRequests()); }
        catch (Exception e) { view.showMessage("Error: " + e.getMessage()); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.getSubmitButton()) submit();
        else if (e.getSource() == view.getFulfillButton()) fulfill();
        else if (e.getSource() == view.getDeleteButton()) delete();
        else if (e.getSource() == view.getExportButton()) exportToCSV();
        else if (e.getSource() == view.getPrintButton()) printData();
    }

    private void submit() {
        if (serverService == null) return;
        try {
            String type = view.getSelectedBloodType();
            int qty = Integer.parseInt(view.getQuantity());
            Date utilDate = view.getRequestDate();
            LocalDate date = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if(type.equals("--Select--")) { view.showMessage("Select blood type."); return; }

            int stock = serverService.getTotalStockForType(type);
            if(stock < qty) {
                view.showMessage("STOCK ERROR: Only " + stock + " units available.");
                return;
            }

            boolean saved = serverService.saveRequest(new BloodRequest(type, qty, date, false));

            if (saved) {
                // Email Notification Block
                try {
                    String subject = "Blood Request Confirmation: " + type;
                    String body = "From: JEAN LUC'S BLOOD BANK SYSTEM\n\n"+"Dear " + currentUser.getUsername() + ",\n\n" +
                            "Your request for " + qty + " units of " + type + " has been logged.\n" +
                            "Status: PENDING FULFILLMENT\n" +"Thank you for trusting me.\n"+
                            "System Auto-Message";

                    String recipient = currentUser.getEmail();
                    if(recipient != null && recipient.contains("@")) {
                        serverService.sendNotification(recipient, subject, body);
                    }
                } catch (Exception ex) {
                    System.out.println("Email failed: " + ex.getMessage());
                }

                view.showMessage("Success! Request Saved.");
                view.clearForm();
                loadData();
            } else {
                view.showMessage("Error: Database rejected the request.");
            }
        } catch(Exception ex) { view.showMessage("Error: Check inputs. " + ex.getMessage()); }
    }

    private void fulfill() {
        if (serverService == null) return;
        int r = view.getRequestTable().getSelectedRow();
        if(r == -1) { view.showMessage("Select a request."); return; }
        int id = (int) view.getRequestTable().getValueAt(r, 0);
        String type = (String) view.getRequestTable().getValueAt(r, 1);
        int qty = (int) view.getRequestTable().getValueAt(r, 2);
        String status = view.getRequestTable().getValueAt(r, 4).toString();

        if("Fulfilled".equalsIgnoreCase(status)) { view.showMessage("Already done."); return; }

        if(JOptionPane.showConfirmDialog(view, "Fulfill Request?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                if(serverService.getTotalStockForType(type) < qty) { view.showMessage("Not enough stock."); return; }
                serverService.deductStock(type, qty);
                serverService.markAsFulfilled(id);
                view.showMessage("Fulfilled!"); loadData();
            } catch(Exception ex) { view.showMessage(ex.getMessage()); }
        }
    }

    private void delete() {
        if (serverService == null) return;
        int r = view.getRequestTable().getSelectedRow();
        if(r != -1) {
            try {
                if (serverService.deleteRequest((int)view.getRequestTable().getValueAt(r, 0))) { view.showMessage("Deleted."); loadData(); }
            } catch(Exception ex) { view.showMessage(ex.getMessage()); }
        }
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("requests_report.csv"));
        if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter fw = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                JTable table = view.getRequestTable();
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
            MessageFormat header = new MessageFormat("Blood Requests Report");
            MessageFormat footer = new MessageFormat("Page - {0}");
            boolean complete = view.getRequestTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (complete) view.showMessage("Printing Complete.");
        } catch (java.awt.print.PrinterException pe) {
            view.showMessage("Printer Error: " + pe.getMessage());
        }
    }
}