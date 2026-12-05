package com.iescelia.tienda_online.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByName(String name);

    boolean existsByName(String name);
}
