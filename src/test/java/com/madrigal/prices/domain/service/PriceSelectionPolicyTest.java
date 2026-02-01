package com.madrigal.prices.domain.service;

import com.madrigal.prices.domain.exception.PriceNotFoundException;
import com.madrigal.prices.domain.model.Price;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PriceSelectionPolicyTest {

    private final PriceSelectionPolicy policy = new PriceSelectionPolicy();

    @Test
    void selects_price_with_highest_priority() {
        Price lowPriority = price(1);
        Price highPriority = price(5);

        Price selected = policy.selectApplicable(List.of(lowPriority, highPriority));

        assertEquals(5, selected.getPriority());
    }

    @Test
    void when_single_price_returns_it() {
        Price only = price(3);

        Price selected = policy.selectApplicable(List.of(only));

        assertEquals(3, selected.getPriority());
    }

    @Test
    void throws_when_list_is_empty() {
        assertThrows(PriceNotFoundException.class, () -> policy.selectApplicable(List.of()));
    }

    @Test
    void throws_when_list_is_null() {
        assertThrows(PriceNotFoundException.class, () -> policy.selectApplicable(null));
    }

    @Test
    void when_same_priority_returns_one_of_them() {
        Price p1 = price(1);
        Price p2 = price(1);

        Price selected = policy.selectApplicable(List.of(p1, p2));

        assertEquals(1, selected.getPriority());
    }

    private static Price price(int priority) {
        return Price.builder()
                .brandId(1L)
                .productId(35455L)
                .priceList(1L)
                .priority(priority)
                .startDate(LocalDateTime.parse("2020-06-14T00:00:00"))
                .endDate(LocalDateTime.parse("2020-12-31T23:59:59"))
                .price(new BigDecimal("35.50"))
                .currency("EUR")
                .build();
    }
}