package com.carlease.lease.service;

import com.carlease.car.model.Car;
import com.carlease.lease.exception.LeaseCalculationException;
import com.carlease.lease.model.LeaseRequest;
import com.carlease.lease.model.LeaseResult;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class LeaseService {

    private final RestTemplate restTemplate;

    private static final String CAR_URL = "http://localhost:8080/cars/{id}";

    public LeaseService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    /**
     * Bereken de maandelijkse leaseprijs.
     */
    public LeaseResult calculate(LeaseRequest req) {
        // Valideer basisinput
        if (req == null || req.getDuration() <= 0 || req.getMileage() < 0 || req.getInterestRate() < 0) {
            throw new LeaseCalculationException("Invalid lease request");
        }

        // Haal nettoprijs op uit request of via Car-service
        BigDecimal netPrice = (req.getNetPrice() != null)
                ? req.getNetPrice()
                : fetchNetPrice(req.getCarId());

        if (netPrice == null || netPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new LeaseCalculationException("Net price must be greater than 0");
        }

        // Bereken maandprijs
        double monthly = ((req.getMileage() / 12.0) * req.getDuration()) / netPrice.doubleValue()
                + ((req.getInterestRate() / 100.0) * netPrice.doubleValue()) / 12.0;

        // Rond bedrag af op 2 decimalen
        BigDecimal monthlyRounded = BigDecimal.valueOf(monthly).setScale(2, RoundingMode.HALF_UP);
        return new LeaseResult(monthlyRounded);
    }

    /**
     * Haal nettoprijs op via interne HTTP-call naar /cars/{id}.
     */
    private BigDecimal fetchNetPrice(int carId) {
        try {
            // Haal Authorization-header van inkomende request
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpHeaders headers = new HttpHeaders();
            if (attrs != null) {
                String authHeader = attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (authHeader != null && !authHeader.isBlank()) {
                    headers.set(HttpHeaders.AUTHORIZATION, authHeader);
                } else {
                    throw new LeaseCalculationException("Missing Authorization header for internal call");
                }
            }

            // Doe GET-call naar Car-service met Authorization-header
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<Car> resp = restTemplate.exchange(CAR_URL, HttpMethod.GET, entity, Car.class, carId);

            Car car = resp.getBody();
            if (car == null || car.getNetPrice() == null) {
                throw new LeaseCalculationException("Car " + carId + " has no net price");
            }
            return car.getNetPrice();

        } catch (LeaseCalculationException e) {
            throw e;
        } catch (Exception e) {
            throw new LeaseCalculationException("Failed to fetch car with id " + carId);
        }
    }
}
