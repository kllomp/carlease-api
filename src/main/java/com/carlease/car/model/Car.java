package com.carlease.car.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    private String make;

    @NotBlank
    private String model;

    @NotBlank
    private String version;

    @NotNull
    @Max(5)
    private Integer numberOfDoors;

    @NotNull
    private Integer co2Emission;

    @NotNull
    private BigDecimal grossPrice;

    @NotNull
    private BigDecimal netPrice;
}
