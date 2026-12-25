package com.wonderlink.repositories;

import com.wonderlink.entities.Expense;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    @EntityGraph(attributePaths = {"paidBy"})
    List<Expense> findByTripIdOrderByCreatedAtDescIdDesc(Long tripId);
}
