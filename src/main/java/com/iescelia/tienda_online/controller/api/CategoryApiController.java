package com.iescelia.tienda_online.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iescelia.tienda_online.model.Category;
import com.iescelia.tienda_online.model.Product;
import com.iescelia.tienda_online.service.CategoryService;
import com.iescelia.tienda_online.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryApiController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @GetMapping
    public List<Category> list() {
        return categoryService.findAll();
    }

    @GetMapping("/{id}")
    public Category getById(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    @GetMapping("/{id}/products")
    public List<Product> getProducts(@PathVariable Long id) {
        categoryService.findById(id); // Si no existe, lanza ResourceNotFoundException (404)
        return productService.findByCategoryId(id);
    }

}
