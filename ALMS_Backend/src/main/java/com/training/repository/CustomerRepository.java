package com.training.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.training.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Optional<Customer> findByEmailIgnoreCase(String email);
    Optional<Customer> findByUserUserId(int userId);
    boolean existsByEmailIgnoreCase(String email);

    @Query("select coalesce(max(c.customerId), 0) from Customer c")
    int findMaximumCustomerId();
}
