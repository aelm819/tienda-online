package com.iescelia.tienda_online.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iescelia.tienda_online.dto.RegisterRequest;
import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.model.AppUser;
import com.iescelia.tienda_online.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;

    // GET /login → muestra el formulario
    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }

    // GET /acceso-denegado
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "auth/access-denied";
    }

    // GET /Registro
    @GetMapping("/registro")
    public String mostrarRegistro(Model model){
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    // POST /registro
    @PostMapping("/registro")
    public String procesarRegistro(
        @Valid @ModelAttribute("registerRequest") RegisterRequest form,
        BindingResult result,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        AppUser user = new AppUser();
        user.setUsername(form.getUsername().trim());
        user.setEmail(form.getEmail().trim());
        user.setPassword(form.getPassword());

        try {
            userService.register(user);
        } catch (BusinessException ex) {
             model.addAttribute("error", ex.getMessage());
             return "auth/register";
        }

         redirectAttributes.addFlashAttribute("success", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
    return "redirect:/login";
    }
}
