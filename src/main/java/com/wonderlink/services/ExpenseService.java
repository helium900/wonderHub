package com.wonderlink.services;

import com.wonderlink.dto.ExpenseForm;
import com.wonderlink.dto.ExpenseShare;
import com.wonderlink.dto.ExpenseSummary;
import com.wonderlink.entities.Expense;
import com.wonderlink.entities.Itinerary;
import com.wonderlink.entities.Trip;
import com.wonderlink.entities.TripMember;
import com.wonderlink.entities.User;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.ExpenseRepository;
import com.wonderlink.repositories.ItineraryRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Validated
@Transactional
public class ExpenseService {
    private final TripService trips;
    private final ExpenseRepository expenses;
    private final ItineraryRepository activities;

    public ExpenseService(TripService trips, ExpenseRepository expenses, ItineraryRepository activities) {
        this.trips = trips;
        this.expenses = expenses;
        this.activities = activities;
    }

    public void add(Long tripId, User actor, @Valid ExpenseForm form) {
        Trip trip = trips.lock(tripId);
        trips.requireMember(tripId, actor.getId());
        trips.requireOpen(trip);
        Expense expense = new Expense();
        expense.setTrip(trip);
        expense.setPaidBy(actor);
        expense.setDescription(form.getDescription().strip());
        expense.setAmount(form.getAmount());
        expenses.save(expense);
    }

    public void remove(Long tripId, Long expenseId, Long actorId) {
        Trip trip = trips.lock(tripId);
        trips.requireMember(tripId, actorId);
        trips.requireOpen(trip);
        Expense expense = expenses.findById(expenseId)
                .orElseThrow(() -> new NotFoundException("Expense not found."));
        if (!expense.getTrip().getId().equals(tripId)) {
            throw new NotFoundException("Expense not found in this trip.");
        }
        if (!expense.getPaidBy().getId().equals(actorId) && !trips.isOwner(trip, actorId)) {
            throw new AccessDeniedException("Only the contributor or organiser can remove this expense.");
        }
        expenses.delete(expense);
    }

    @Transactional(readOnly = true)
    public ExpenseSummary summary(Long tripId, Long actorId) {
        trips.requireMember(tripId, actorId);
        List<Expense> entries = expenses.findByTripIdOrderByCreatedAtDescIdDesc(tripId);
        BigDecimal expenseTotal = BigDecimal.ZERO;
        for (Expense expense : entries) {
            expenseTotal = expenseTotal.add(expense.getAmount());
        }

        // Itinerary costs are estimates, so keep them separate from recorded expenses.
        BigDecimal activityTotal = BigDecimal.ZERO;
        for (Itinerary activity : activities.findByTripIdOrderByDateAscStartTimeAscIdAsc(tripId)) {
            activityTotal = activityTotal.add(activity.getEstimatedCost());
        }

        List<TripMember> members = trips.members(tripId);
        List<BigDecimal> amounts = split(expenseTotal, members.size());
        List<ExpenseShare> shares = new ArrayList<>();
        for (int index = 0; index < members.size(); index++) {
            TripMember member = members.get(index);
            shares.add(new ExpenseShare(member.getUser(), amounts.get(index)));
        }
        return new ExpenseSummary(expenseTotal, activityTotal, shares, entries);
    }

    public static List<BigDecimal> split(BigDecimal total, int memberCount) {
        if (total == null || total.signum() < 0 || memberCount < 0) {
            throw new IllegalArgumentException("Total and member count must be non-negative.");
        }
        total = total.setScale(2, RoundingMode.UNNECESSARY);
        if (memberCount == 0) {
            return List.of();
        }
        BigDecimal numberOfMembers = BigDecimal.valueOf(memberCount);
        BigDecimal baseShare = total.divide(numberOfMembers, 2, RoundingMode.DOWN);
        BigDecimal remainingAmount = total.subtract(baseShare.multiply(numberOfMembers));
        int extraPaise = remainingAmount.movePointRight(2).intValueExact();

        // Give one extra paisa to each of the first members until the shares add up exactly.
        BigDecimal shareWithExtraPaisa = baseShare.add(new BigDecimal("0.01"));
        List<BigDecimal> shares = new ArrayList<>();
        for (int index = 0; index < memberCount; index++) {
            BigDecimal share = index < extraPaise ? shareWithExtraPaisa : baseShare;
            shares.add(share);
        }
        return shares;
    }
}
