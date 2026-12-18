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
import com.iescelia.tienda_online.model.Tag;
import com.iescelia.tienda_online.service.TagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    // Listar etiquetas
    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    // Formulario crear
    @GetMapping("/nuevo")
    public String createForm(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    // Formulario editar
    @GetMapping("/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("tag", tagService.findById(id));
        return "tags/form";
    }

    // Guardar (Create / Update)
    @PostMapping("/guardar")
    public String save(
            @Valid @ModelAttribute("tag") Tag tag,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "tags/form";
        }
        tagService.save(tag);
        redirectAttributes.addFlashAttribute("success", "Etiqueta guardada correctamente");
        return "redirect:/tags";
    }

    // Eliminar etiqueta
    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tagService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Etiqueta eliminada correctamente");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/tags";
    }

}
