package com.madrigal.prices.domain.service;

import com.madrigal.prices.domain.exception.PriceNotFoundException;
import com.madrigal.prices.domain.model.Price;

import java.util.Comparator;
import java.util.List;

public class PriceSelectionPolicy {

    public Price selectApplicable(List<Price> applicablePrices) {
        if (applicablePrices == null || applicablePrices.isEmpty()) {
            throw new PriceNotFoundException();
        }

        return applicablePrices.stream()
                .max(Comparator.comparingInt(Price::getPriority))
                .get();
    }
}