package com.iescelia.tienda_online.controller.web;

import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.model.AppUser;
import com.iescelia.tienda_online.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/usuarios")
public class UserAdminController {
    private final UserService userService;

    // lista de usuarios con sus roles.
    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    // formulario para cambiar los roles de un usuario.
    @GetMapping("/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("roles", userService.findAllRoles());
        return "admin/users/form";
    }

    // POST /admin/usuarios/guardar: guardar los roles.
    @PostMapping("/guardar")
    public String save(
            @RequestParam Long userId,
            @RequestParam(required = false) Set<Long> roleIds,
            RedirectAttributes redirectAttributes) {
        try {
            userService.updateRoles(userId, roleIds);
            redirectAttributes.addFlashAttribute("success", "Roles actualizados correctamente");
            return "redirect:/admin/usuarios";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/usuarios/editar/" + userId;
        }
    }

    // POST /admin/usuarios/{id}/activar: activar o desactivar la cuenta. Un
    // administrador no puede desactivarse a sí mismo.
    @PostMapping("/{id}/activar")
    public String activateDeactivate(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        AppUser user = userService.findById(id);
        if (user.getUsername().equals(authentication.getName()) && user.isEnabled()) {
            redirectAttributes.addFlashAttribute("error", "No puedes desactivar tu propia cuenta");
            return "redirect:/admin/usuarios";
        }

        AppUser updated = userService.toggleEnabled(id);
        String message = updated.isEnabled() ? "Cuenta activada correctamente" : "Cuenta desactivada correctamente";
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:/admin/usuarios";

    }
}
