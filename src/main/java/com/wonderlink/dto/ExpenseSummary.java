package com.wonderlink.dto;

import com.wonderlink.entities.Expense;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseSummary {
    private BigDecimal total;
    private BigDecimal activityTotal;
    private List<ExpenseShare> shares;
    private List<Expense> expenses;
    public ExpenseSummary(BigDecimal total, BigDecimal activityTotal, List<ExpenseShare> shares, List<Expense> expenses) {
        this.total = total;
        this.activityTotal = activityTotal;
        this.shares = shares;
        this.expenses = expenses;
    }
    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getActivityTotal() {
        return activityTotal;
    }

    public void setActivityTotal(BigDecimal activityTotal) {
        this.activityTotal = activityTotal;
    }

    public List<ExpenseShare> getShares() {
        return shares;
    }

    public void setShares(List<ExpenseShare> shares) {
        this.shares = shares;
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
    }
}
