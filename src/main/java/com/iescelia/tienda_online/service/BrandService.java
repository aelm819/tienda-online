package com.iescelia.tienda_online.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.exception.ResourceNotFoundException;
import com.iescelia.tienda_online.model.Brand;
import com.iescelia.tienda_online.repository.BrandRepository;
import com.iescelia.tienda_online.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public List<Brand> findAll() {
        return brandRepository.findAll();
    }

    public Brand findById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca no encontrada con id: " + id));
    }

    public Brand save(Brand brand) {
        return brandRepository.save(brand);
    }

    public void delete(Long id) {
        if (!brandRepository.existsById(id)) {
            throw new ResourceNotFoundException("Marca no encontrada con id: " + id);
        }
        if (productRepository.existsByBrandId(id)) {
            throw new BusinessException("No se puede eliminar la marca porque tiene productos asociados");
        }
        brandRepository.deleteById(id);
    }
}

