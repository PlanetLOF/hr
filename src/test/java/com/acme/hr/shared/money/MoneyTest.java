package com.acme.hr.shared.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void normalizesToCurrencyFractionDigits() {
        Money money = Money.mmk("1000.555");

        assertThat(money.amount()).isEqualByComparingTo("1000.56");
    }

    @Test
    void addsAmountsOfTheSameCurrency() {
        Money sum = Money.mmk("1500.50").plus(Money.mmk("250.25"));

        assertThat(sum).isEqualTo(Money.mmk("1750.75"));
    }

    @Test
    void rejectsMixedCurrencies() {
        assertThatThrownBy(() -> Money.mmk("100").plus(Money.of("100", "USD")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multipliesByFactor() {
        Money overtime = Money.mmk("1000").times(new java.math.BigDecimal("1.5"));

        assertThat(overtime).isEqualTo(Money.mmk("1500.00"));
    }
}
