package com.carlease.lease.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class LeaseResult {
    private BigDecimal monthlyRate;
}
