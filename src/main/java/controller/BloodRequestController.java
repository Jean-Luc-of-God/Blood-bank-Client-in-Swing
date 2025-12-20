package controller;

import model.BloodRequest;
import model.User;
import service.BloodBankService;
import view.BloodRequestPage;
import view.MainDashboard;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class BloodRequestController implements ActionListener {
    private final BloodRequestPage view;
    private BloodBankService serverService; // RMI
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
    }

    private void submit() {
        if (serverService == null) return;
        try {
            String type = view.getSelectedBloodType();
            int qty = Integer.parseInt(view.getQuantity());
            Date utilDate = view.getRequestDate();
            LocalDate date = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if(type.equals("--Select--")) { view.showMessage("Select blood type."); return; }

            // RMI Call: Stock Check
            int stock = serverService.getTotalStockForType(type);
            if(stock < qty) {
                view.showMessage("STOCK ERROR: Only " + stock + " units available.");
                return;
            }

            // RMI Call: Save
            serverService.saveRequest(new BloodRequest(type, qty, date, false));
            view.showMessage("Saved!"); view.clearForm(); loadData();
        } catch(Exception ex) { view.showMessage("Error: Check inputs. " + ex.getMessage()); }
    }

    private void fulfill() {
        if (serverService == null) return;
        int r = view.getRequestTable().getSelectedRow();
        if(r == -1) { view.showMessage("Select a request."); return; }

        int id = (int) view.getRequestTable().getValueAt(r, 0);
        String type = (String) view.getRequestTable().getValueAt(r, 1);
        int qty = (int) view.getRequestTable().getValueAt(r, 2);

        // Handle potential String or Boolean for status
        Object statusObj = view.getRequestTable().getValueAt(r, 4);
        String status = statusObj.toString();

        if("Fulfilled".equalsIgnoreCase(status) || "true".equalsIgnoreCase(status)) {
            view.showMessage("Already done."); return;
        }

        if(JOptionPane.showConfirmDialog(view, "Fulfill Request?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                // RMI Call: Double check stock
                if(serverService.getTotalStockForType(type) < qty) {
                    view.showMessage("Not enough stock.");
                    return;
                }

                // RMI Call: Deduct Stock
                serverService.deductStock(type, qty);

                // RMI Call: Mark Fulfilled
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
                // RMI Call
                if (serverService.deleteRequest((int)view.getRequestTable().getValueAt(r, 0))) {
                    view.showMessage("Deleted.");
                    loadData();
                }
            } catch(Exception ex) { view.showMessage(ex.getMessage()); }
        }
    }
}