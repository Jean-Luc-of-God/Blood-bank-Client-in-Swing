package model;

import java.io.Serializable;

public class Alert implements Serializable {
    private static final long serialVersionUID = 1L;

    private int alertId;
    private String bloodId;      // Stored as String for display
    private String bloodTypeDetails;
    private String alertType;
    private String dateGenerated; // Stored as String to avoid RMI Date issues
    private String status;

    public Alert() {}

    public Alert(int alertId, String bloodId, String bloodTypeDetails, String alertType, String dateGenerated, String status) {
        this.alertId = alertId;
        this.bloodId = bloodId;
        this.bloodTypeDetails = bloodTypeDetails;
        this.alertType = alertType;
        this.dateGenerated = dateGenerated;
        this.status = status;
    }

    // Getters and Setters
    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }

    public String getBloodId() { return bloodId; }
    public void setBloodId(String bloodId) { this.bloodId = bloodId; }

    public String getBloodTypeDetails() { return bloodTypeDetails; }
    public void setBloodTypeDetails(String bloodTypeDetails) { this.bloodTypeDetails = bloodTypeDetails; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public String getDateGenerated() { return dateGenerated; }
    public void setDateGenerated(String dateGenerated) { this.dateGenerated = dateGenerated; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}