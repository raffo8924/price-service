package com.madrigal.prices.karate;

import com.intuit.karate.junit5.Karate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PricesKarateIT {

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        System.setProperty("karate.baseUrl", "http://localhost:" + port);
    }

    @Karate.Test
    Karate prices() {
        return Karate.run("classpath:karate/prices.feature");
    }
}
