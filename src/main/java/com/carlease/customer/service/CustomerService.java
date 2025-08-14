package com.carlease.customer.service;

import com.carlease.customer.exception.CustomerNotFoundException;
import com.carlease.customer.model.Customer;
import com.carlease.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> findAll() { return repository.findAll(); }

    public Optional<Customer> findById(int id) {
        return Optional.ofNullable(repository.findById(id).orElseThrow(
                () -> new CustomerNotFoundException("Customer not found: " + id)
        ));
    }
    public Customer save(Customer customer) {
        if (customer.getId() != 0 && !repository.existsById(customer.getId())) {
            throw new CustomerNotFoundException("Customer not found: " + customer.getId());
        }
        return repository.save(customer);
    }
    public void delete(int id) {
        if (!repository.existsById(id)) {
            throw new CustomerNotFoundException("Customer not found: " + id);
        }
        repository.deleteById(id);
    }}
