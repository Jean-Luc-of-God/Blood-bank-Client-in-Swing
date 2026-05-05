package model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campaigns")
public class Campaign implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int campaignId;

    private String name;      // e.g., "Kigali City Market Drive"
    private String location;
    private LocalDate date;

    // --- MANY-TO-MANY RELATIONSHIP ---
    // A Campaign has many Donors
    @ManyToMany(fetch = FetchType.EAGER) // EAGER helps RMI send data easily
    @JoinTable(
            name = "campaign_donors", // The "Middle Table" in DB
            joinColumns = @JoinColumn(name = "campaign_id"),
            inverseJoinColumns = @JoinColumn(name = "donor_id")
    )
    private List<Donor> donors = new ArrayList<>();

    public Campaign() {}

    public Campaign(String name, String location, LocalDate date) {
        this.name = name;
        this.location = location;
        this.date = date;
    }

    // Getters and Setters
    public int getCampaignId() { return campaignId; }
    public void setCampaignId(int campaignId) { this.campaignId = campaignId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public List<Donor> getDonors() { return donors; }
    public void setDonors(List<Donor> donors) { this.donors = donors; }
}