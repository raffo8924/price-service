package com.madrigal.prices.adapters.in.rest.error;

public final class ApiErrorMessages {

    private ApiErrorMessages() {
    }

    public static final String INTERNAL_ERROR = "Unexpected error";

    public static String missingParameter(String param) {
        return "Missing required parameter: " + param;
    }

    public static String invalidParameter(String param, Object value, String expected) {
        return "Invalid value for parameter '" + param + "': " + value + ")";
    }
}
