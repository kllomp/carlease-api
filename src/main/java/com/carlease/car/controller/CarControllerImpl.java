package com.carlease.car.controller;

import com.carlease.car.service.CarService;
import com.carlease.car.model.Car;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/cars")
public class CarControllerImpl implements CarController{
    private final CarService service;

    public CarControllerImpl(CarService service) { this.service = service; }

    @GetMapping
    public List<Car> getAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Car> getById(@PathVariable int id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Car> create(@Valid @RequestBody Car c) {
        Car saved = service.save(c);
        return ResponseEntity.created(URI.create("/cars/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Car> update(@PathVariable int id, @RequestBody Car c) {
        return service.findById(id).map(existing -> {
            c.setId(existing.getId());
            return ResponseEntity.ok(service.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
