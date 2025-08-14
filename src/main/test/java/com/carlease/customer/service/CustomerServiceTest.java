package com.carlease.customer.service;

import com.carlease.customer.exception.CustomerNotFoundException;
import com.carlease.customer.model.Customer;
import com.carlease.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerServiceTest {
    private CustomerRepository repo;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        repo = mock(CustomerRepository.class);
        service = new CustomerService(repo);
    }

    @Test
    void getById_found_returnsEntity() {
        Customer c = new Customer(1, "John Doe", "Main", "12A", "1234AB",
                "Utrecht", "john.doe@example.com", "0612345678");
        when(repo.findById(1)).thenReturn(Optional.of(c));

        Optional<Customer> result = service.findById(1);

        assertThat(result).containsSame(c);
    }

    @Test
    void getById_notFound_throws() {
        when(repo.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found: 42");
    }

    @Test
    void create_callsSave() {
        Customer input = new Customer(0, "Jane", "Baker", "221B", "5678CD",
                "Amsterdam", "jane@example.com", "0611122233");

        service.save(input);

        verify(repo).save(input);
    }

    @Test
    void update_notExisting_throws() {
        when(repo.existsById(99)).thenReturn(false);
        Customer input = new Customer(99, "Piet", "Langeweg", "5", "3456EF",
                "Rotterdam", "piet@example.com", "0687654321");

        assertThatThrownBy(() -> service.save(input))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void delete_notExisting_throws() {
        when(repo.existsById(77)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(77))
                .isInstanceOf(CustomerNotFoundException.class);
    }
}
