package com.madrigal.prices.application.dto;

import java.time.LocalDateTime;

public record GetPriceFilter(
        Long brandId,
        Long productId,
        LocalDateTime applicationDate
) {}