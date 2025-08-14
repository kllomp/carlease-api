package com.carlease.car.service;

import com.carlease.car.exception.CarNotFoundException;
import com.carlease.car.model.Car;
import com.carlease.car.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarService {
    private final CarRepository repository;

    public CarService(CarRepository repo) {
        this.repository = repo;
    }

    public List<Car> findAll() {
        return repository.findAll();
    }

    public Optional<Car> findById(int id) {
        return Optional.ofNullable(repository.findById(id).orElseThrow(
                () -> new CarNotFoundException("Car not found: " + id)
        ));
    }

    public Car save(Car car) {
        if (car.getId() != 0 && !repository.existsById(car.getId())) {
            throw new CarNotFoundException("Car not found: " + car.getId());
        }
        return repository.save(car);
    }

    public void delete(int id) {
        if (!repository.existsById(id)) {
            throw new CarNotFoundException("Car not found: " + id);
        }
        repository.deleteById(id);
    }
}
