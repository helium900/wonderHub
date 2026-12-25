package com.wonderlink.controllers;

import com.wonderlink.dto.TripForm;
import com.wonderlink.entities.Trip;
import com.wonderlink.entities.User;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.services.ProfileService;
import com.wonderlink.services.TripService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TripController {
    private final TripService trips;
    private final ProfileService profiles;

    public TripController(TripService trips, ProfileService profiles) {
        this.trips = trips;
        this.profiles = profiles;
    }

    @GetMapping("/trips")
    public String discover(@RequestParam(required = false) String destination, Model model) {
        model.addAttribute("cards", trips.search(destination));
        return "discover-trips";
    }

    @GetMapping("/trips/new")
    public String createForm(Model model) {
        model.addAttribute("tripForm", new TripForm());
        return "create-trip";
    }

    @PostMapping("/trips")
    public String create(
            @ModelAttribute(value = "currentUser", binding = false) User user,
            @Valid @ModelAttribute TripForm tripForm,
            BindingResult errors,
            RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "create-trip";
        }
        Trip trip;
        try {
            trip = trips.create(user, tripForm);
        } catch (BusinessException exception) {
            errors.reject("trip", exception.getMessage());
            return "create-trip";
        }
        redirect.addFlashAttribute("success", "Your trip is ready for join requests.");
        return "redirect:/trips/" + trip.getId();
    }

    @GetMapping("/trips/{id}")
    public String details(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            Model model) {
        Trip trip = trips.get(id);
        model.addAttribute("trip", trip);
        model.addAttribute("members", trips.members(id));
        boolean member = trips.isMember(id, user.getId());
        model.addAttribute("isMember", member);
        if (member) {
            model.addAttribute("sharedContacts", profiles.sharedContacts(id));
        }
        model.addAttribute("isOwner", trips.isOwner(trip, user.getId()));
        return "trip-details";
    }

    @GetMapping("/trips/{id}/edit")
    public String edit(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            Model model) {
        Trip trip = trips.get(id);
        trips.requireOwner(trip, user.getId());
        trips.requireOpen(trip);
        TripForm form = new TripForm();
        form.setDestination(trip.getDestination());
        form.setDescription(trip.getDescription());
        form.setStartDate(trip.getStartDate());
        form.setEndDate(trip.getEndDate());
        form.setBudget(trip.getBudget());
        form.setMaxMembers(trip.getMaxMembers());
        form.setTravelStyle(trip.getTravelStyle());
        form.setInterests(String.join(", ", trip.getInterests()));
        model.addAttribute("tripForm", form);
        model.addAttribute("editingId", id);
        return "create-trip";
    }

    @PostMapping("/trips/{id}/edit")
    public String update(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            @Valid @ModelAttribute TripForm tripForm,
            BindingResult errors,
            Model model,
            RedirectAttributes redirect) {
        model.addAttribute("editingId", id);
        if (errors.hasErrors()) {
            return "create-trip";
        }
        try {
            trips.update(id, user.getId(), tripForm);
        } catch (BusinessException exception) {
            errors.reject("trip", exception.getMessage());
            return "create-trip";
        }
        redirect.addFlashAttribute("success", "Trip updated.");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/trips/{id}/cancel")
    public String cancel(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        trips.cancel(id, user.getId());
        redirect.addFlashAttribute("success", "Trip cancelled.");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/trips/{id}/members/{userId}/contact")
    public String revealContact(
            @PathVariable Long id,
            @PathVariable Long userId,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            Model model) {
        // Put the number in this response only, after the service checks access.
        String phone = profiles.revealPhone(id, user.getId(), userId);
        model.addAttribute("revealedUserId", userId);
        model.addAttribute("revealedPhone", phone);
        return details(id, user, model);
    }
}
