package com.wonderlink.services;

import com.wonderlink.dto.ActivityForm;
import com.wonderlink.entities.Itinerary;
import com.wonderlink.entities.Trip;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.ItineraryRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Validated
@Transactional
public class ItineraryService {
    private final TripService trips;
    private final ItineraryRepository activities;

    public ItineraryService(TripService trips, ItineraryRepository activities) {
        this.trips = trips;
        this.activities = activities;
    }

    public void add(Long tripId, Long actorId, @Valid ActivityForm form) {
        // Lock the trip so two overlapping activities cannot be added at the same time.
        Trip trip = trips.lock(tripId);
        trips.requireMember(tripId, actorId);
        trips.requireOpen(trip);
        LocalDate activityDate = form.getDate();
        LocalTime startTime = form.getStartTime();
        LocalTime endTime = form.getEndTime();

        if (activityDate.isBefore(trip.getStartDate()) || activityDate.isAfter(trip.getEndDate())) {
            throw new BusinessException("Activity date must fall within the trip dates.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException("Activity end time must be after its start time (on the same day).");
        }
        if (activities.overlaps(tripId, activityDate, startTime, endTime)) {
            throw new BusinessException("This activity overlaps with another activity. Choose a different time.");
        }

        Itinerary item = new Itinerary();
        item.setTrip(trip);
        item.setActivity(form.getActivity().strip());
        item.setDescription(form.getDescription());
        item.setDate(activityDate);
        item.setStartTime(startTime);
        item.setEndTime(endTime);
        item.setEstimatedCost(form.getEstimatedCost());
        activities.save(item);
    }

    public void remove(Long tripId, Long activityId, Long actorId) {
        Trip trip = trips.lock(tripId);
        trips.requireOwner(trip, actorId);
        trips.requireOpen(trip);
        Itinerary item = activities.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Activity not found."));
        if (!item.getTrip().getId().equals(tripId)) {
            throw new NotFoundException("Activity not found in this trip.");
        }
        activities.delete(item);
    }

    @Transactional(readOnly = true)
    public List<Itinerary> list(Long tripId, Long actorId) {
        trips.requireMember(tripId, actorId);
        return activities.findByTripIdOrderByDateAscStartTimeAscIdAsc(tripId);
    }
}
