package service;

import model.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BloodBankService extends Remote {

    // --- THIS WAS MISSING ---
    void sendNotification(String toEmail, String subject, String message) throws RemoteException;
    // ------------------------

    // Auth & OTP
    User login(String username, String password, String role) throws RemoteException;
    boolean registerUser(User user) throws RemoteException;
    void sendOTP(String username, String otp) throws RemoteException;
    boolean verifyOTP(String username, String otp) throws RemoteException;

    // Donors
    boolean saveDonor(Donor donor) throws RemoteException;
    List<Donor> getAllDonors() throws RemoteException;
    boolean updateDonor(Donor donor) throws RemoteException;
    boolean deleteDonor(int id) throws RemoteException;

    // Campaigns (M:N)
    boolean saveCampaign(Campaign c) throws RemoteException;
    boolean addDonorToCampaign(int donorId, int campaignId) throws RemoteException;
    List<Campaign> getAllCampaigns() throws RemoteException;

    // Stock
    boolean saveBloodUnit(BloodUnit unit) throws RemoteException;
    List<BloodUnit> getAllBloodUnits() throws RemoteException;
    boolean updateBloodUnit(BloodUnit unit) throws RemoteException;
    boolean deleteBloodUnit(int id) throws RemoteException;
    void deductStock(String bloodType, int quantity) throws RemoteException;
    int getTotalStockForType(String bloodType) throws RemoteException;

    // Requests
    boolean saveRequest(BloodRequest request) throws RemoteException;
    List<BloodRequest> getAllRequests() throws RemoteException;
    boolean markAsFulfilled(int id) throws RemoteException;
    boolean deleteRequest(int id) throws RemoteException;

    // Alerts
    List<model.Alert> getAllAlerts() throws RemoteException;
    void checkForNewAlerts() throws RemoteException;
}