package com.wonderlink.entities;

import com.wonderlink.enums.TripMemberRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "trip_members", uniqueConstraints = {@UniqueConstraint(name = "uk_trip_member", columnNames = {"user_id", "trip_id"})})
public class TripMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime joiningDate;

    @Enumerated(EnumType.STRING)
    private TripMemberRole role;

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDateTime joiningDate) {
        this.joiningDate = joiningDate;
    }

    public TripMemberRole getRole() {
        if (role != null) {
            return role;
        }
        // Existing memberships use the original trip owner until a role is stored.
        return trip.getCreator().getId().equals(user.getId()) ? TripMemberRole.ORGANIZER : TripMemberRole.MEMBER;
    }

    public void setRole(TripMemberRole role) {
        this.role = Objects.requireNonNull(role);
    }
}
