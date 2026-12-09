package com.iescelia.tienda_online.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Override
    @EntityGraph(attributePaths = {"roles"})
    List<AppUser> findAll();

    @Override
    @EntityGraph(attributePaths = {"roles"})
    Optional<AppUser> findById(Long id);

    @EntityGraph(attributePaths = {"roles"})
    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}