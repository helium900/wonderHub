package com.wonderlink.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User extends AuditedEntity {

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(nullable = false)
    private String password;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private TravellerProfile profile;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<TripMember> memberships = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public TravellerProfile getProfile() {
        return profile;
    }

    public void setProfile(TravellerProfile profile) {
        this.profile = profile;
    }

    public List<TripMember> getMemberships() {
        return memberships;
    }

    public void setMemberships(List<TripMember> memberships) {
        this.memberships = memberships;
    }
}
