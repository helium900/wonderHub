package com.wonderlink.repositories;

import com.wonderlink.entities.Trip;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    @Override
    @EntityGraph(attributePaths = {"creator", "interests"})
    Optional<Trip> findById(Long id);

    // The service holds this lock through the capacity check or itinerary update.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Trip t where t.id = :id")
    Optional<Trip> findLockedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"creator", "interests"})
    @Query("""
        select t from Trip t where t.status = com.wonderlink.enums.TripStatus.OPEN
        and t.endDate >= :today
        and (:destination is null or lower(t.destination) like lower(concat('%', :destination, '%')))
        order by t.startDate, t.id
        """)
    List<Trip> search(@Param("destination") String destination, @Param("today") LocalDate today);

    @EntityGraph(attributePaths = {"creator", "interests"})
    @Query("select t from Trip t where t.id in (select m.trip.id from TripMember m where m.user.id = :userId) order by t.startDate desc")
    List<Trip> findJoinedTrips(@Param("userId") Long userId);
}
