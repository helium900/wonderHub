package com.wonderlink.repositories;

import com.wonderlink.entities.TravellerProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.Set;

public interface TravellerProfileRepository extends JpaRepository<TravellerProfile, Long> {
    @EntityGraph(attributePaths = {"user", "interests", "preferredDestinations"})
    Optional<TravellerProfile> findByUserId(Long userId);
    boolean existsByPhoneNumberAndUserIdNot(String phoneNumber, Long userId);

    // Fetch IDs for the trip page without exposing phone numbers.
    @Query("""
        select m.user.id from TripMember m, TravellerProfile p
        where m.trip.id = :tripId and p.user.id = m.user.id
        and p.contactVisible = true and p.phoneNumber is not null
        """)
    Set<Long> findContactSharingMemberIds(@Param("tripId") Long tripId);
}
