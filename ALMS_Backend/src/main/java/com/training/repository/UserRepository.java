package com.training.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.training.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmployeeIdIgnoreCase(String employeeId);
    Optional<User> findByUsernameIgnoreCase(String username);
    @Query("select coalesce(max(u.userId), 0) from User u")
    int findMaximumUserId();
}
