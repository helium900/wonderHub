package com.wonderlink.repositories;

import com.wonderlink.entities.TripMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {
    boolean existsByTripIdAndUserId(Long tripId, Long userId);
    long countByTripId(Long tripId);
    @EntityGraph(attributePaths = {"user", "trip.creator"})
    List<TripMember> findByTripIdOrderByIdAsc(Long tripId);
    @EntityGraph(attributePaths = {"user", "trip.creator"})
    Optional<TripMember> findByTripIdAndUserId(Long tripId, Long userId);
    void deleteByTripIdAndUserId(Long tripId, Long userId);
}
