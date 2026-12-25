package com.wonderlink.dto;

import com.wonderlink.entities.User;

import java.math.BigDecimal;

public class ExpenseShare {
    private User user;
    private BigDecimal amount;
    public ExpenseShare(User user, BigDecimal amount) {
        this.user = user;
        this.amount = amount;
    }
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
