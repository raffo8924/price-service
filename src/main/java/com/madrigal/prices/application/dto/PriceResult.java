package com.madrigal.prices.application.dto;

import com.madrigal.prices.domain.model.Price;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceResult(
        Long brandId,
        Long productId,
        Long priceList,
        LocalDateTime startDate,
        LocalDateTime endDate,
        BigDecimal price,
        String currency
) {
    public static PriceResult fromDomain(
            Price price
    ) {
        return new PriceResult(
                price.getBrandId(),
                price.getProductId(),
                price.getPriceList(),
                price.getStartDate(),
                price.getEndDate(),
                price.getPrice(),
                price.getCurrency()
        );
    }
}