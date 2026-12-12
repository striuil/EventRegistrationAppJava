package org.striuil.eventregistrationappjava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.striuil.eventregistrationappjava.model.Category;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
}
