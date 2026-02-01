package com.madrigal.prices.adapters.out.persistence;

import com.madrigal.prices.application.port.out.PriceRepositoryPort;
import com.madrigal.prices.domain.model.Price;
import com.madrigal.prices.infrastructure.persistence.repository.PriceJpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public class PriceJpaAdapter implements PriceRepositoryPort {

    private final PriceJpaRepository priceJpaRepository;

    public PriceJpaAdapter(PriceJpaRepository priceJpaRepository) {
        this.priceJpaRepository = priceJpaRepository;
    }

    @Override
    public List<Price> findApplicable(Long brandId, Long productId, LocalDateTime applicationDate) {
        return priceJpaRepository
                .findApplicable(brandId, productId, applicationDate)
                .stream()
                .map(entity -> Price.builder()
                        .brandId(entity.getBrandId())
                        .productId(entity.getProductId())
                        .priceList(entity.getPriceList())
                        .startDate(entity.getStartDate())
                        .endDate(entity.getEndDate())
                        .price(entity.getPrice())
                        .currency(entity.getCurrency())
                        .priority(entity.getPriority())
                        .build())
                .toList();
    }
}
