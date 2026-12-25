package com.wonderlink.controllers;

import com.wonderlink.dto.ActivityForm;
import com.wonderlink.dto.ExpenseForm;
import com.wonderlink.entities.Expense;
import com.wonderlink.entities.Trip;
import com.wonderlink.entities.User;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.services.ExpenseService;
import com.wonderlink.services.ItineraryService;
import com.wonderlink.services.TripService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trips/{id}")
public class PlanningController {
    private final TripService trips;
    private final ItineraryService activities;
    private final ExpenseService expenses;

    public PlanningController(TripService trips, ItineraryService activities, ExpenseService expenses) {
        this.trips = trips;
        this.activities = activities;
        this.expenses = expenses;
    }

    private void addTripToModel(Long id, User user, Model model) {
        trips.requireMember(id, user.getId());
        Trip trip = trips.get(id);
        model.addAttribute("trip", trip);
        model.addAttribute("isOwner", trips.isOwner(trip, user.getId()));
    }

    @GetMapping("/itinerary")
    public String itinerary(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            Model model) {
        addTripToModel(id, user, model);
        model.addAttribute("activities", activities.list(id, user.getId()));
        // Keep the submitted form so the page can display validation errors.
        if (!model.containsAttribute("activityForm")) {
            model.addAttribute("activityForm", new ActivityForm());
        }
        return "itinerary";
    }

    @PostMapping("/itinerary")
    public String addActivity(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            @Valid @ModelAttribute ActivityForm activityForm,
            BindingResult errors,
            Model model,
            RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                activities.add(id, user.getId(), activityForm);
            } catch (BusinessException exception) {
                errors.reject("activity", exception.getMessage());
            }
        }
        if (errors.hasErrors()) {
            return itinerary(id, user, model);
        }
        redirect.addFlashAttribute("success", "Activity added to your itinerary.");
        return "redirect:/trips/" + id + "/itinerary";
    }

    @PostMapping("/itinerary/{activityId}/remove")
    public String removeActivity(
            @PathVariable Long id,
            @PathVariable Long activityId,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        activities.remove(id, activityId, user.getId());
        redirect.addFlashAttribute("success", "Activity removed.");
        return "redirect:/trips/" + id + "/itinerary";
    }

    @GetMapping("/expenses")
    public String expenses(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            Model model) {
        addTripToModel(id, user, model);
        model.addAttribute("summary", expenses.summary(id, user.getId()));
        if (!model.containsAttribute("expenseForm")) {
            model.addAttribute("expenseForm", new ExpenseForm());
        }
        return "expenses";
    }

    @PostMapping("/expenses")
    public String addExpense(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            @Valid @ModelAttribute ExpenseForm expenseForm,
            BindingResult errors,
            Model model,
            RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                expenses.add(id, user, expenseForm);
            } catch (BusinessException exception) {
                errors.reject("expense", exception.getMessage());
            }
        }
        if (errors.hasErrors()) {
            return expenses(id, user, model);
        }
        redirect.addFlashAttribute("success", "Expense added. Group shares recalculated.");
        return "redirect:/trips/" + id + "/expenses";
    }

    @PostMapping("/expenses/{expenseId}/remove")
    public String removeExpense(
            @PathVariable Long id,
            @PathVariable Long expenseId,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        expenses.remove(id, expenseId, user.getId());
        redirect.addFlashAttribute("success", "Expense removed.");
        return "redirect:/trips/" + id + "/expenses";
    }
}
