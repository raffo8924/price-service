package com.madrigal.prices.adapters.out.persistence;

import com.madrigal.prices.domain.model.Price;
import com.madrigal.prices.infrastructure.persistence.entity.PriceEntity;
import com.madrigal.prices.infrastructure.persistence.repository.PriceJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriceJpaAdapterTest {

    @Test
    void findApplicable_delegates_to_repository_and_maps_entities_to_domain() {
        PriceJpaRepository repo = mock(PriceJpaRepository.class);
        PriceJpaAdapter adapter = new PriceJpaAdapter(repo);

        Long brandId = 1L;
        Long productId = 35455L;
        LocalDateTime applicationDate = LocalDateTime.parse("2020-06-14T16:00:00");

        PriceEntity e1 = entity(
                1L, 35455L, 2L,
                LocalDateTime.parse("2020-06-14T15:00:00"),
                LocalDateTime.parse("2020-06-14T18:30:00"),
                new BigDecimal("25.45"),
                "EUR"
        );

        PriceEntity e2 = entity(
                1L, 35455L, 1L,
                LocalDateTime.parse("2020-06-14T00:00:00"),
                LocalDateTime.parse("2020-12-31T23:59:59"),
                new BigDecimal("35.50"),
                "EUR"
        );

        when(repo.findApplicable(brandId, productId, applicationDate))
                .thenReturn(List.of(e1, e2));

        List<Price> result = adapter.findApplicable(brandId, productId, applicationDate);

        ArgumentCaptor<Long> brandCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> productCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<LocalDateTime> dateCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        verify(repo, times(1)).findApplicable(brandCaptor.capture(), productCaptor.capture(), dateCaptor.capture());
        assertEquals(brandId, brandCaptor.getValue());
        assertEquals(productId, productCaptor.getValue());
        assertEquals(applicationDate, dateCaptor.getValue());

        assertNotNull(result);
        assertEquals(2, result.size());

        Price p1 = result.get(0);
        assertEquals(1L, p1.getBrandId());
        assertEquals(35455L, p1.getProductId());
        assertEquals(2L, p1.getPriceList());
        assertEquals(LocalDateTime.parse("2020-06-14T15:00:00"), p1.getStartDate());
        assertEquals(LocalDateTime.parse("2020-06-14T18:30:00"), p1.getEndDate());
        assertEquals(new BigDecimal("25.45"), p1.getPrice());
        assertEquals("EUR", p1.getCurrency());

        Price p2 = result.get(1);
        assertEquals(1L, p2.getBrandId());
        assertEquals(35455L, p2.getProductId());
        assertEquals(1L, p2.getPriceList());
        assertEquals(new BigDecimal("35.50"), p2.getPrice());
    }

    @Test
    void findApplicable_returns_empty_list_when_repository_returns_empty() {
        PriceJpaRepository repo = mock(PriceJpaRepository.class);
        PriceJpaAdapter adapter = new PriceJpaAdapter(repo);

        when(repo.findApplicable(anyLong(), anyLong(), any()))
                .thenReturn(List.of());

        List<Price> result = adapter.findApplicable(1L, 35455L, LocalDateTime.parse("2020-06-14T10:00:00"));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    private static PriceEntity entity(
            Long brandId,
            Long productId,
            Long priceList,
            LocalDateTime start,
            LocalDateTime end,
            BigDecimal price,
            String currency
    ) {
        return PriceEntity.builder()
                .brandId(brandId)
                .productId(productId)
                .priceList(priceList)
                .startDate(start)
                .endDate(end)
                .price(price)
                .currency(currency)
                .build();
    }
}
