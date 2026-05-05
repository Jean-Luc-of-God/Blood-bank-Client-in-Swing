package model;

import java.io.Serializable;
import java.time.LocalDate;

public class BloodUnit implements Serializable {
    private static final long serialVersionUID = 1L;

    private int bloodId;
    private String bloodType;
    private int quantity;
    private LocalDate donationDate;
    private LocalDate expiryDate;

    // The missing piece causing your error
    private Donor donor;

    public BloodUnit() {}

    // Constructor used for Donations
    public BloodUnit(String bloodType, int quantity, LocalDate donationDate, LocalDate expiryDate, Donor donor) {
        this.bloodType = bloodType;
        this.quantity = quantity;
        this.donationDate = donationDate;
        this.expiryDate = expiryDate;
        this.donor = donor;
    }

    // Getters and Setters
    public int getBloodId() { return bloodId; }
    public void setBloodId(int bloodId) { this.bloodId = bloodId; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public Donor getDonor() { return donor; }

    // THIS IS THE METHOD YOU WERE MISSING
    public void setDonor(Donor donor) { this.donor = donor; }

    // Helper for table display
    public int getDonorId() { return (donor != null) ? donor.getDonorId() : 0; }
}