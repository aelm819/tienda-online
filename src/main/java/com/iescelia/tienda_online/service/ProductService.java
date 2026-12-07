package com.iescelia.tienda_online.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.exception.ResourceNotFoundException;
import com.iescelia.tienda_online.model.Product;
import com.iescelia.tienda_online.repository.OrderItemRepository;
import com.iescelia.tienda_online.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
        }
        if (orderItemRepository.existsByProductId(id)) {
            throw new BusinessException("No se puede eliminar el producto porque está asociado a pedidos");
        }
        productRepository.deleteById(id);
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> findByBrandId(Long brandId) {
        return productRepository.findByBrandId(brandId);
    }

    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
}

