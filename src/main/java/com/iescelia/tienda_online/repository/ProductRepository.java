package com.iescelia.tienda_online.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Override
    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findAll();

    @Override
    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    Optional<Product> findById(Long id);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByBrandId(Long brandId);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByNameContainingIgnoreCase(String name);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    boolean existsByTagsId(Long tagId);
}