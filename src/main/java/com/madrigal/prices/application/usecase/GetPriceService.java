package com.madrigal.prices.application.usecase;

import com.madrigal.prices.application.dto.GetPriceFilter;
import com.madrigal.prices.application.dto.PriceResult;
import com.madrigal.prices.application.port.in.GetPriceUseCase;
import com.madrigal.prices.application.port.out.PriceRepositoryPort;
import com.madrigal.prices.domain.exception.InvalidGetPriceFilterException;
import com.madrigal.prices.domain.service.PriceSelectionPolicy;

import static com.madrigal.prices.application.constans.GetPriceValidationMessages.APPLICATION_DATE_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.BRAND_ID_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.FILTER_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.PRODUCT_ID_REQUIRED;

import java.util.Objects;

public class GetPriceService implements GetPriceUseCase {

    private final PriceRepositoryPort repository;
    private final PriceSelectionPolicy policy;

    public GetPriceService(PriceRepositoryPort repository, PriceSelectionPolicy policy) {
        this.repository = Objects.requireNonNull(repository, "repository is required");
        this.policy = Objects.requireNonNull(policy, "policy is required");
    }

    @Override
    public PriceResult execute(GetPriceFilter filter) {
        Objects.requireNonNull(filter, FILTER_REQUIRED);
        if (filter.brandId() == null) throw new InvalidGetPriceFilterException(BRAND_ID_REQUIRED);
        if (filter.productId() == null) throw new InvalidGetPriceFilterException(PRODUCT_ID_REQUIRED);
        if (filter.applicationDate() == null) throw new InvalidGetPriceFilterException(APPLICATION_DATE_REQUIRED);
        var prices = repository.findApplicable(filter.brandId(), filter.productId(), filter.applicationDate());
        var priceSelected = policy.selectApplicable(prices);
        return PriceResult.fromDomain(priceSelected);
    }
}
