package com.iescelia.tienda_online.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    boolean existsByName(String name);
}
