package com.madrigal.prices.infrastructure.persistence.repository;

import com.madrigal.prices.infrastructure.persistence.entity.PriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceJpaRepository extends JpaRepository<PriceEntity, Long> {
    @Query("""
                SELECT p
                FROM PriceEntity p
                WHERE p.brandId = :brandId
                  AND p.productId = :productId
                  AND :applicationDate BETWEEN p.startDate AND p.endDate
            """)
    List<PriceEntity> findApplicable(
            Long brandId,
            Long productId,
            LocalDateTime applicationDate
    );
}