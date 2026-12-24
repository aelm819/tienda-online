package com.iescelia.tienda_online.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.exception.ResourceNotFoundException;
import com.iescelia.tienda_online.model.AppUser;
import com.iescelia.tienda_online.model.Role;
import com.iescelia.tienda_online.repository.AppUserRepository;
import com.iescelia.tienda_online.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }

    public AppUser findById(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
    }

    @Transactional
    public AppUser register(AppUser user) {
        if (appUserRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException("El nombre de usuario ya está en uso");
        }
        if (appUserRepository.existsByEmail(user.getEmail())) {
            throw new BusinessException("El email ya está registrado");
        }

        Role clienteRole = roleRepository.findByName("CLIENTE")
                .orElseThrow(() -> new ResourceNotFoundException("Rol CLIENTE no encontrado en la base de datos"));

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        user.setRoles(new ArrayList<>(List.of(clienteRole)));

        return appUserRepository.save(user);
    }

    @Transactional
    public AppUser updateRoles(Long userId, Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
                throw new BusinessException("El usuario debe tener al menos un rol");
            }
        AppUser user = findById(userId);
        List<Role> roles = roleRepository.findAllById(roleIds);
        // Cubre el caso en el que envían IDs que no existen en la tabla role
        if (roles.isEmpty()) {
            throw new BusinessException("El usuario debe tener al menos un rol válido");
        }
        user.setRoles(new ArrayList<>(roles));
        return appUserRepository.save(user);
    }

    @Transactional
    public AppUser setEnabled(Long userId, boolean enabled) {
        AppUser user = findById(userId);
        user.setEnabled(enabled);
        return appUserRepository.save(user);
    }

    @Transactional
    public AppUser toggleEnabled(Long userId) {
        AppUser user = findById(userId);
        user.setEnabled(!user.isEnabled());
        return appUserRepository.save(user);
    }

    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }
}
