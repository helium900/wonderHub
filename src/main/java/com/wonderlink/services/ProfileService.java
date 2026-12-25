package com.wonderlink.services;

import com.wonderlink.dto.ProfileForm;
import com.wonderlink.entities.TravellerProfile;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.TravellerProfileRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Set;

@Service
@Validated
@Transactional
public class ProfileService {
    private final TravellerProfileRepository profiles;
    private final TripService trips;

    public ProfileService(TravellerProfileRepository profiles, TripService trips) {
        this.profiles = profiles;
        this.trips = trips;
    }

    @Transactional(readOnly = true)
    public TravellerProfile get(Long userId) {
        return profiles.findByUserId(userId).orElseThrow(() -> new NotFoundException("Profile not found."));
    }

    public void update(Long userId, @Valid ProfileForm form) {
        LocalDate startDate = form.getTravelStartDate();
        LocalDate endDate = form.getTravelEndDate();
        boolean hasStartDate = startDate != null;
        boolean hasEndDate = endDate != null;
        if (hasStartDate != hasEndDate) {
            throw new BusinessException("Provide both travel dates, or leave both empty.");
        }
        if (hasStartDate && endDate.isBefore(startDate)) {
            throw new BusinessException("Travel end date cannot be before the start date.");
        }
        String phone = form.getPhoneNumber();
        // Store an empty phone field as null so many profiles can leave it blank.
        if (phone != null && phone.isBlank()) {
            phone = null;
        }
        if (form.isContactVisible() && phone == null) {
            throw new BusinessException("Add a phone number before enabling contact sharing.");
        }
        if (phone != null && profiles.existsByPhoneNumberAndUserIdNot(phone, userId)) {
            throw new BusinessException("This phone number is already in use.");
        }

        TravellerProfile profile = get(userId);
        profile.setPhoneNumber(phone);
        profile.setContactVisible(form.isContactVisible());
        profile.getUser().setName(form.getName().strip());
        profile.setLocation(form.getLocation() == null ? "" : form.getLocation().strip());
        profile.setBudget(form.getBudget());
        profile.setTravelStyle(form.getTravelStyle());
        profile.setInterests(TextValues.parse(form.getInterests(), 50));
        profile.setPreferredDestinations(TextValues.parse(form.getDestinations(), 120));
        profile.setTravelStartDate(startDate);
        profile.setTravelEndDate(endDate);
    }

    @Transactional(readOnly = true)
    public Set<Long> sharedContacts(Long tripId) {
        // The trip page needs member IDs to show the buttons. A reveal fetches the number.
        return profiles.findContactSharingMemberIds(tripId);
    }

    @Transactional(readOnly = true)
    public String revealPhone(Long tripId, Long viewerId, Long targetId) {
        // Check both memberships and the current consent on every reveal request.
        trips.requireMember(tripId, viewerId);
        trips.requireMember(tripId, targetId);
        TravellerProfile target = get(targetId);
        if (!target.isContactVisible() || target.getPhoneNumber() == null) {
            throw new AccessDeniedException("This traveller has not shared a phone number.");
        }
        return target.getPhoneNumber();
    }
}
