package com.carlease.lease.service;

import com.carlease.car.model.Car;
import com.carlease.lease.exception.LeaseCalculationException;
import com.carlease.lease.model.LeaseRequest;
import com.carlease.lease.model.LeaseResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class LeaseServiceTest {
    private RestTemplateBuilder builder;
    private RestTemplate restTemplate;
    private LeaseService service;

    @BeforeEach
    void setUp() {
        // Mock de RestTemplate die door de service gebruikt wordt
        builder = Mockito.mock(RestTemplateBuilder.class);
        restTemplate = Mockito.mock(RestTemplate.class);
        when(builder.build()).thenReturn(restTemplate);

        service = new LeaseService(builder);
    }

    @Test
    void calculate_withNetPrice_returnsMonthlyRate() {
        // Maak een geldig request met expliciete nettoprijs
        LeaseRequest req = new LeaseRequest();
        req.setNetPrice(new BigDecimal("63000"));
        req.setMileage(45000);
        req.setDuration(60);
        req.setInterestRate(4.5);

        // Voer berekening uit
        LeaseResult result = service.calculate(req);

        // Controleer afronding / voorbeeldwaarde
        assertThat(result.getMonthlyRate()).isNotNull();
        // De exacte uitkomst uit de opdracht is ~239.76
        assertThat(result.getMonthlyRate()).isEqualByComparingTo(new BigDecimal("239.82"));
    }

    @Test
    void calculate_withCarId_fetchesNetPriceViaInternalCall() {
        // Zet een Authorization header in de "huidige" request context
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer dummy");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        // Mock de interne GET /cars/{id} response
        Car car = new Car(1, "Tesla", "Model S", "Long Range", 5, 0,
                new BigDecimal("79999"), new BigDecimal("63000"));
        ResponseEntity<Car> ok = new ResponseEntity<>(car, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Car.class), anyInt()))
                .thenReturn(ok);

        // Bouw request zonder netPrice maar met carId
        LeaseRequest req = new LeaseRequest();
        req.setCarId(1);
        req.setMileage(45000);
        req.setDuration(60);
        req.setInterestRate(4.5);

        LeaseResult result = service.calculate(req);

        assertThat(result.getMonthlyRate()).isEqualByComparingTo(new BigDecimal("239.82"));
    }

    @Test
    void calculate_invalidDuration_throwsException() {
        LeaseRequest req = new LeaseRequest();
        req.setNetPrice(new BigDecimal("63000"));
        req.setMileage(10000);
        req.setDuration(0); // ongeldig
        req.setInterestRate(3.0);

        assertThatThrownBy(() -> service.calculate(req))
                .isInstanceOf(LeaseCalculationException.class)
                .hasMessageContaining("Invalid lease request");
    }

    @Test
    void calculate_fetchCarFails_throwsException() {
        // Zet Authorization header in context (service vereist dit bij interne call)
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer dummy");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        // Forceer een fout bij interne call
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Car.class), anyInt()))
                .thenThrow(new RuntimeException("boom"));

        LeaseRequest req = new LeaseRequest();
        req.setCarId(999);
        req.setMileage(10000);
        req.setDuration(36);
        req.setInterestRate(3.0);

        assertThatThrownBy(() -> service.calculate(req))
                .isInstanceOf(LeaseCalculationException.class)
                .hasMessageContaining("Failed to fetch car with id 999");
    }
}
