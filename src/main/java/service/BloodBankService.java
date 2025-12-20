package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
// You will need to copy your Model classes (Donor, etc.) to both projects too
import model.Donor;
import model.BloodUnit;
import model.BloodRequest;
import model.User;

public interface BloodBankService extends Remote {
    // User/Auth
    User login(String username, String password, String role) throws RemoteException;
    boolean registerUser(User user) throws RemoteException;

    // Donors
    boolean saveDonor(Donor donor) throws RemoteException;
    List<Donor> getAllDonors() throws RemoteException;
    boolean updateDonor(Donor donor) throws RemoteException;
    boolean deleteDonor(int id) throws RemoteException;

    // Stock
    boolean saveBloodUnit(BloodUnit unit) throws RemoteException;
    List<BloodUnit> getAllBloodUnits() throws RemoteException;
    boolean updateBloodUnit(BloodUnit unit) throws RemoteException;
    boolean deleteBloodUnit(int id) throws RemoteException;
    void deductStock(String bloodType, int quantity) throws RemoteException;

    // Requests
    boolean saveRequest(BloodRequest request) throws RemoteException;
    List<BloodRequest> getAllRequests() throws RemoteException;
    int getTotalStockForType(String bloodType) throws RemoteException;
    boolean markAsFulfilled(int id) throws RemoteException;
    boolean deleteRequest(int id) throws RemoteException;

    // Alerts
    void checkForNewAlerts() throws RemoteException;
    // ... add alert read methods
}