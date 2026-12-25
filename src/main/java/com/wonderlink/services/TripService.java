package com.wonderlink.services;

import com.wonderlink.dto.TripCard;
import com.wonderlink.dto.TripForm;
import com.wonderlink.entities.Itinerary;
import com.wonderlink.entities.JoinRequest;
import com.wonderlink.entities.Trip;
import com.wonderlink.entities.TripMember;
import com.wonderlink.entities.User;
import com.wonderlink.enums.RequestStatus;
import com.wonderlink.enums.TripMemberRole;
import com.wonderlink.enums.TripStatus;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.ItineraryRepository;
import com.wonderlink.repositories.JoinRequestRepository;
import com.wonderlink.repositories.TripMemberRepository;
import com.wonderlink.repositories.TripRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Validated
@Transactional
public class TripService {
    private final TripRepository trips;
    private final TripMemberRepository members;
    private final ItineraryRepository activities;
    private final JoinRequestRepository requests;

    public TripService(TripRepository trips, TripMemberRepository members, ItineraryRepository activities,
                       JoinRequestRepository requests) {
        this.trips = trips;
        this.members = members;
        this.activities = activities;
        this.requests = requests;
    }

    public Trip create(User creator, @Valid TripForm form) {
        validateDates(form);
        if (form.getStartDate().isBefore(LocalDate.now())) {
            throw new BusinessException("A new trip must start today or later.");
        }


        Trip trip = new Trip();
        trip.setCreator(creator);
        copyFormToTrip(form, trip);
        trips.save(trip);
        // The organiser takes one seat and is included in the expense split.
        TripMember membership = new TripMember();
        membership.setTrip(trip);
        membership.setUser(creator);
        membership.setRole(TripMemberRole.ORGANIZER);
        members.save(membership);
        return trip;
    }

    public void update(Long id, Long actorId, @Valid TripForm form) {
        Trip trip = lock(id);
        requireOwner(trip, actorId);
        requireOpen(trip);
        validateDates(form);
        if (form.getMaxMembers() < members.countByTripId(id)) {
            throw new BusinessException("Capacity cannot be lower than the current member count.");
        }

        // Existing activities must still fit if the organiser changes the trip dates.
        for (Itinerary item : activities.findByTripIdOrderByDateAscStartTimeAscIdAsc(id)) {
            if (item.getDate().isBefore(form.getStartDate()) || item.getDate().isAfter(form.getEndDate())) {
                throw new BusinessException("These dates would put an existing activity outside the trip. Remove that activity first.");
            }
        }
        copyFormToTrip(form, trip);
    }

    public void cancel(Long id, Long actorId) {
        Trip trip = lock(id);
        requireOwner(trip, actorId);
        if (trip.getStatus() == TripStatus.CANCELLED) {
            return;
        }

        // Keep the trip in group history and close any unanswered requests.
        trip.setStatus(TripStatus.CANCELLED);
        for (JoinRequest request : requests.findByTripIdAndStatus(id, RequestStatus.PENDING)) {
            request.setStatus(RequestStatus.REJECTED);
        }
    }

    @Transactional(readOnly = true)
    public Trip get(Long id) {
        return trips.findById(id).orElseThrow(() -> new NotFoundException("Trip not found."));
    }

    public Trip lock(Long id) {
        return trips.findLockedById(id).orElseThrow(() -> new NotFoundException("Trip not found."));
    }

    @Transactional(readOnly = true)
    public List<TripCard> search(String destination) {
        String searchTerm = destination == null ? "" : destination.strip();
        // A null search term asks the repository for all open trips.
        if (searchTerm.isEmpty()) {
            searchTerm = null;
        }
        return buildTripCards(trips.search(searchTerm, LocalDate.now()));
    }

    @Transactional(readOnly = true)
    public List<TripCard> mine(Long userId) {
        return buildTripCards(trips.findJoinedTrips(userId));
    }

    @Transactional(readOnly = true)
    public List<TripMember> members(Long id) {
        return members.findByTripIdOrderByIdAsc(id);
    }

    @Transactional(readOnly = true)
    public boolean isMember(Long tripId, Long userId) {
        return members.existsByTripIdAndUserId(tripId, userId);
    }

    public void requireMember(Long tripId, Long userId) {
        if (!isMember(tripId, userId)) {
            throw new AccessDeniedException("Only confirmed group members can access this page.");
        }
    }

    @Transactional(readOnly = true)
    public boolean isOwner(Trip trip, Long userId) {
        TripMember membership = members.findByTripIdAndUserId(trip.getId(), userId).orElse(null);
        return membership != null && membership.getRole() == TripMemberRole.ORGANIZER;
    }

    public void requireOwner(Trip trip, Long userId) {
        if (!isOwner(trip, userId)) {
            throw new AccessDeniedException("Only the trip organiser can do this.");
        }
    }

    public void requireOpen(Trip trip) {
        if (trip.getStatus() != TripStatus.OPEN) {
            throw new BusinessException("This trip has been cancelled.");
        }
        if (trip.isExpired()) {
            throw new BusinessException("This trip has already ended.");
        }
    }

    private List<TripCard> buildTripCards(List<Trip> tripList) {
        List<TripCard> cards = new ArrayList<>();
        for (Trip trip : tripList) {
            long memberCount = members.countByTripId(trip.getId());
            cards.add(new TripCard(trip, memberCount));
        }
        return List.copyOf(cards);
    }

    private void validateDates(TripForm form) {
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new BusinessException("Trip end date cannot be before the start date.");
        }
    }

    private void copyFormToTrip(TripForm form, Trip trip) {
        trip.setDestination(form.getDestination().strip());
        trip.setDescription(form.getDescription().strip());
        trip.setStartDate(form.getStartDate());
        trip.setEndDate(form.getEndDate());
        trip.setBudget(form.getBudget());
        trip.setMaxMembers(form.getMaxMembers());
        trip.setTravelStyle(form.getTravelStyle());
        trip.setInterests(TextValues.parse(form.getInterests(), 50));
    }
}
