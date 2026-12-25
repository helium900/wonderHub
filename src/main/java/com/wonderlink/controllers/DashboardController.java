package com.wonderlink.controllers;

import com.wonderlink.entities.User;
import com.wonderlink.services.MembershipService;
import com.wonderlink.services.TripService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class DashboardController {
    private final TripService trips;
    private final MembershipService memberships;

    public DashboardController(TripService trips, MembershipService memberships) {
        this.trips = trips;
        this.memberships = memberships;
    }

    @GetMapping({"/", "/dashboard", "/my-trips"})
    public String dashboard(@ModelAttribute(value = "currentUser", binding = false) User user, Model model) {
        model.addAttribute("cards", trips.mine(user.getId()));
        model.addAttribute("pendingCount", memberships.countAwaitingReply(user.getId()));
        return "my-trips";
    }
}
