package com.madrigal.prices.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Price {
    private Long brandId;
    private Long productId;
    private Long priceList;
    private Integer priority;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal price;
    private String currency;

    public Price() {
    }

    public Long getBrandId() {
        return brandId;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getPriceList() {
        return priceList;
    }

    public Integer getPriority() {
        return priority;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private final Price price;

        private Builder() {
            this.price = new Price();
        }

        public Builder brandId(Long brandId) {
            price.brandId = brandId;
            return this;
        }

        public Builder productId(Long productId) {
            price.productId = productId;
            return this;
        }

        public Builder priceList(Long priceList) {
            price.priceList = priceList;
            return this;
        }

        public Builder priority(Integer priority) {
            price.priority = priority;
            return this;
        }

        public Builder startDate(LocalDateTime startDate) {
            price.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDateTime endDate) {
            price.endDate = endDate;
            return this;
        }

        public Builder price(BigDecimal priceValue) {
            price.price = priceValue;
            return this;
        }

        public Builder currency(String currency) {
            price.currency = currency;
            return this;
        }

        public Price build() {
            return price;
        }
    }
}
