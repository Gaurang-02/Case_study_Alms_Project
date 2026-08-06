package com.training.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.model.Customer;
import com.training.config.SessionEmployee;
import com.training.repository.CustomerRepository;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {
	
    private final CustomerRepository customerRepository;
    private final SessionEmployee employee;

    public CustomerController(CustomerRepository customerRepository, SessionEmployee employee) {
        this.customerRepository = customerRepository;
        this.employee = employee;
    }

    // GET http://localhost:8080/customer
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerRepository.findAll());
    }

    // GET http://localhost:8080/customer/101
    @GetMapping("/{customerId}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable int customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer " + customerId + " was not found."));
        return ResponseEntity.ok(customer);
    }

    // POST http://localhost:8080/customer
    @PostMapping
    public ResponseEntity<Customer> createCustomer(
            @RequestBody Customer customer, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");

        if (customerRepository.existsById(customer.getCustomerId())) {
            throw new DuplicateResourceException("Customer " + customer.getCustomerId() + " already exists.");
        }

        Customer savedCustomer = customerRepository.save(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedCustomer);
    }

    // PUT http://localhost:8080/customer/101
    @PutMapping("/{customerId}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable int customerId,
            @RequestBody Customer customer, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer " + customerId + " was not found.");
        }
        customer.setCustomerId(customerId);
        return ResponseEntity.ok(customerRepository.save(customer));
    }

    // DELETE http://localhost:8080/customer/101
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable int customerId, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer " + customerId + " was not found.");
        }

        customerRepository.deleteById(customerId);
        return ResponseEntity.noContent().build();
    }

}
