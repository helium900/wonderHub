package com.wonderlink;

import com.wonderlink.services.ExpenseService;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.*;
import static org.assertj.core.api.Assertions.*;

class ExpenseSplitTest {
    @Test void tenThousandAmongFourIs2500Each() {
        assertThat(ExpenseService.split(new BigDecimal("10000"), 4)).containsExactly(
            new BigDecimal("2500.00"), new BigDecimal("2500.00"), new BigDecimal("2500.00"), new BigDecimal("2500.00"));
    }
    @Test void remainderIsDistributedWithoutLosingMoney() {
        List<BigDecimal> shares = ExpenseService.split(new BigDecimal("100.00"), 3);
        assertThat(shares).containsExactly(new BigDecimal("33.34"), new BigDecimal("33.33"), new BigDecimal("33.33"));
        assertThat(shares.stream().reduce(BigDecimal.ZERO, BigDecimal::add)).isEqualByComparingTo("100.00");
    }
    @Test void zeroMembersDoesNotDivideByZero() { assertThat(ExpenseService.split(new BigDecimal("100.00"), 0)).isEmpty(); }
    @Test void verySmallExpenseCanBeSplit() {
        assertThat(ExpenseService.split(new BigDecimal("0.01"), 3)).containsExactly(new BigDecimal("0.01"), new BigDecimal("0.00"), new BigDecimal("0.00"));
    }
}
