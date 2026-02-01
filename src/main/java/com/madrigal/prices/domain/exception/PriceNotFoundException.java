package com.madrigal.prices.domain.exception;

public class PriceNotFoundException extends RuntimeException {

    public PriceNotFoundException() {
        super("No applicable price found for given criteria");
    }
}