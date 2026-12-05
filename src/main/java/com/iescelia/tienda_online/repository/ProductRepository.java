package com.iescelia.tienda_online.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByBrandId(Long brandId);

    List<Product> findByNameContainingIgnoreCase(String name);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    boolean existsByTagsId(Long tagId);
}
