package com.madrigal.prices.infrastructure.config;

import com.madrigal.prices.adapters.out.persistence.PriceJpaAdapter;
import com.madrigal.prices.application.port.in.GetPriceUseCase;
import com.madrigal.prices.application.port.out.PriceRepositoryPort;
import com.madrigal.prices.application.usecase.GetPriceService;
import com.madrigal.prices.domain.service.PriceSelectionPolicy;

import com.madrigal.prices.infrastructure.persistence.repository.PriceJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;

@Configuration
public class PricesApplicationConfig {

    @Bean
    public PriceSelectionPolicy priceSelectionPolicy() {
        return new PriceSelectionPolicy();
    }

    @Bean
    public PriceRepositoryPort priceRepositoryPort(PriceJpaRepository repository) {
        return new PriceJpaAdapter(repository);
    }

    @Bean
    public GetPriceUseCase getPriceUseCase(
            PriceRepositoryPort priceRepositoryPort,
            PriceSelectionPolicy priceSelectionPolicy
    ) {
        return new GetPriceService(priceRepositoryPort, priceSelectionPolicy);
    }
}