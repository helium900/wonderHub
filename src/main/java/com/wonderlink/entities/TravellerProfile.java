package com.wonderlink.entities;

import com.wonderlink.enums.TravelStyle;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "traveller_profiles")
public class TravellerProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 16, unique = true)
    private String phoneNumber;

    // Null means sharing is disabled for profiles created before this feature.
    private Boolean contactVisible;

    @Column(length = 120)
    private String location = "";

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal budget = new BigDecimal("15000.00");

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TravelStyle travelStyle = TravelStyle.BACKPACKING;

    @ElementCollection
    @CollectionTable(name = "profile_interests", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "interest", length = 50)
    private Set<String> interests = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "preferred_destinations", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "destination", length = 120)
    private Set<String> preferredDestinations = new LinkedHashSet<>();

    private LocalDate travelStartDate;

    private LocalDate travelEndDate;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public TravelStyle getTravelStyle() {
        return travelStyle;
    }

    public void setTravelStyle(TravelStyle travelStyle) {
        this.travelStyle = travelStyle;
    }

    public Set<String> getInterests() {
        return interests;
    }

    public void setInterests(Set<String> interests) {
        this.interests = interests;
    }

    public Set<String> getPreferredDestinations() {
        return preferredDestinations;
    }

    public void setPreferredDestinations(Set<String> preferredDestinations) {
        this.preferredDestinations = preferredDestinations;
    }

    public LocalDate getTravelStartDate() {
        return travelStartDate;
    }

    public void setTravelStartDate(LocalDate travelStartDate) {
        this.travelStartDate = travelStartDate;
    }

    public LocalDate getTravelEndDate() {
        return travelEndDate;
    }

    public void setTravelEndDate(LocalDate travelEndDate) {
        this.travelEndDate = travelEndDate;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isContactVisible() {
        return Boolean.TRUE.equals(contactVisible);
    }

    public void setContactVisible(boolean contactVisible) {
        this.contactVisible = contactVisible;
    }
}
