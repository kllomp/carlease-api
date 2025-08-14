package com.carlease.lease.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LeaseRequest {
    private int carId;
    private double mileage;
    private int duration;
    private double interestRate;
    private BigDecimal netPrice; // optional, if not provided will fetch from car
}
