package com.madrigal.prices.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PricesApiRestIT {

    @Autowired
    MockMvc mockMvc;

    // Test 1: petición a las 10:00 del día 14 del producto 35455 para la brand 1
    @Test
    void givenProduct35455AndBrand1At20200614T100000_whenGetPrices_thenPriceList1WithPrice3550() throws Exception {
        assertPrice("2020-06-14T10:00:00Z", 35455L, 1L,
                1L, 35.50,
                "2020-06-14T00:00:00Z", "2020-12-31T23:59:59Z");
    }

    // Test 2: petición a las 16:00 del día 14 del producto 35455 para la brand 1
    @Test
    void givenProduct35455AndBrand1At20200614T160000_whenGetPrices_thenPriceList2WithPrice2545() throws Exception {
        assertPrice("2020-06-14T16:00:00Z", 35455L, 1L,
                2L, 25.45,
                "2020-06-14T15:00:00Z", "2020-06-14T18:30:00Z");
    }

    // Test 3: petición a las 21:00 del día 14 del producto 35455 para la brand 1
    @Test
    void givenProduct35455AndBrand1At20200614T210000_whenGetPrices_thenPriceList1WithPrice3550() throws Exception {
        assertPrice("2020-06-14T21:00:00Z", 35455L, 1L,
                1L, 35.50,
                "2020-06-14T00:00:00Z", "2020-12-31T23:59:59Z");
    }

    // Test 4: petición a las 10:00 del día 15 del producto 35455 para la brand 1
    @Test
    void givenProduct35455AndBrand1At20200615T100000_whenGetPrices_thenPriceList3WithPrice3050() throws Exception {
        assertPrice("2020-06-15T10:00:00Z", 35455L, 1L,
                3L, 30.50,
                "2020-06-15T00:00:00Z", "2020-06-15T11:00:00Z");
    }

    // Test 5: petición a las 21:00 del día 16 del producto 35455 para la brand 1
    @Test
    void givenProduct35455AndBrand1At20200616T210000_whenGetPrices_thenPriceList4WithPrice3895() throws Exception {
        assertPrice("2020-06-16T21:00:00Z", 35455L, 1L,
                4L, 38.95,
                "2020-06-15T16:00:00Z", "2020-12-31T23:59:59Z");
    }

    private void assertPrice(
            String applicationDate,
            Long productId,
            Long brandId,
            Long expectedPriceList,
            double expectedPrice,
            String expectedStartDate,
            String expectedEndDate
    ) throws Exception {

        mockMvc.perform(get("/prices")
                        .queryParam("applicationDate", applicationDate)
                        .queryParam("productId", String.valueOf(productId))
                        .queryParam("brandId", String.valueOf(brandId))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.brandId").value(brandId))
                .andExpect(jsonPath("$.priceList").value(expectedPriceList))
                .andExpect(jsonPath("$.price").value(expectedPrice))
                .andExpect(jsonPath("$.currency").value("EUR"))

                .andExpect(jsonPath("$.startDate").value(expectedStartDate))
                .andExpect(jsonPath("$.endDate").value(expectedEndDate));
    }
}