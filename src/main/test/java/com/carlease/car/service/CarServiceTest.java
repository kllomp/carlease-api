package com.carlease.car.service;

import com.carlease.car.exception.CarNotFoundException;
import com.carlease.car.model.Car;
import com.carlease.car.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CarServiceTest {

    private CarRepository repo;
    private CarService service;

    @BeforeEach
    void setUp() {
        repo = mock(CarRepository.class);
        service = new CarService(repo);
    }

    @Test
    void getById_found_returnsEntity() {
        Car car = new Car(1, "Tesla", "Model S", "LR", 5, 0,
                new BigDecimal("80000"), new BigDecimal("63000"));
        when(repo.findById(1)).thenReturn(Optional.of(car));

        Optional<Car> result = service.findById(1);

        assertThat(result).containsSame(car);
    }

    @Test
    void getById_notFound_throws() {
        when(repo.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42))
                .isInstanceOf(CarNotFoundException.class)
                .hasMessageContaining("Car not found: 42");
    }

    @Test
    void create_callsSave() {
        Car input = new Car(0, "VW", "Golf", "5", 5, 120,
                new BigDecimal("20000"), new BigDecimal("18000"));

        service.save(input);

        ArgumentCaptor<Car> cap = ArgumentCaptor.forClass(Car.class);
        verify(repo).save(cap.capture());
        assertThat(cap.getValue()).isSameAs(input);
    }

    @Test
    void update_notExisting_throws() {
        when(repo.existsById(99)).thenReturn(false);
        Car input = new Car(99, "X", "Y", "Z", 4, 100,
                new BigDecimal("1"), new BigDecimal("1"));

        assertThatThrownBy(() -> service.save(input))
                .isInstanceOf(CarNotFoundException.class);
    }

    @Test
    void delete_notExisting_throws() {
        when(repo.existsById(77)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(77))
                .isInstanceOf(CarNotFoundException.class);
    }
}
