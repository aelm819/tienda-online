package com.iescelia.tienda_online.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iescelia.tienda_online.model.Product;
import com.iescelia.tienda_online.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductApiController {
    private final ProductService productService;

    // GET /api/products?categoryId=&brandId=&q=
    // Los 3 filtros son opcionales (required = false) y pueden combinarse entre sí.
    @GetMapping
    public List<Product> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String q) {

        String query = (q != null && !q.isBlank()) ? q.trim() : null;
        List<Product> products;

        // 1. Primera consulta en BD usando el filtro principal disponible.
        if (query != null) {
            products = productService.searchByName(query);
        } else if (categoryId != null) {
            products = productService.findByCategoryId(categoryId);
        } else if (brandId != null) {
            products = productService.findByBrandId(brandId);
        } else {
            products = productService.findAll();
        }

        // 2. Filtros adicionales combinados.
        if (categoryId != null && query != null) {
            products = products.stream()
                    .filter(p -> p.getCategory().getId().equals(categoryId))
                    .toList();
        }
        if (brandId != null && (query != null || categoryId != null)) {
            products = products.stream()
                    .filter(p -> p.getBrand().getId().equals(brandId))
                    .toList();
        }

        return products;
    }

    // GET /api/products/{id}
    // Si no existe, ProductService.findById lanza ResourceNotFoundException.
    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.findById(id);
    }
}
