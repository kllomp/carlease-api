package com.carlease.lease.exception;

public class LeaseCalculationException extends RuntimeException {

    public LeaseCalculationException(final String message) {
        super(message);
    }

    public LeaseCalculationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
