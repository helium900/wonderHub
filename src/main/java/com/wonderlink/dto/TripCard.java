package com.wonderlink.dto;

import com.wonderlink.entities.Trip;

public class TripCard {
    private Trip trip;
    private long memberCount;
    public TripCard(Trip trip, long memberCount) {
        this.trip = trip;
        this.memberCount = memberCount;
    }
    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public long getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(long memberCount) {
        this.memberCount = memberCount;
    }
}
