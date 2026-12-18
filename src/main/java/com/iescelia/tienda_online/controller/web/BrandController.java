package com.iescelia.tienda_online.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iescelia.tienda_online.exception.BusinessException;
import com.iescelia.tienda_online.model.Brand;
import com.iescelia.tienda_online.service.BrandService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/brands")
public class BrandController {
    private final BrandService brandService;

    // Listar los brands
    @GetMapping 
    public String list(Model model) {
        model.addAttribute("brands", brandService.findAll());
        return "brands/list";
    }

    // Formulario Crear
    @GetMapping("/nuevo")
    public String createForm(Model model) {
        model.addAttribute("brand", new Brand());
        return "brands/form";
    }

    // Formulario Editar
    @GetMapping("/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("brand", brandService.findById(id));
        return "brands/form";
    }
    // Guardar ( Create / Update)
   @PostMapping("/guardar")
    public String save(
            @Valid @ModelAttribute("brand") Brand brand,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "brands/form";
        }
        brandService.save(brand);
        redirectAttributes.addFlashAttribute("success", "Marca guardada correctamente");
        return "redirect:/brands";
    }

    // Eliminar Marca
    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            brandService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Marca eliminada correctamente");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/brands";
    }
}
