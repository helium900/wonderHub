package com.wonderlink.services;

import com.wonderlink.entities.JoinRequest;
import com.wonderlink.entities.Trip;
import com.wonderlink.entities.TripMember;
import com.wonderlink.entities.User;
import com.wonderlink.enums.RequestStatus;
import com.wonderlink.enums.TripMemberRole;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.JoinRequestRepository;
import com.wonderlink.repositories.TripMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MembershipService {
    private final TripService trips;
    private final TripMemberRepository members;
    private final JoinRequestRepository requests;

    public MembershipService(TripService trips, TripMemberRepository members, JoinRequestRepository requests) {
        this.trips = trips;
        this.members = members;
        this.requests = requests;
    }

    public void requestToJoin(Long tripId, User traveller) {
        Trip trip = trips.lock(tripId);
        checkCanJoin(trip, traveller.getId());
        // Reuse the previous request when a traveller reapplies for the same trip.
        JoinRequest request = requests.findByTripIdAndSenderId(tripId, traveller.getId()).orElse(null);
        if (request == null) {
            request = new JoinRequest();
            request.setTrip(trip);
            request.setSender(traveller);
            request.setReceiver(trip.getCreator());
        } else if (request.getStatus() == RequestStatus.PENDING) {
            throw new BusinessException("You already have a pending request for this trip.");
        }
        request.setStatus(RequestStatus.PENDING);
        requests.save(request);
    }

    public void respond(Long tripId, Long requestId, Long actorId, boolean accept) {
        // The trip lock keeps two approvals from taking the last seat.
        Trip trip = trips.lock(tripId);
        trips.requireOwner(trip, actorId);
        JoinRequest request = requests.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Join request not found."));
        if (!request.getTrip().getId().equals(tripId)) {
            throw new NotFoundException("Request does not belong to this trip.");
        }
        trips.requireOpen(trip);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("This request has already been answered.");
        }
        if (!accept) {
            request.setStatus(RequestStatus.REJECTED);
            return;
        }

        // A request may have been pending while the group filled up.
        User traveller = request.getSender();
        checkCanJoin(trip, traveller.getId());
        TripMember member = new TripMember();
        member.setTrip(trip);
        member.setUser(traveller);
        member.setRole(TripMemberRole.MEMBER);
        members.saveAndFlush(member);
        request.setStatus(RequestStatus.ACCEPTED);
    }

    public void leave(Long tripId, Long actorId) {
        Trip trip = trips.lock(tripId);
        if (trips.isOwner(trip, actorId)) {
            throw new BusinessException("The organiser cannot leave. You can cancel the trip instead.");
        }
        trips.requireMember(tripId, actorId);
        members.deleteByTripIdAndUserId(tripId, actorId);
    }

    private void checkCanJoin(Trip trip, Long userId) {
        trips.requireOpen(trip);
        if (members.existsByTripIdAndUserId(trip.getId(), userId)) {
            throw new BusinessException("This traveller is already a confirmed member.");
        }
        if (members.countByTripId(trip.getId()) >= trip.getMaxMembers()) {
            throw new BusinessException("This travel group is full.");
        }
    }

    @Transactional(readOnly = true)
    public List<JoinRequest> list(Long userId) {
        return requests.findBySenderIdOrReceiverIdOrderByCreatedAtDesc(userId, userId);
    }

    @Transactional(readOnly = true)
    public long countAwaitingReply(Long organiserId) {
        long count = 0;
        for (JoinRequest request : list(organiserId)) {
            boolean receivedByOrganiser = request.getReceiver().getId().equals(organiserId);
            if (receivedByOrganiser && request.getStatus() == RequestStatus.PENDING && request.getTrip().isActive()) {
                count++;
            }
        }
        return count;
    }
}
