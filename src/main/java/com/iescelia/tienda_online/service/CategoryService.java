package com.iescelia.tienda_online.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.iescelia.tienda_online.model.Category;
import com.iescelia.tienda_online.repository.CategoryRepository;
import com.iescelia.tienda_online.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada con id: " + id));
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        if (productRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene productos asociados");
        }
        categoryRepository.deleteById(id);
    }
}

