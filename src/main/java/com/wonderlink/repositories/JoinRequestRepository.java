package com.wonderlink.repositories;

import com.wonderlink.entities.JoinRequest;
import com.wonderlink.enums.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    @EntityGraph(attributePaths = {"sender", "receiver", "trip"})
    List<JoinRequest> findBySenderIdOrReceiverIdOrderByCreatedAtDesc(Long senderId, Long receiverId);
    Optional<JoinRequest> findByTripIdAndSenderId(Long tripId, Long senderId);
    List<JoinRequest> findByTripIdAndStatus(Long tripId, RequestStatus status);
}
