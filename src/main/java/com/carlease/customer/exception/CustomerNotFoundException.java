package com.carlease.customer.exception;

public class CustomerNotFoundException extends RuntimeException{

    public CustomerNotFoundException(final String message) {
        super(message);
    }
}
