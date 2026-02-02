package com.madrigal.prices.application.usecase;

import com.madrigal.prices.application.dto.GetPriceFilter;
import com.madrigal.prices.application.dto.PriceResult;
import com.madrigal.prices.application.port.out.PriceRepositoryPort;
import com.madrigal.prices.domain.exception.InvalidGetPriceFilterException;
import com.madrigal.prices.domain.exception.PriceNotFoundException;
import com.madrigal.prices.domain.model.Price;
import com.madrigal.prices.domain.service.PriceSelectionPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.madrigal.prices.application.constans.GetPriceValidationMessages.APPLICATION_DATE_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.BRAND_ID_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.FILTER_REQUIRED;
import static com.madrigal.prices.application.constans.GetPriceValidationMessages.PRODUCT_ID_REQUIRED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetPriceServiceTest {

    @Test
    void executes_use_case_and_returns_mapped_result() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();

        GetPriceService service = new GetPriceService(repository, policy);

        LocalDateTime applicationDate = LocalDateTime.parse("2020-06-14T16:00:00");
        GetPriceFilter filter = new GetPriceFilter(1L, 35455L, applicationDate);

        Price p1 = price(1, "25.45", 2L,
                LocalDateTime.parse("2020-06-14T15:00:00"),
                LocalDateTime.parse("2020-06-14T18:30:00")
        );
        Price p2 = price(0, "35.50", 1L,
                LocalDateTime.parse("2020-06-14T00:00:00"),
                LocalDateTime.parse("2020-12-31T23:59:59")
        );

        when(repository.findApplicable(1L, 35455L, applicationDate))
                .thenReturn(List.of(p2, p1));

        PriceResult result = service.execute(filter);

        assertEquals(1L, result.brandId());
        assertEquals(35455L, result.productId());
        assertEquals(2L, result.priceList());
        assertEquals(LocalDateTime.parse("2020-06-14T15:00:00"), result.startDate());
        assertEquals(LocalDateTime.parse("2020-06-14T18:30:00"), result.endDate());
        assertEquals(new BigDecimal("25.45"), result.price());
        assertEquals("EUR", result.currency());

        verify(repository, times(1))
                .findApplicable(1L, 35455L, applicationDate);
    }

    @Test
    void passes_filter_values_to_repository() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = mock(PriceSelectionPolicy.class);
        GetPriceService service = new GetPriceService(repository, policy);

        LocalDateTime applicationDate = LocalDateTime.parse("2020-06-15T10:00:00");
        GetPriceFilter filter = new GetPriceFilter(1L, 35455L, applicationDate);

        List<Price> prices = List.of(price(1, "30.50", 3L,
                LocalDateTime.parse("2020-06-15T00:00:00"),
                LocalDateTime.parse("2020-06-15T11:00:00")
        ));
        when(repository.findApplicable(anyLong(), anyLong(), any())).thenReturn(prices);

        Price selected = prices.get(0);
        when(policy.selectApplicable(prices)).thenReturn(selected);

        service.execute(filter);

        ArgumentCaptor<Long> brandCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> productCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<LocalDateTime> dateCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        verify(repository).findApplicable(brandCaptor.capture(), productCaptor.capture(), dateCaptor.capture());
        assertEquals(1L, brandCaptor.getValue());
        assertEquals(35455L, productCaptor.getValue());
        assertEquals(applicationDate, dateCaptor.getValue());
    }

    @Test
    void throws_price_not_found_when_repository_returns_empty_list() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();
        GetPriceService service = new GetPriceService(repository, policy);

        LocalDateTime applicationDate = LocalDateTime.parse("2020-06-14T10:00:00");
        GetPriceFilter filter = new GetPriceFilter(1L, 35455L, applicationDate);

        when(repository.findApplicable(1L, 35455L, applicationDate))
                .thenReturn(List.of());

        assertThrows(PriceNotFoundException.class, () -> service.execute(filter));
    }

    @Test
    void throws_invalid_get_price_filter_exception_when_brand_id_is_null() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();
        GetPriceService service = new GetPriceService(repository, policy);

        GetPriceFilter filter = new GetPriceFilter(null, 35455L, java.time.LocalDateTime.now());

        InvalidGetPriceFilterException ex = assertThrows(
                InvalidGetPriceFilterException.class,
                () -> service.execute(filter)
        );

        assertEquals(BRAND_ID_REQUIRED, ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void throws_invalid_get_price_filter_exception_when_product_id_is_null() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();
        GetPriceService service = new GetPriceService(repository, policy);

        GetPriceFilter filter = new GetPriceFilter(1L, null, java.time.LocalDateTime.now());

        InvalidGetPriceFilterException ex = assertThrows(
                InvalidGetPriceFilterException.class,
                () -> service.execute(filter)
        );

        assertEquals(PRODUCT_ID_REQUIRED, ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void throws_invalid_get_price_filter_exception_when_application_date_is_null() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();
        GetPriceService service = new GetPriceService(repository, policy);

        GetPriceFilter filter = new GetPriceFilter(1L, 35455L, null);

        InvalidGetPriceFilterException ex = assertThrows(
                InvalidGetPriceFilterException.class,
                () -> service.execute(filter)
        );

        assertEquals(APPLICATION_DATE_REQUIRED, ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void throws_null_pointer_exception_when_filters_is_null() {
        PriceRepositoryPort repository = mock(PriceRepositoryPort.class);
        PriceSelectionPolicy policy = new PriceSelectionPolicy();
        GetPriceService service = new GetPriceService(repository, policy);


        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> service.execute(null)
        );

        assertEquals(FILTER_REQUIRED, ex.getMessage());
        verifyNoInteractions(repository);
    }

    private static Price price(
            int priority,
            String amount,
            Long priceList,
            LocalDateTime start,
            LocalDateTime end
    ) {
        return Price.builder()
                .brandId(1L)
                .productId(35455L)
                .priceList(priceList)
                .priority(priority)
                .startDate(start)
                .endDate(end)
                .price(new BigDecimal(amount))
                .currency("EUR")
                .build();
    }
}