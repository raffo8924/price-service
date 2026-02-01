package com.madrigal.prices.application.port.out;

import com.madrigal.prices.domain.model.Price;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PriceRepositoryPort {
    List<Price> findApplicable(
            Long brandId,
            Long productId,
            LocalDateTime applicationDate
    );
}
