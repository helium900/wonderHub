package com.wonderlink.repositories;

import com.wonderlink.entities.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByTripIdOrderByDateAscStartTimeAscIdAsc(Long tripId);
    // Strict comparisons allow one activity to start when another ends.
    @Query("select count(i) > 0 from Itinerary i where i.trip.id = :tripId and i.date = :date and i.startTime < :end and i.endTime > :start")
    boolean overlaps(@Param("tripId") Long tripId, @Param("date") LocalDate date,
                     @Param("start") LocalTime start, @Param("end") LocalTime end);
}
