package com.iescelia.tienda_online.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}

