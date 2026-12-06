package com.iescelia.tienda_online.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.iescelia.tienda_online.model.Tag;
import com.iescelia.tienda_online.repository.ProductRepository;
import com.iescelia.tienda_online.repository.TagRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Etiqueta no encontrada con id: " + id));
    }

    public Tag save(Tag tag) {
        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        if (productRepository.existsByTagsId(id)) {
            throw new IllegalStateException("No se puede eliminar la etiqueta porque tiene productos asociados");
        }
        tagRepository.deleteById(id);
    }
}

