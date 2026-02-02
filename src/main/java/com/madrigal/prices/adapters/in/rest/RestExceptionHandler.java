package com.madrigal.prices.adapters.in.rest;

import com.madrigal.prices.adapters.in.rest.dto.ErrorResponse;
import com.madrigal.prices.adapters.in.rest.error.ApiErrorMessages;
import com.madrigal.prices.domain.exception.PriceNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static com.madrigal.prices.adapters.in.rest.error.ApiErrorCodes.INTERNAL_ERROR;
import static com.madrigal.prices.adapters.in.rest.error.ApiErrorCodes.INVALID_PARAMETER;
import static com.madrigal.prices.adapters.in.rest.error.ApiErrorCodes.MISSING_PARAMETER;
import static com.madrigal.prices.adapters.in.rest.error.ApiErrorCodes.PRICE_NOT_FOUND;
import static com.madrigal.prices.adapters.in.rest.error.ApiErrorMessages.invalidParameter;
import static com.madrigal.prices.adapters.in.rest.error.ApiErrorMessages.missingParameter;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(PriceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PriceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(PRICE_NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        MISSING_PARAMETER,
                        missingParameter(ex.getParameterName())
                ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        INVALID_PARAMETER,
                        invalidParameter(
                                ex.getName(),
                                ex.getValue(),
                                ex.getRequiredType() != null
                                        ? ex.getRequiredType().getSimpleName()
                                        : "unknown"
                        )
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternal(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(INTERNAL_ERROR, ApiErrorMessages.INTERNAL_ERROR));
    }
}