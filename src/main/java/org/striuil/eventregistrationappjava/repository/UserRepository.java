package org.striuil.eventregistrationappjava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.striuil.eventregistrationappjava.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
