package com.madrigal.prices.adapters.in.rest;
import com.madrigal.prices.adapters.in.rest.api.PricesApi;
import com.madrigal.prices.adapters.in.rest.dto.PriceResponse;

import com.madrigal.prices.application.dto.GetPriceFilter;
import com.madrigal.prices.application.dto.PriceResult;
import com.madrigal.prices.application.port.in.GetPriceUseCase;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@RestController
public class PricesController implements PricesApi {

    private final GetPriceUseCase useCase;

    public PricesController(GetPriceUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public ResponseEntity<PriceResponse> getApplicablePrice(
            OffsetDateTime applicationDate,
            Long productId,
            Long brandId
    ) {
        var filter = new GetPriceFilter(
                brandId,
                productId,
                applicationDate.toLocalDateTime()
        );

        PriceResult result = useCase.execute(filter);

        PriceResponse response = toResponse(result);
        return ResponseEntity.ok(response);
    }

    private static PriceResponse toResponse(PriceResult result) {
        PriceResponse response = new PriceResponse();
        response.setBrandId(result.brandId());
        response.setProductId(result.productId());
        response.setPriceList(result.priceList());
        response.setStartDate(result.startDate().atOffset(ZoneOffset.UTC));
        response.setEndDate(result.endDate().atOffset(ZoneOffset.UTC));
        response.setPrice(result.price().doubleValue());
        response.setCurrency(result.currency());
        return response;
    }
}